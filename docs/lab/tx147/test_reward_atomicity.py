"""Standalone SQLite contract probe; no Minecraft/Forge dependency."""
import sqlite3
import tempfile
import unittest
from pathlib import Path

SCHEMA = """
PRAGMA foreign_keys=ON;
CREATE TABLE IF NOT EXISTS player_wallet (
  player_id TEXT PRIMARY KEY,
  tp INTEGER NOT NULL CHECK(tp >= 0)
);
CREATE TABLE IF NOT EXISTS mission_reward_claim (
  player_id TEXT NOT NULL,
  mission_id TEXT NOT NULL,
  amount INTEGER NOT NULL CHECK(amount > 0),
  PRIMARY KEY(player_id, mission_id),
  FOREIGN KEY(player_id) REFERENCES player_wallet(player_id)
);
"""

def connect(path):
    db = sqlite3.connect(path, timeout=5, isolation_level=None)
    db.execute("PRAGMA foreign_keys=ON")
    db.execute("PRAGMA journal_mode=WAL")
    db.executescript(SCHEMA)
    return db

def grant_once(db, player_id, mission_id, amount, fail_before_commit=False):
    """Atomic ledger + wallet update; True only for first successful claim."""
    db.execute("BEGIN IMMEDIATE")
    try:
        inserted = db.execute(
            "INSERT OR IGNORE INTO mission_reward_claim(player_id, mission_id, amount) VALUES(?,?,?)",
            (player_id, mission_id, amount),
        ).rowcount
        if inserted:
            db.execute("UPDATE player_wallet SET tp=tp+? WHERE player_id=?", (amount, player_id))
            if fail_before_commit:
                raise RuntimeError("injected interruption before commit")
        db.execute("COMMIT")
        return bool(inserted)
    except Exception:
        if db.in_transaction:
            db.execute("ROLLBACK")
        raise

class RewardAtomicityTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(prefix="dbu-tx147-")
        self.path = Path(self.tmp.name) / "probe.sqlite"
        self.db = connect(self.path)
        self.db.execute("INSERT INTO player_wallet(player_id,tp) VALUES('p1',100)")

    def tearDown(self):
        self.db.close()
        self.tmp.cleanup()

    def balance(self):
        return self.db.execute("SELECT tp FROM player_wallet WHERE player_id='p1'").fetchone()[0]

    def test_first_claim_grants_once(self):
        self.assertTrue(grant_once(self.db, 'p1', 'intro_saiyan', 50))
        self.assertEqual(self.balance(), 150)

    def test_duplicate_claim_does_not_duplicate_tp(self):
        self.assertTrue(grant_once(self.db, 'p1', 'intro_saiyan', 50))
        self.assertFalse(grant_once(self.db, 'p1', 'intro_saiyan', 50))
        self.assertEqual(self.balance(), 150)

    def test_interruption_before_commit_rolls_back_ledger_and_wallet(self):
        with self.assertRaisesRegex(RuntimeError, 'injected interruption'):
            grant_once(self.db, 'p1', 'intro_saiyan', 50, fail_before_commit=True)
        self.assertEqual(self.balance(), 100)
        self.assertEqual(self.db.execute("SELECT COUNT(*) FROM mission_reward_claim").fetchone()[0], 0)

    def test_reopen_after_commit_preserves_claim_and_balance(self):
        grant_once(self.db, 'p1', 'intro_saiyan', 50)
        self.db.close()
        self.db = connect(self.path)
        self.assertEqual(self.balance(), 150)
        self.assertFalse(grant_once(self.db, 'p1', 'intro_saiyan', 50))
        self.assertEqual(self.balance(), 150)

    def test_different_missions_are_independent(self):
        self.assertTrue(grant_once(self.db, 'p1', 'intro_saiyan', 50))
        self.assertTrue(grant_once(self.db, 'p1', 'first_training', 20))
        self.assertEqual(self.balance(), 170)

    def test_unknown_player_cannot_claim(self):
        with self.assertRaises(sqlite3.IntegrityError):
            grant_once(self.db, 'missing', 'intro_saiyan', 50)

if __name__ == '__main__':
    unittest.main(verbosity=2)
