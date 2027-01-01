# TX251 — Gradle/Mavenizer JVM evidence audit (2027-01-01)

## Scope
One bounded forensic pass against the isolated DBU laboratory branch. No gameplay code, production branch, save, release, or publication changed.

## Sources inspected
- Commit TX250: e7d61a3b05ac55f3d5b363071c8f55c9d14ed281.
- Workflow: .github/workflows/tx205-forge-build.yml at TX250.
- Build configuration: mod/build.gradle, mod/settings.gradle, mod/gradle.properties, mod/gradle/wrapper/gradle-wrapper.properties.
- GitHub Actions run 52966063159, job 164044144811, attempt 2; decoded job log inspected.

## New verified findings
1. The workflow's TX221 diagnostic is not measuring Gradle's JVM. Its line labelled GRADLE_JAVA_HOME executes `./gradlew ... help` and then prints the shell's `JAVA_HOME`; it therefore repeats the environment variable instead of reading the daemon's `java.home`.
2. Gradle's own `--version` output in the failed run reports Launcher JVM 17.0.21.1 and Daemon JVM `/usr/lib/jvm/temurin-17-jdk-amd64`.
3. The ForgeGradle configuration-cache failure explicitly reports Mavenizer child process executable `/usr/lib/jvm/temurin-25-jdk-amd64/bin/java`.
4. The stack trace identifies `net.minecraftforge.gradle.internal.MavenizerValueSource.obtain` calling Gradle `ExecOperations.javaexec`. The child fails in Mavenizer task `mergeMappings`; nested cause is `java.net.http.HttpTimeoutException: request timed out`.
5. The checked-in mod build requests Java toolchain 17 (`java.toolchain.languageVersion = JavaLanguageVersion.of(17)`). settings.gradle applies Foojay toolchain resolver 1.0.0. Neither fact, alone, proves why this JavaExec child was launched with Java 25.
6. TX250's interpretation is therefore incomplete: the daemon JVM is now independently verified as 17; only the Mavenizer child selection remains unexplained. The network timeout is a separate observed failure and may recur after JVM selection is fixed.
7. TX250's commit has no push-triggered workflow run. The TX205 workflow is configured with push path filters `mod/**` and `.github/workflows/tx205-forge-build.yml`, and also offers `workflow_dispatch`. A documentation-only push is intentionally filtered out.

## Corrective diagnostic recommendation (not yet applied)
- Replace the misleading TX221 GRADLE_JAVA_HOME line with a Gradle init script or small diagnostic task that prints `System.getProperty("java.home")`, `java.version`, and `java.vendor` from inside the Gradle process.
- Capture the full Mavenizer JavaExec executable and environment at the point of invocation. Do not force Java 17 or edit toolchain settings until the executable-selection source is identified.
- Add `mod/gradle/**`, `mod/gradle.properties`, `mod/build.gradle`, and `mod/settings.gradle` to the workflow's push paths so future build-configuration changes trigger CI. Keep the existing `workflow_dispatch` option for manual validation.
- Rerun on an isolated commit; distinguish JVM selection from the independent Mavenizer HTTP timeout.

## Acceptance criteria for next implementation pass
1. Diagnostic output reports the actual Gradle daemon `java.home`, not an echoed shell variable.
2. Evidence identifies the Mavenizer JavaExec executable-selection source.
3. CI run is tied to the diagnostic commit.
4. If build passes: JAR SHA-256, GameTests, disposable server startup/shutdown, and client smoke are captured separately.
5. No merge to main without founder approval.

## Evidence links
- TX250: https://github.com/heitorvirgilio011-rgb/DBU/commit/e7d61a3b05ac55f3d5b363071c8f55c9d14ed281
- Failed TX205 run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52966063159
- Workflow at TX250: https://github.com/heitorvirgilio011-rgb/DBU/blob/e7d61a3b05ac55f3d5b363071c8f55c9d14ed281/.github/workflows/tx205-forge-build.yml
- Build configuration: https://github.com/heitorvirgilio011-rgb/DBU/blob/e7d61a3b05ac55f3d5b363071c8f55c9d14ed281/mod/build.gradle
- Gradle daemon documentation: https://docs.gradle.org/current/userguide/gradle_daemon.html

## Ownership / next action
- DEVOPS + TOOLSMITH: repair TX221 instrumentation and inspect Mavenizer JavaExec selection.
- CODEX: review the minimal CI-only change.
- FORGE: rerun only after the diagnostic patch is committed.
- SENTINEL, OMEGA, ARGUS: validate build, regression, and artifact evidence independently.
