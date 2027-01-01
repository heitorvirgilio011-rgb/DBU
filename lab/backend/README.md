# DBU backend lab — TX252

A dependency-free Java 17 prototype of the unique mission-reward invariant.

## Run locally

```sh
mkdir -p out
javac --release 17 -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.envisiongames.dbu.progress.RewardLedgerTest
```

Expected output: `TX252 TESTS PASSED: 6 scenarios`.

## Scope and limitations

- Server-domain prototype only; not wired into Forge events, packets, Player Capability, or SavedData.
- In-memory only: process restart loses the ledger. Durable storage, journal recovery, schema migration, and reconnect integration remain unimplemented.
- The synchronized critical section demonstrates one-process idempotency, not cross-process or multi-server coordination.
- Callers must derive authenticated player identity, ownership, mission completion, and reward membership from trusted server state.
- No legacy saves are read or modified.
