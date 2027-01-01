# TX252 — CI JVM instrumentation and trigger correction (2027-01-01)

## Scope
One bounded infrastructure correction on the isolated laboratory branch. No gameplay code, production branch, saves, release, or publication changed.

## Last record read
- TX251 commit: 6864f5456afad6a34593c150661110422a5d5c6f.
- TX251 identified that the old TX221 line echoed shell JAVA_HOME after invoking Gradle; it did not inspect the JVM executing Gradle.
- TX251 evidence says Gradle Launcher and Daemon were Java 17, while the ForgeGradle Mavenizer child was Java 25 and timed out during mergeMappings.

## Changes applied
Workflow: .github/workflows/tx205-forge-build.yml

1. Replaced the misleading TX221 GRADLE_JAVA_HOME echo with a temporary Gradle init script that prints System.getProperty("java.home"), java.version, and java.vendor from inside the Gradle process.
2. Kept shell JAVA_HOME and PATH java as separate environment evidence.
3. Expanded push path filters to include:
   - mod/**
   - mod/gradle/**
   - mod/gradle.properties
   - mod/build.gradle
   - mod/settings.gradle
   - .github/workflows/tx205-forge-build.yml

## GitHub evidence
- Commit: fdf5fa3f997022442aeee8acca60369215dd55d5
- Workflow blob SHA after write/readback: b4d9e7f03c726fb847b3811c94ce31f1d57ef941
- Readback checks: actual JVM marker present; misleading GRADLE_JAVA_HOME expression absent; all four build-configuration path filters present.
- Push workflow runs queried for this exact commit: none returned at verification time.

## Validation status
- GitHub write: PASS.
- Exact-commit readback: PASS.
- Static content checks: PASS.
- CI execution: PENDING; no run associated with this commit was returned.
- Build/JAR/GameTests/server/client: NOT RUN in this round.
- Mavenizer child Java 25 root cause: STILL OPEN. This patch measures the Gradle process accurately but does not yet instrument the JavaExec child itself.

## Acceptance criteria for next round
1. Obtain a push-triggered or manual TX205 run for this commit.
2. Confirm actual Gradle process java.home/version/vendor in tx221-java-resolution.log.
3. Instrument or inspect the ForgeGradle Mavenizer JavaExec executable selection to explain Java 25; do not force a JVM without evidence.
4. Keep the network timeout as a separate failure category.
5. If build succeeds, verify JAR hash, GameTests, disposable server startup/shutdown, and isolated client smoke independently.

## Ownership / next action
- DEVOPS + TOOLSMITH: verify workflow execution and trace Mavenizer child executable selection.
- CODEX: review the minimal workflow-only change.
- FORGE: validate the build only after diagnostic evidence is available.
- SENTINEL: inspect test results.
- OMEGA: perform independent regression.
- ARGUS: audit logs and artifacts.

No merge to main without founder approval.
