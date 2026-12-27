"""Independent SQLite process-restart probe for the DBU reward-ledger contract.
This is not a test of Forge or the TX141 Python implementation; it verifies
SQLite durable state/replay semantics with synthetic IDs and a temp database.
"""
import sqlite3
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

WORKER = r'''
import sqlite3, sys
p, player, mission, reward = sys.argv[1:]
db = sqlite3.connect(p, isolation_level=None)
db.execute("CREATE TABLE IF NOT EXISTS wallet(player TEXT PRIMARY KEY, tp INTEGER NOT NULL CHECK(tp>=0))")
db.execute("CREATE TABLE IF NOT EXISTS receipts(k TEXT PRIMARY KEY, player TEXT NOT NULL, amount INTEGER NOT NULL CHECK(amount>0))")
db.execute("BEGIN IMMEDIATE")
k = player + ':' + mission + ':' + reward
row = db.execute("SELECT amount FROM receipts WHERE k=?", (k,)).fetchone()
if row is None:
    db.execute("INSERT OR IGNORE INTO wallet VALUES(?,0)", (player,))
    db.execute("INSERT INTO receipts VALUES(?,?,100)", (k, player))
    db.execute("UPDATE wallet SET tp=tp+100 WHERE player=?", (player,))
db.execute("COMMIT")
db.close()
# Deliberately exit without returning an acknowledgement to model lost response.
'''

class RestartRecoveryTests(unittest.TestCase):
    def test_committed_reward_survives_process_exit_and_replay(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = str(Path(tmp) / 'ledger.sqlite')
            ids = ['synthetic-player-144', 'saiyajin-intro-restart-001', 'tp-first-clear']
            first = subprocess.run([sys.executable, '-c', WORKER, path, *ids], capture_output=True, text=True, timeout=15)
            self.assertEqual(first.returncode, 0, first.stderr)
            second = subprocess.run([sys.executable, '-c', WORKER, path, *ids], capture_output=True, text=True, timeout=15)
            self.assertEqual(second.returncode, 0, second.stderr)
            db = sqlite3.connect(path)
            balance = db.execute('SELECT tp FROM wallet WHERE player=?', (ids[0],)).fetchone()[0]
            receipts = db.execute('SELECT COUNT(*) FROM receipts WHERE player=?', (ids[0],)).fetchone()[0]
            db.close()
            self.assertEqual(balance, 100)
            self.assertEqual(receipts, 1)

if __name__ == '__main__':
    unittest.main(verbosity=2)
