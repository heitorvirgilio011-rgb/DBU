# TX150 — Gate 1 / Etapa 1 acceptance matrix

Date: 2026-12-27
Scope: convert the authoritative DBU 2.0 issue #30 criteria into an auditable acceptance checklist.
Status: planning artifact only. No Java 17 install, MDK download, Gradle build, JAR, Minecraft launch, or gameplay test is claimed by this record.

## Authority and boundaries

- Source of truth: https://github.com/heitorvirgilio011-rgb/DBU/issues/30
- Target: Minecraft 1.20.1 + Forge + Java 17 (64-bit).
- DBU 2.0 is a clean, original project. The existing DBU repository is coordination/documentation; DBUltimate remains legacy.
- No old source, DMZ/DBC code, textures, models, sounds, animations, or saves are imported or modified.
- No merge, publication, monetization, or change to the official project is authorized by this artifact.

## Acceptance matrix

| ID | Requirement | Evidence required | Reproduction / review | Current state |
|---|---|---|---|---|
| G1-01 | Isolated technical project exists in founder-approved repository | Repository URL, owner, visibility, default branch, initial commit | Founder confirms repository decision; inspect tree and branch protections | BLOCKED: repository identity/visibility not yet selected in issue #30 |
| G1-02 | JDK 17 x64 installed and authenticated | Vendor, exact version, archive URL, published SHA-256, locally computed SHA-256, signature result where supplied, `java -version`, `javac -version` | Independent reviewer recomputes checksum and runs both commands | BLOCKED: current executor has OpenJDK 21.0.12.1 only; Java 17 absent |
| G1-03 | Forge MDK 1.20.1 selected and verified | Exact version, official URL, published checksum, local checksum, extracted file list | Reviewer independently verifies checksum and MDK contents | BLOCKED: MDK not downloaded |
| G1-04 | Gradle Wrapper is present and reproducible | `gradlew`, `gradlew.bat`, wrapper properties and distribution checksum | Run wrapper with JDK 17; capture full output and exit code | BLOCKED: Gradle not installed; wrapper not yet available |
| G1-05 | Clean mod project compiles | Commit SHA, command, JDK/Forge/Gradle versions, complete build log, exit code | Fresh checkout; run `./gradlew build` | NOT RUN |
| G1-06 | JAR artifact is identifiable | Exact JAR path/name, byte size, SHA-256, build log and source commit | Recompute SHA-256 from downloaded artifact | NOT RUN — no JAR |
| G1-07 | Client launches in disposable instance | Instance manifest, launch command/profile, full latest.log, exit status | Fresh disposable instance; no production installation or real save | NOT RUN |
| G1-08 | Dedicated server launches | Server files/manifest, command, logs, exit status | Fresh disposable server; verify startup and clean shutdown | NOT RUN |
| G1-09 | Independent reproduction | Reviewer identity, clean environment, commands, logs, artifact SHA-256 | Rebuild from documented commit and compare reproducibility evidence | NOT RUN |
| G1-10 | Safety boundary preserved | Confirmation no legacy files/saves/assets touched; no merge/release | Inspect changed paths and Git history | PASS for this documentation-only change |

## Environment observation captured for this run

Executor inspection on Debian 13.3 x86_64:
- `java -version`: OpenJDK 21.0.12.1 (2026-08-18).
- `javac -version`: 21.0.12.1.
- `gradle --version`: command not found.
- DNS lookup for `learn.microsoft.com` failed: `Could not resolve host`.
- HTTPS request to the Microsoft Learn download page failed for the same DNS-resolution reason.

This is a concrete environment block, not evidence that the user's computer or another runner is blocked. Public documentation was reachable through web research in this run.

## Current public toolchain references (checked 2026-12-27)

- Official Forge 1.20.1 page lists 47.4.32 as Latest and Recommended, dated 2026-12-18. MDK SHA-1 listed there: `bddc4cafd9e0d28d504e59a77e2eb092d7516502`.
  https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Microsoft Learn lists Microsoft Build of OpenJDK 17.0.21.1-1 LTS for Linux x64 and provides SHA-256 / signature files. The checksum must be fetched and verified locally before installation.
  https://learn.microsoft.com/en-us/java/openjdk/download/

## Next owner and exit criteria

- TOOLSMITH / SANDBOX: provide an executor with working DNS + HTTPS or a founder-approved local JDK 17 archive.
- JUSTICE: verify vendor provenance, SHA-256 and signature; do not accept an unverified binary.
- FORGE: acquire and verify the MDK only after JDK 17 is authenticated.
- DEVOPS: run the Gradle Wrapper and preserve full logs/exit codes.
- SENTINEL: launch a disposable client and dedicated server.
- ARGUS: independently reproduce the build and inspect the artifact hash.
- JARVIS: report only PASS / FAIL / BLOCKED / NOT RUN with links to evidence.
- Founder: approve the new technical repository identity and any strategic integration.

Gate 1/Etapa 1 remains OPEN until G1-01 through G1-09 have the required evidence and independent reproduction. This matrix does not itself pass the gate.
