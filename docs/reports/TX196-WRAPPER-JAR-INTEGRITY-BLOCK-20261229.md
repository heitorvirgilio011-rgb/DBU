# TX196 — Gradle Wrapper JAR integrity verification
Date: 2026-12-29

## Scope
Read-only verification of the experimental branch `lab/tx195-gradle-wrapper-checksum-reconcile-20261229`. No wrapper code was executed and no project build was started.

## Evidence
- Repository path: `mod/gradle/wrapper/gradle-wrapper.jar`
- GitHub blob SHA: `e6441136f3d4ba8a0da8d277868979cfbc8ad796`
- Retrieved representation: Base64 via GitHub file API.
- Decoded size: 43,453 bytes.
- Computed SHA-256: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`
- Official Gradle 9.8.2 Wrapper JAR SHA-256: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`
- Result: MISMATCH.

Official reference: https://gradle.org/release-checksums/ (Gradle 9.8.2 Wrapper JAR entry).

## Decision
Treat the checked-in Wrapper JAR as unverified and do not execute `./gradlew` from this checkout yet. The distribution checksum in `gradle-wrapper.properties` is correct for Gradle 9.8.2, but it does not authenticate the Wrapper JAR itself.

## Next safe action
1. Obtain the official Gradle 9.8.2 Wrapper JAR from the official Gradle distribution endpoint or regenerate it using a separately trusted Gradle installation.
2. Verify its SHA-256 equals the official value above before replacing the experimental branch copy.
3. Inspect `settings.gradle`, root and module build scripts, and any buildSrc logic before running Gradle.
4. Only then run the build in a disposable isolated environment.

## Evidence classification
- GitHub source retrieval: CONFIRMED.
- Byte length and SHA-256 calculation: COMPLETED on retrieved bytes.
- Wrapper execution: NOT RUN (intentionally blocked).
- Gradle build / test suites / Forge launch: NOT RUN.
- JAR artifact: NOT PRODUCED.

## Ownership and acceptance
- AEGIS: verify replacement Wrapper JAR against official checksum.
- SANDBOX / FORGE: execute only after integrity gate passes, in an isolated JDK 17 environment.
- SENTINEL / OMEGA: run test suites and independent regression after build.
- ARGUS: independently confirm checksum and logs.
- Acceptance: actual Wrapper JAR hash equals official checksum; build and tests have reproducible logs; no main-branch or real-save changes.
