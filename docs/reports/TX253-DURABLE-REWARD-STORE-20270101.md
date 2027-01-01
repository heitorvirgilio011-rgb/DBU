# TX253 — Durable reward store prototype

Date: 2027-01-01
Branch: `lab/tx253-durable-reward-store-20270101`
Scope: isolated Java 17 backend laboratory; no Forge/game integration.

## Delivery
- Added `DurableRewardStore`, a standalone file-backed reward ledger.
- Snapshot format has a magic value and schema version.
- Writes a temporary file, forces file contents, then replaces the target using atomic move when supported (documented fallback otherwise).
- Loads and validates the snapshot before exposing state.
- Persists claim identity and amount; balances are reconstructed from claims.
- A duplicate claim after process/store reconstruction returns `ALREADY_CLAIMED`.
- Corrupt or unsupported files fail closed; constructor does not overwrite them.

## Test harness
`DurableRewardStoreTest` covers:
1. first claim is credited;
2. balance survives constructing a new store instance (restart simulation);
3. duplicate claim after reconstruction is rejected and balance unchanged;
4. corrupt file is rejected.

## Important limits
- This is a single-process, single-writer prototype. It does not provide cross-process locking or distributed transactions.
- Atomic move is attempted; filesystems without support use a replace fallback, which is not equivalent to atomic replacement.
- Directory metadata is not fsynced; power-loss durability guarantees are therefore not complete.
- No Forge SavedData/Capability adapter, player authentication, mission authority, client sync, or real server restart test is included.
- Do not use on real saves. Do not integrate into the official project yet.

## Acceptance
Await GitHub Actions TX253 result. Follow-up: independent OMEGA regression and ARGUS review, then decide whether to add a Forge adapter in a disposable server harness.

## Public technical reference check (2027-01-01)

- Forge 1.20.1 Saved Data documentation: https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/
  - SavedData is level-scoped; it must call setDirty after mutation or the save hook will not be triggered.
  - The Overworld is the recommended anchor when data must span dimensions.
- Forge getting-started documentation: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
  - Forge development requires a 64-bit Java 17 JDK/JVM and recommends testing a dedicated server.

Architecture implication: do not treat this standalone file store as the final Forge persistence adapter. Evaluate player-attached Capability for per-player profile data and a server/Overworld SavedData ledger for global reward claims, with explicit setDirty and server-authoritative validation. This requires a separate design review and disposable-server test.

Research limitations: one primary Forge documentation source was consulted for the SavedData behavior; this is authoritative API guidance, not independent community corroboration. No external contact was made.
