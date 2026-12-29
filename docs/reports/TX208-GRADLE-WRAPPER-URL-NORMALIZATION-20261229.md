# TX208 — Gradle Wrapper URL normalization and build unblock
Date: 2026-12-29
Branch: lab/tx202-wrapper-version-reconciliation-20261229

## Scope
Correct only the isolated Forge laboratory's Gradle distribution URL. No changes to main, no merge, no production installation, and no real-world saves accessed.

## Evidence reviewed
- TX205 run 4: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52541450306
  - JDK 17 setup passed.
  - Gradle Wrapper validation passed.
  - Distribution-check step failed before Gradle launched.
- TX205 run 5: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52553657306
  - JDK 17 setup passed.
  - Wrapper validation passed.
  - Pinned Gradle 9.8.2 distribution checksum check passed.
  - "Record Java and Gradle environment" failed when invoking ./gradlew --version.
- Inspected mod/gradle/wrapper/gradle-wrapper.properties through GitHub. The distributionUrl contained a double-escaped separator:
  distributionUrl=https\\://services.gradle.org/distributions/gradle-9.8.2-bin.zip
  This yields an invalid URL value after Java properties unescaping and explains why the wrapper could not launch Gradle.
- Official Gradle checksum reference: https://gradle.org/release-checksums/
  Gradle 9.8.2 binary distribution SHA-256:
  21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607

## Changes made
1. Updated mod/gradle/wrapper/gradle-wrapper.properties to use the canonical unescaped URL:
   distributionUrl=https://services.gradle.org/distributions/gradle-9.8.2-bin.zip
2. Kept the official distributionSha256Sum unchanged.
3. Tightened TX205 workflow validation to assert the exact canonical URL and exact checksum before invoking the wrapper.

Commits:
- Properties correction: fb94f53ed0de23f08190b306c2348cf353b3e99d
- Exact URL/checksum assertion: 45667f42c1311ad8c5fa42bed7a5364aab96b739

Files:
- mod/gradle/wrapper/gradle-wrapper.properties
- .github/workflows/tx205-forge-build.yml

## Current execution state
TX205 run 6 was triggered by the properties correction:
https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52564794447
Status rechecked after launch: run 6 is in progress. Steps 1–6 have passed, including JDK 17 setup, Wrapper validation, official distribution checksum/URL assertion, and `./gradlew --version`. Step 7 (`./gradlew --no-daemon clean build --stacktrace`) is actively running. Run 6 uses head commit fb94f53ed0de23f08190b306c2348cf353b3e99d, so it includes the corrected properties URL but predates the later workflow tightening commit 45667f42c1311ad8c5fa42bed7a5364aab96b739. The build result remains pending; do not infer success.

## Acceptance criteria
- Run 6 reaches and completes ./gradlew --version.
- Gradle 9.8.2 starts under JDK 17.
- The subsequent clean build and all six declared verification suites complete successfully.
- A JAR is produced and its SHA-256 is recorded.
- Only after CI success, test launch in a disposable Forge 1.20.1 instance. CI compilation is not proof of game launch.

## Ownership / next action
- SANDBOX + FORGE: inspect run 6 and capture Gradle startup/build output.
- CODEX: diagnose any ForgeGradle compatibility failure only after Gradle starts.
- SENTINEL: verify the six configured self-test suites.
- OMEGA: independent regression after a successful build.
- ARGUS: audit artifacts and logs.
- PHOENIX: reproduce and fix any actual failing defect with its module owner.

No code from DMZ/DBC was copied. No public release, monetization, official merge, or real save access occurred.
