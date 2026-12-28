# TX184 — Reproducibility audit of the Forge bootstrap

Date: 2026-12-28
Scope: inspect the latest handoff and bootstrap branch, then attempt the smallest independent reproduction available in this executor. Documentation-only change; no source/build configuration changed.

## 1. Prior evidence read from GitHub

Issue #38 remains open and P0. Its latest handoff distinguishes founder-machine evidence from independent reproduction.

Branch inspected: `lab/tx153-forge-bootstrap-20261227`
Base commit: `aed42c4aa347db74b4c618e8164faccbea8bc1b7`
Report: `docs/reports/TX153-FORGE-BOOTSTRAP.md`

The TX153 report records on the founder's Windows machine:
- Temurin 17.0.21.1+2, 64-bit: PASS.
- Full experimental mod build: PASS, 11m20s.
- JAR: `dbuexperimental-0.0.28-tx153-bootstrap.jar`, 599261 bytes.
- SHA-256: `f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd`.
- Forge 1.20.1 / 47.4.32 client loaded the JAR in a disposable local world: PASS.
- GameTests: 60/60 PASS.
- Public branch contains only an empty bootstrap mod; the full mod source and JAR are intentionally absent.

The public bootstrap project uses Gradle Wrapper 9.8.2 and ForgeGradle 7 with dynamic plugin ranges. This exact wrapper/project is the minimal reproducibility target; changing it to 9.9.4 before reproducing would add an unnecessary variable.

## 2. Current executor attempt

The previous recorded TX155 attempt in issue #38 found:
- Java/Javac 21.0.12.1, not Java 17.
- No system Gradle.
- Git checkout failed before downloading source: `Could not resolve host: github.com`.
- Therefore `./gradlew build` was not run.

This TX184 run can read repository metadata and files through the connected GitHub integration, but does not expose a local checkout or shell/Gradle executor with the source tree. The GitHub integration is not a build runner. Consequently, a fresh local `./gradlew build` could not be honestly claimed.

## 3. Decision

- Do not change Gradle 9.8.2 in the proven TX153 minimal bootstrap yet.
- Do not pin ForgeGradle/Renamer or update Wrapper based solely on version research.
- First reproduce the existing known-good TX153 bootstrap exactly in a real executor.
- After that PASS, create a separate experiment for Gradle 9.9.4 and compare it against the 9.8.2 baseline.
- Keep the full mod JAR/source private; public bootstrap evidence is not a distributable game build.

## 4. Evidence separation

| Evidence class | Result |
|---|---|
| GitHub branch/report inspection | PASS — read through connected GitHub integration |
| Founder Windows JDK17/build/client/GameTests | PASS — reported in TX153; not independently reproduced here |
| Current executor JDK17 | BLOCKED — only prior verified executor evidence is JDK21 |
| Current executor checkout | BLOCKED — prior DNS failure; no local checkout exposed now |
| Current executor Gradle build | NOT RUN |
| New JAR / SHA-256 | NOT PRODUCED |
| Dedicated server / two-player test | NOT RUN |
| Independent regression audit | NOT RUN |

## 5. Exact unblock conditions

Provide one of:
1. A runtime with network/DNS access to GitHub and the Maven/Gradle/Forge endpoints listed in TX153; or
2. A mounted checkout/archive of branch `lab/tx153-forge-bootstrap-20261227` plus a JDK 17 installation.

Then run from `docs/lab/tx153/projeto`:
```bash
java -version
./gradlew --version
./gradlew build --no-daemon --stacktrace
```
Capture complete stdout/stderr, exit code, JDK identity, and resulting JAR SHA-256.

## 6. Functional ownership and acceptance

- Sector 09 Infrastructure: SANDBOX/DEVOPS provide an executor and checkout.
- Sector 02 Engineering: FORGE executes the exact baseline build.
- Sector 06 Quality: SENTINEL records automated checks; OMEGA repeats regression independently; ARGUS audits logs and artifact hash.
- Coordination: JARVIS.

Acceptance: an independent `BUILD SUCCESSFUL` from the TX153 minimal bootstrap under Java 17, followed by a separately recorded artifact hash. No Gate is approved by this report.

No source code, Wrapper, saves, main branch, client installation, or server was changed. No merge, release, distribution, monetization, or spend.
