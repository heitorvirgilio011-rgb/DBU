"""TX166: isolated SQLite migration rehearsal for the TX148 -> TX140 reward key.

This is a disposable laboratory prototype. It is NOT production Java/Forge code.
Legacy rows are mapped to a deterministic, non-repeatable legacy instance so they
remain claimed after migration; new cycles/rewards use explicit identifiers.
"""
import sqlite3

LEGACY_SCHEMA = """
PRAGMA foreign_keys=ON;
CREATE TABLE player_wallet (
  player_id TEXT PRIMARY KEY,
  tp INTEGER NOT NULL CHECK(tp >= 0)
);
CREATE TABLE mission_reward_claim (
  player_id TEXT NOT NULL,
  mission_id TEXT NOT NULL,
  amount INTEGER NOT NULL CHECK(amount > 0),
  PRIMARY KEY(player_id, mission_id),
  FOREIGN KEY(player_id) REFERENCES player_wallet(player_id)
);
"""

MIGRATION = """
CREATE TABLE mission_reward_claim_v2 (
  player_id TEXT NOT NULL,
  mission_id TEXT NOT NULL,
  mission_instance_id TEXT NOT NULL,
  reward_id TEXT NOT NULL,
  amount INTEGER NOT NULL CHECK(amount > 0),
  PRIMARY KEY(player_id, mission_instance_id, reward_id),
  FOREIGN KEY(player_id) REFERENCES player_wallet(player_id)
);
INSERT INTO mission_reward_claim_v2
  (player_id, mission_id, mission_instance_id, reward_id, amount)
SELECT player_id, mission_id, 'legacy:' || mission_id, 'legacy_default', amount
FROM mission_reward_claim;
DROP TABLE mission_reward_claim;
ALTER TABLE mission_reward_claim_v2 RENAME TO mission_reward_claim;
"""

def connect():
    db = sqlite3.connect(":memory:", isolation_level=None)
    db.execute("PRAGMA foreign_keys=ON")
    return db

def migrate(db, inject_failure=False):
    db.execute("BEGIN IMMEDIATE")
    try:
        db.executescript("SAVEPOINT tx166_migration;")
        # executescript commits implicitly, so execute statements individually below.
    except Exception:
        db.execute("ROLLBACK")
        raise

def apply_migration(db, inject_failure=False):
    db.execute("BEGIN IMMEDIATE")
    try:
        db.execute("""
          CREATE TABLE mission_reward_claim_v2 (
            player_id TEXT NOT NULL,
            mission_id TEXT NOT NULL,
            mission_instance_id TEXT NOT NULL,
            reward_id TEXT NOT NULL,
            amount INTEGER NOT NULL CHECK(amount > 0),
            PRIMARY KEY(player_id, mission_instance_id, reward_id),
            FOREIGN KEY(player_id) REFERENCES player_wallet(player_id)
          )
        """)
        db.execute("""
          INSERT INTO mission_reward_claim_v2
            (player_id, mission_id, mission_instance_id, reward_id, amount)
          SELECT player_id, mission_id, 'legacy:' || mission_id,
                 'legacy_default', amount
          FROM mission_reward_claim
        """)
        db.execute("DROP TABLE mission_reward_claim")
        if inject_failure:
            raise RuntimeError("TX166_INJECTED_AFTER_DROP_BEFORE_RENAME")
        db.execute("ALTER TABLE mission_reward_claim_v2 RENAME TO mission_reward_claim")
        db.execute("COMMIT")
    except Exception:
        if db.in_transaction:
            db.execute("ROLLBACK")
        raise

def test_preserves_legacy_rows_and_wallet():
    db=connect(); db.executescript(LEGACY_SCHEMA)
    db.execute("INSERT INTO player_wallet VALUES('p1', 900)")
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','intro_saiyan',50)")
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','training_1',25)")
    apply_migration(db)
    rows=db.execute("SELECT player_id,mission_id,mission_instance_id,reward_id,amount FROM mission_reward_claim ORDER BY mission_id").fetchall()
    wallet=db.execute("SELECT tp FROM player_wallet WHERE player_id='p1'").fetchone()[0]
    assert rows == [
      ('p1','intro_saiyan','legacy:intro_saiyan','legacy_default',50),
      ('p1','training_1','legacy:training_1','legacy_default',25)
    ], rows
    assert wallet == 900, wallet
    assert db.execute("SELECT COUNT(*) FROM mission_reward_claim").fetchone()[0] == 2
    db.close()

def test_distinct_instances_and_rewards_are_representable():
    db=connect(); db.executescript(LEGACY_SCHEMA); db.execute("INSERT INTO player_wallet VALUES('p1',0)")
    apply_migration(db)
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','daily','season-1','tp',50)")
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','daily','season-2','tp',50)")
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','daily','season-2','cosmetic_token',1)")
    assert db.execute("SELECT COUNT(*) FROM mission_reward_claim").fetchone()[0] == 3
    try:
        db.execute("INSERT INTO mission_reward_claim VALUES('p1','daily','season-2','tp',50)")
    except sqlite3.IntegrityError:
        pass
    else:
        raise AssertionError("duplicate completion key was accepted")
    db.close()

def test_migration_rollback_restores_legacy_schema():
    db=connect(); db.executescript(LEGACY_SCHEMA)
    db.execute("INSERT INTO player_wallet VALUES('p1',100)")
    db.execute("INSERT INTO mission_reward_claim VALUES('p1','intro_saiyan',50)")
    try:
        apply_migration(db, inject_failure=True)
    except RuntimeError as exc:
        assert "TX166_INJECTED" in str(exc)
    else:
        raise AssertionError("failure injection did not fire")
    cols={r[1] for r in db.execute("PRAGMA table_info(mission_reward_claim)")}
    assert cols == {"player_id","mission_id","amount"}, cols
    assert db.execute("SELECT COUNT(*) FROM mission_reward_claim").fetchone()[0] == 1
    assert db.execute("SELECT tp FROM player_wallet WHERE player_id='p1'").fetchone()[0] == 100
    db.close()

if __name__ == "__main__":
    tests=[test_preserves_legacy_rows_and_wallet,
           test_distinct_instances_and_rewards_are_representable,
           test_migration_rollback_restores_legacy_schema]
    for test in tests:
        test()
        print("PASS", test.__name__)
    print(f"TX166_RESULT: {len(tests)}/{len(tests)} PASS")
