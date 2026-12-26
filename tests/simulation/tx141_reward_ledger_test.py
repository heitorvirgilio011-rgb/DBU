"""Isolated SQLite reference harness for DBU mission reward idempotency.

This is a contract simulator, not Forge/mod production code. It uses only
temporary databases and synthetic player IDs. Run: python -m unittest -v.
"""
import sqlite3
import tempfile
import threading
import unittest
from pathlib import Path


class SimulatedCrash(RuntimeError):
    pass


class RewardLedger:
    # Reward values are server-owned configuration, never client parameters.
    SERVER_REWARDS = {"tp-first-clear": 100}

    def __init__(self, db_path):
        self.db_path = str(db_path)
        with self.connect() as db:
            db.executescript("""
                CREATE TABLE IF NOT EXISTS wallet (
                    player_id TEXT PRIMARY KEY,
                    tp INTEGER NOT NULL DEFAULT 0 CHECK(tp >= 0)
                );
                CREATE TABLE IF NOT EXISTS receipts (
                    completion_key TEXT PRIMARY KEY,
                    player_id TEXT NOT NULL,
                    mission_instance_id TEXT NOT NULL,
                    reward_id TEXT NOT NULL,
                    amount INTEGER NOT NULL CHECK(amount > 0),
                    receipt_id TEXT NOT NULL UNIQUE
                );
            """)

    def connect(self):
        db = sqlite3.connect(self.db_path, timeout=10, isolation_level=None)
        db.execute("PRAGMA busy_timeout=10000")
        db.execute("PRAGMA foreign_keys=ON")
        return db

    @staticmethod
    def key(player_id, mission_instance_id, reward_id):
        return ":".join((player_id, mission_instance_id, reward_id))

    def grant(self, player_id, mission_instance_id, reward_id,
              fail_before_commit=False, lose_response_after_commit=False):
        amount = self.SERVER_REWARDS.get(reward_id)
        if amount is None:
            raise ValueError("unknown server-configured reward")
        key = self.key(player_id, mission_instance_id, reward_id)
        with self.connect() as db:
            db.execute("BEGIN IMMEDIATE")
            existing = db.execute(
                "SELECT receipt_id, amount FROM receipts WHERE completion_key=?",
                (key,)
            ).fetchone()
            if existing:
                db.execute("COMMIT")
                return {"receipt_id": existing[0], "amount": existing[1], "replayed": True}

            db.execute("INSERT OR IGNORE INTO wallet(player_id,tp) VALUES(?,0)", (player_id,))
            receipt_id = key + ":receipt"
            db.execute(
                "INSERT INTO receipts VALUES(?,?,?,?,?,?)",
                (key, player_id, mission_instance_id, reward_id, amount, receipt_id)
            )
            db.execute("UPDATE wallet SET tp=tp+? WHERE player_id=?", (amount, player_id))
            if fail_before_commit:
                db.execute("ROLLBACK")
                raise SimulatedCrash("injected crash before commit")
            db.execute("COMMIT")

        if lose_response_after_commit:
            raise SimulatedCrash("injected lost response after durable commit")
        return {"receipt_id": receipt_id, "amount": amount, "replayed": False}

    def balance(self, player_id):
        with self.connect() as db:
            row = db.execute("SELECT tp FROM wallet WHERE player_id=?", (player_id,)).fetchone()
            return row[0] if row else 0

    def receipt_count(self, player_id):
        with self.connect() as db:
            return db.execute("SELECT COUNT(*) FROM receipts WHERE player_id=?", (player_id,)).fetchone()[0]


class RewardLedgerTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.ledger = RewardLedger(Path(self.temp.name) / "rewards.sqlite")
        self.player = "00000000-0000-0000-0000-000000000001"
        self.mission = "saiyajin-intro-instance-001"
        self.reward = "tp-first-clear"

    def tearDown(self):
        self.temp.cleanup()

    def test_single_grant(self):
        result = self.ledger.grant(self.player, self.mission, self.reward)
        self.assertFalse(result["replayed"])
        self.assertEqual(self.ledger.balance(self.player), 100)
        self.assertEqual(self.ledger.receipt_count(self.player), 1)

    def test_duplicate_replay_does_not_duplicate_reward(self):
        first = self.ledger.grant(self.player, self.mission, self.reward, 100)
        second = self.ledger.grant(self.player, self.mission, self.reward, 100)
        self.assertEqual(first["receipt_id"], second["receipt_id"])
        self.assertTrue(second["replayed"])
        self.assertEqual(self.ledger.balance(self.player), 100)
        self.assertEqual(self.ledger.receipt_count(self.player), 1)

    def test_twenty_concurrent_requests_grant_once(self):
        barrier = threading.Barrier(20)
        errors = []
        def worker():
            try:
                barrier.wait()
                self.ledger.grant(self.player, self.mission, self.reward, 100)
            except Exception as exc:
                errors.append(exc)
        threads = [threading.Thread(target=worker) for _ in range(20)]
        for thread in threads: thread.start()
        for thread in threads: thread.join()
        self.assertEqual(errors, [])
        self.assertEqual(self.ledger.balance(self.player), 100)
        self.assertEqual(self.ledger.receipt_count(self.player), 1)

    def test_crash_before_commit_rolls_back_everything(self):
        with self.assertRaises(SimulatedCrash):
            self.ledger.grant(self.player, self.mission, self.reward,
                              fail_before_commit=True)
        self.assertEqual(self.ledger.balance(self.player), 0)
        self.assertEqual(self.ledger.receipt_count(self.player), 0)
        self.ledger.grant(self.player, self.mission, self.reward, 100)
        self.assertEqual(self.ledger.balance(self.player), 100)

    def test_lost_response_after_commit_replay_returns_original_receipt(self):
        with self.assertRaises(SimulatedCrash):
            self.ledger.grant(self.player, self.mission, self.reward,
                              lose_response_after_commit=True)
        self.assertEqual(self.ledger.balance(self.player), 100)
        replay = self.ledger.grant(self.player, self.mission, self.reward, 100)
        self.assertTrue(replay["replayed"])
        self.assertEqual(self.ledger.balance(self.player), 100)
        self.assertEqual(self.ledger.receipt_count(self.player), 1)

    def test_invalid_reward_rejected(self):
        with self.assertRaises(ValueError):
            self.ledger.grant(self.player, self.mission, "client-invented-reward")
        self.assertEqual(self.ledger.balance(self.player), 0)


if __name__ == "__main__":
    unittest.main(verbosity=2)
