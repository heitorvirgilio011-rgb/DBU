"""TX148 concurrent duplicate-claim regression; standalone SQLite probe only."""
import sqlite3
import tempfile
import threading
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

SCHEMA = """
PRAGMA foreign_keys=ON;
CREATE TABLE player_wallet(
    player_id TEXT PRIMARY KEY,
    tp INTEGER NOT NULL CHECK(tp >= 0)
);
CREATE TABLE mission_reward_claim(
    player_id TEXT NOT NULL,
    mission_id TEXT NOT NULL,
    amount INTEGER NOT NULL CHECK(amount > 0),
    PRIMARY KEY(player_id, mission_id),
    FOREIGN KEY(player_id) REFERENCES player_wallet(player_id)
);
"""


def connect(path):
    db = sqlite3.connect(path, timeout=15, isolation_level=None)
    db.execute("PRAGMA foreign_keys=ON")
    return db


def grant_once(path, player_id, mission_id, amount):
    db = connect(path)
    try:
        db.execute("BEGIN IMMEDIATE")
        inserted = db.execute(
            "INSERT OR IGNORE INTO mission_reward_claim"
            "(player_id, mission_id, amount) VALUES(?,?,?)",
            (player_id, mission_id, amount),
        ).rowcount
        if inserted:
            db.execute(
                "UPDATE player_wallet SET tp=tp+? WHERE player_id=?",
                (amount, player_id),
            )
        db.execute("COMMIT")
        return bool(inserted)
    except Exception:
        if db.in_transaction:
            db.execute("ROLLBACK")
        raise
    finally:
        db.close()


def run_case():
    with tempfile.TemporaryDirectory(prefix="dbu-tx148-") as directory:
        path = str(Path(directory) / "race.sqlite")
        db = connect(path)
        db.execute("PRAGMA journal_mode=WAL")
        db.executescript(SCHEMA)
        db.execute("INSERT INTO player_wallet VALUES('p1',100)")
        db.close()

        barrier = threading.Barrier(12)

        def worker(_):
            barrier.wait()
            return grant_once(path, "p1", "intro_saiyan", 50)

        with ThreadPoolExecutor(max_workers=12) as pool:
            results = list(pool.map(worker, range(12)))

        db = connect(path)
        balance = db.execute(
            "SELECT tp FROM player_wallet WHERE player_id='p1'"
        ).fetchone()[0]
        claims = db.execute(
            "SELECT COUNT(*) FROM mission_reward_claim "
            "WHERE player_id='p1' AND mission_id='intro_saiyan'"
        ).fetchone()[0]
        db.close()

        assert sum(results) == 1, (
            f"expected exactly one successful claim, got {sum(results)}"
        )
        assert balance == 150, f"expected TP 150, got {balance}"
        assert claims == 1, f"expected one ledger row, got {claims}"
        return {
            "workers": 12,
            "successful_claims": sum(results),
            "wallet_tp": balance,
            "ledger_rows": claims,
        }


if __name__ == "__main__":
    print(run_case())
