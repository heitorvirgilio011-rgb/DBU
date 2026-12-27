"""TX165: schema capability probe for repeatable mission reward identities.
This is an isolated SQLite contract probe, not a Minecraft/Forge integration test.
It reproduces the TX148 schema and checks whether it can represent the TX140 key:
(player_id, mission_instance_id, reward_id).
"""
import sqlite3

TX148_SCHEMA = """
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
REQUIRED_IDENTITY_COLUMNS = {"player_id", "mission_instance_id", "reward_id"}

def inspect_schema():
    db = sqlite3.connect(":memory:")
    db.executescript(TX148_SCHEMA)
    columns = {row[1] for row in db.execute("PRAGMA table_info(mission_reward_claim)")}
    missing = sorted(REQUIRED_IDENTITY_COLUMNS - columns)
    db.close()
    return missing

if __name__ == "__main__":
    missing = inspect_schema()
    if missing:
        print("GAP_REPRODUCED: TX148 claim schema cannot express TX140 repeatable reward identity.")
        print("Missing columns: " + ", ".join(missing))
    else:
        print("SCHEMA_CAPABILITY_PRESENT: review unique constraint and migration before acceptance.")
