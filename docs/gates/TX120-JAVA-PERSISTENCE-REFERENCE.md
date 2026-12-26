# DBU TX120 — Java persistence contract experiment
Date: 2026-12-25 (America/Sao_Paulo)

## Sector / task
Engineering (CODEX + VAULT), Quality (PHOENIX + SENTINEL). Delimited task: translate TX117/TX118 conservative persistence invariants into a Java 17-compatible standard-library reference and execute local tests. No Forge integration.

## Local delivery
Package: dbu-tx120.zip
SHA-256: a147c9dd009e7d505e9677d44d4b557f0de0063914bcbd967dfc9e1fc54b5a2b
Contains src/ProfileStore.java, test/ProfileStoreTest.java, README.md, docs-TX120.md, toolchain and test logs.
The source and tests are in the attached evidence package; this GitHub record documents the experiment and acceptance boundaries.

## Implementation
- Versioned binary envelope (DBUP, schema 1), stable UUID identity and bounded integer attributes.
- States: ABSENT / VALID / INVALID / FUTURE / RECOVERED_BACKUP.
- Temporary file write, file force, backup candidate preservation and atomic replacement only.
- Refuses to overwrite corrupt/future primaries; refuses save when a backup exists without a primary.
- Refuses non-atomic move fallback.

## Test evidence
Toolchain: OpenJDK/Javac 21.0.12.1.
Command: javac --release 17 -Xlint:all -d out src/ProfileStore.java test/ProfileStoreTest.java && java -cp out dbu.lab.persistence.ProfileStoreTest
Result: **8/8 PASS**.
This targets Java 17 APIs/bytecode but did NOT execute on a Java 17 runtime.

Tests: absent; round-trip; backup creation; corrupt primary exposes backup candidate; corrupt primary cannot be overwritten; future schema remains FUTURE; invalid attribute rejected; backup-only state blocks save.

## Unresolved risks and limits
- No cross-process lock: multiple JVMs or concurrent server writers are unsafe. Must be serialized by a single server-authoritative persistence coordinator or reviewed lock strategy.
- No Forge/Minecraft/Gradle/JDK17 runtime/real save/server/multiplayer test.
- No crash injection at every filesystem operation, power-loss test, checksum/authentication, migration, or compatibility commitment.
- Atomic move unsupported => fail closed. Directory fsync and platform behavior require target OS/filesystem validation.
- Recovery candidate is surfaced, never auto-restored.
- Binary format is experimental and MUST NOT be used for player saves.

## Next owners and acceptance
- CODEX/VAULT: review format and choose concurrency, durability, migration and corruption policy.
- PHOENIX/SENTINEL: add fault injection at temp write, backup copy, backup replace, primary replace and directory sync; expected old-or-new valid state, never partial acceptance.
- OMEGA: independent clean-checkout replay.
- ARGUS: independent code/evidence audit and confirm no real save touched.
- FORGE/DEVOPS/SANDBOX: continue Stage 1 unblock separately; this prototype does not satisfy it.

## Gate decision
Stage 1 remains BLOCKED by unavailable JDK 17 runtime, Gradle/MDK acquisition and successful Forge build/startup evidence. Gate 2 remains PENDING. TX120 is a Java reference prototype only, not a Forge artifact and not a Gate 2 PASS.