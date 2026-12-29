# TX197 — Static review of Gradle build configuration
Date: 2026-12-29

## Scope
A bounded, read-only review of the experimental TX196 branch after the Wrapper JAR mismatch. No Gradle/Wrapper code was executed. No project files other than this report were changed.

## Repository evidence re-read
- TX196 report: `docs/reports/TX196-WRAPPER-JAR-INTEGRITY-BLOCK-20261229.md`
- Wrapper properties blob: `054d7e0fe441aec189eb0f2d01c5fcd839402d7f`
- Wrapper JAR blob: `e6441136f3d4ba8a0da8d277868979cfbc8ad796`
- Module build script: `mod/build.gradle`
- Settings script: `mod/settings.gradle`
- Gradle properties: `mod/gradle.properties`

The Wrapper JAR Git blob is unchanged from TX196. TX196 records the retrieved 43,453-byte file's computed SHA-256 as `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`, which differs from Gradle's published 9.8.2 Wrapper JAR SHA-256 `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`. This run re-fetched and confirmed the same Git blob identity; it did not independently recompute the binary digest.

## Static findings
1. `mod/gradle/wrapper/gradle-wrapper.properties` pins Gradle 9.8.2 and has the official binary distribution checksum `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`. This protects the downloaded distribution, not the checked-in Wrapper JAR.
2. `mod/settings.gradle` declares `org.gradle.toolchains.foojay-resolver-convention` version `1.0.0`.
3. `mod/build.gradle` declares ForgeGradle with range `[7.0,8)` and Forge Renamer with dynamic version `1.1.8+`. These are not exact pins; plugin resolution can change across dates.
4. The module build script declares a Maven publication target at the local project directory `mod/repo`. No publication task was run and no artifact was published.
5. `mod/gradle.properties` enables parallel execution, configuration cache, and configuration-on-demand. These settings are not evidence of a failure, but their compatibility must be established by a real build before relying on cached results.
6. The visible module build registers six self-test JavaExec tasks as dependencies of `check`: Core, Combat, Customization, Form, Story, and Progression.

## Decision
Keep the Wrapper execution block in place. Do not invoke `./gradlew`, open the project in an IDE that auto-syncs Gradle, or run build scripts until the Wrapper JAR is replaced/verified from an independently trusted official source and the static review is completed.

## Next safe action
- AEGIS: obtain the official Gradle 9.8.2 Wrapper JAR from Gradle's official distribution/checksum source using a trusted retrieval path; verify exact SHA-256 before replacement.
- CODEX / FORGE: after integrity verification, decide whether to pin exact ForgeGradle and Renamer versions. Do not guess version numbers.
- SANDBOX: inspect remaining root scripts/buildSrc and execute only in a disposable environment with JDK 17 after the Wrapper gate passes.
- SENTINEL: run all six suites and preserve raw logs.
- OMEGA: repeat regression independently.
- ARGUS: verify binary hash, build logs, test results, and artifact hash.

## Evidence classification
- GitHub source retrieval and static text review: CONFIRMED.
- Wrapper JAR byte identity against TX196: same Git blob confirmed.
- Wrapper JAR digest recomputation in this run: NOT RUN.
- Wrapper execution: NOT RUN (intentionally blocked).
- Gradle build / six suites / Forge client / dedicated server: NOT RUN.
- JAR artifact: NOT PRODUCED.

## Acceptance
No Wrapper execution until official binary SHA-256 matches. Thereafter require a clean JDK 17 build, six passing suites, Forge client and disposable dedicated-server startup logs, and a SHA-256 for the resulting JAR. No main-branch changes, no merge, no real-save access, no paid runner, no publication.
