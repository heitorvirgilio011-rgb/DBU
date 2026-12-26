# DBU TX119 — Gate 2 readiness audit

Date: 2026-12-25
Scope: documentary audit only, isolated branch; no code integration and no approval of Gate 2.

## Source-of-truth review

Reviewed GitHub issues #30, #32, #27, #31 and #33, plus TX116, TX117 and TX118 records and the TX117 persistence implementation.

The official roadmap in #30 defines:
- Stage 1 (08/12/2026–04/01/2027): clean Forge 1.20.1 / Java 17 foundation, reproducible build, JAR, Minecraft startup and disposable test world. Its gate requires independent reproduction in an isolated environment.
- Stage 2 / Gate 2 (05/01/2027–01/02/2027): minimum Saiyajin profile, character data, simple attributes, essential UI, persistence after exit/re-entry and client/server synchronization. Its gate requires save/relog and two clients tested when the environment is available.

Therefore Gate 2 is a future acceptance gate relative to this audit date. The current blocking predecessor is Stage 1. Do not relabel Stage 1 evidence as Gate 2 evidence.

## Evidence classification

| Evidence | What it proves | What it does not prove |
|---|---|---|
| TX117 Python profile store, 7 local tests (reported) | A reference model for conservative file writes and backup-candidate handling | Java implementation, Forge lifecycle, multiplayer, process locking or crash consistency on target filesystem |
| TX118 Python schema validation, 9 local tests (reported) | Regression coverage for bool-as-int schema-version bug in the Python reference model | Java/Forge persistence or Gate 2 acceptance |
| TX116 bootstrap checklist | Security and acquisition criteria documented | JDK 17, downloaded MDK, verified Wrapper, successful build, JAR or Minecraft startup |
| Forge official page | Forge 1.20.1-47.4.32 is listed Latest/Recommended; MDK SHA-1 published | That this environment downloaded or verified the MDK |

## Gate 2 acceptance matrix

| Requirement from #30 | Required proof | Current status |
|---|---|---|
| Minimum Saiyajin profile | Java domain model + creation test in Forge project | NOT RUN |
| Character data contract | Versioned schema, validation and compatibility rules reviewed by CODEX/VAULT | PARTIAL (Python reference only) |
| Simple attributes | Server-authoritative attribute model + bounds/invalid-input tests | NOT RUN |
| Essential UI | Client screen bound to server-approved character state | NOT RUN |
| Persistence after exit/re-entry | Save, close process/world, reopen and verify exact state | NOT RUN |
| Client/server synchronization | Server owns canonical state; client receives validated snapshot | NOT RUN |
| Two-client test | Two clients observe consistent state; unauthorized client mutation rejected | NOT RUN |
| Independent reproduction | Clean checkout, recorded environment, logs and repeated tests by OMEGA/SENTINEL | NOT RUN |

No requirement above is PASS based solely on TX117/TX118.

## Blocking predecessor — Stage 1

Current recorded environment lacks JDK 17, Gradle and the Forge MDK; prior acquisition attempts reported DNS resolution failure for maven.minecraftforge.net. The runtime's Java 21 probe is not a substitute for executing on JDK 17. Stage 1 remains BLOCKED until:
1. JDK 17 runtime and compiler are available and their versions/paths are recorded.
2. Official Forge MDK is downloaded and its computed SHA-1 matches the published value.
3. Gradle Wrapper distribution URL, distribution SHA-256 and Wrapper JAR integrity are verified before execution.
4. A clean isolated Forge project builds successfully; full log, exit code, JAR path/size and SHA-256 are recorded.
5. JAR starts in a disposable Minecraft instance/world.
6. Independent reproduction is completed.

Official Forge page (checked 2026-12-25): https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
Published MDK SHA-1 for 1.20.1-47.4.32: bddc4cafd9e0d28d504e59a77e2eb092d7516502
Gradle Wrapper verification: https://docs.gradle.org/current/userguide/gradle_wrapper.html
Gradle build security: https://docs.gradle.org/current/userguide/securing_build_tool.html

## Architecture decisions required before Java persistence implementation

CODEX + VAULT must explicitly decide:
- Stable player identity key (UUID; never display name).
- Schema versioning and strict type/range validation.
- Server-authoritative writes; client cannot write canonical progression.
- Atomic replacement and backup retention policy.
- Recovery is explicit and observable; corrupt/future primary is never silently overwritten.
- Duplicate-save prevention and concurrency strategy for integrated server vs dedicated server.
- Migration policy: no legacy DBUH1/DBUS1 migration without separate approved specification and fixture tests.
- Failure behavior when disk is full, process exits during write, or backup is corrupt.
- Network payload validation and size limits; never trust client-supplied attributes/rewards.

## Scope and safety

- This is an audit document, not implementation.
- Python reference tests are not Forge or game tests.
- No JAR, in-game test, dedicated-server test, or two-client test is claimed.
- No changes to main, legacy code, saves, installations, textures or Resource Packs.
- No DMZ/DBC source or assets copied.
- No merge, publication or monetization.
- Gate 2 remains PENDING; Stage 1 remains BLOCKED by environment.

## Next owners and acceptance

1. DEVOPS/FORGE: unblock JDK 17 + MDK + verified Gradle; acceptance is successful isolated build and startup.
2. CODEX/VAULT: write Java persistence/network contracts after Gate 1 bootstrap exists; acceptance is reviewed contract with failure semantics.
3. SENTINEL: convert each Gate 2 row above into executable test cases.
4. PHOENIX: create failing tests for duplicate writes, corrupt/future schema, interrupted writes and client tampering once Java modules exist.
5. OMEGA: independently replay tests from a clean checkout.
6. ARGUS: audit evidence and verify no test touches real saves.
7. ATHENA: reconcile the declared 14 sectors / 60 functions target against the supplied roster (currently 12 sectors / 58 listed functions); do not invent missing roles.

**Decision:** Do not claim Gate 2 readiness or start its acceptance clock from Python-only reference evidence. First unblock and pass Stage 1, then implement and test the Java/Forge vertical slice.
