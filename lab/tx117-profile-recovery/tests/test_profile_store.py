import json, tempfile, unittest
from pathlib import Path
from src.profile_store import AtomicProfileStore, LoadState, UnsafeProfileWrite

def profile(player="player-1", level=3):
    return {"schemaVersion": 1, "playerId": player, "attributes": {"level": level, "tp": 120}}

class ProfileStoreTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.path = Path(self.tmp.name) / "profile.json"
        self.store = AtomicProfileStore(self.path)
    def tearDown(self):
        self.tmp.cleanup()
    def test_absent_then_round_trip(self):
        self.assertEqual(self.store.load().state, LoadState.ABSENT)
        self.store.save(profile())
        self.assertEqual(self.store.load().profile, profile())
    def test_interruption_before_replace_keeps_old_profile(self):
        self.store.save(profile(level=3))
        with self.assertRaises(RuntimeError):
            self.store.save(profile(level=99), fail_before_replace=True)
        self.assertEqual(self.store.load().profile["attributes"]["level"], 3)
    def test_future_schema_is_not_rewritten(self):
        future = {"schemaVersion": 9, "playerId": "p", "attributes": {"x": 1}, "futureField": True}
        original = json.dumps(future)
        self.path.write_text(original)
        self.assertEqual(self.store.load().state, LoadState.FUTURE)
        with self.assertRaises(UnsafeProfileWrite):
            self.store.save(profile())
        self.assertEqual(self.path.read_text(), original)
    def test_invalid_primary_is_preserved_and_backup_offered(self):
        self.store.save(profile(level=4))
        self.store.save(profile(level=5))
        self.path.write_text("{broken")
        result = self.store.load()
        self.assertEqual(result.state, LoadState.RECOVERED_BACKUP)
        self.assertEqual(result.profile["attributes"]["level"], 4)
        self.assertEqual(self.path.read_text(), "{broken")
    def test_recovery_candidate_cannot_be_overwritten_implicitly(self):
        self.store.save(profile(level=4))
        self.store.save(profile(level=5))
        self.path.write_text("{broken")
        with self.assertRaises(UnsafeProfileWrite):
            self.store.save(profile(level=99))
        self.assertEqual(self.path.read_text(), "{broken")
    def test_invalid_without_backup_is_not_overwritten(self):
        self.path.write_text("not-json")
        with self.assertRaises(UnsafeProfileWrite):
            self.store.save(profile())
        self.assertEqual(self.path.read_text(), "not-json")
    def test_boolean_schema_version_is_invalid_on_load(self):
        self.path.write_text(json.dumps({"schemaVersion": True, "playerId": "p", "attributes": {}}))
        self.assertEqual(self.store.load().state, LoadState.INVALID)

    def test_boolean_schema_version_is_rejected_on_save(self):
        with self.assertRaises(UnsafeProfileWrite):
            self.store.save({"schemaVersion": True, "playerId": "p", "attributes": {}})

    def test_bad_envelope_rejected(self):
        with self.assertRaises(UnsafeProfileWrite):
            self.store.save({"schemaVersion": 1, "playerId": "", "attributes": {}})

if __name__ == "__main__":
    unittest.main(verbosity=2)
