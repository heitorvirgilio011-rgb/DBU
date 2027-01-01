# TX250 — CI forensic diagnosis (2027-01-01)

## Scope
One bounded diagnostic pass on the isolated branch `lab/tx237-frontal-guard-event-routing-20261231`. No gameplay source, production branch, save, release, or publication was changed.

## Latest branch state read
- Branch tip: `83023aad1f9b1a8fd273ab63559e57a10cf5c1ad` (TX249).
- TX249 commit timestamp from GitHub: 2027-01-01T01:36:55Z.
- TX249 workflow runs for event `push`: none returned.
- TX249 only added a report under `docs/reports/`; current `.github/workflows/tx205-forge-build.yml` push path filters are `mod/**` and the workflow file itself. Therefore a docs-only TX249 push does not satisfy the workflow path filter. This explains the absence of a TX249 run; it is not evidence of a disabled workflow.

## Existing real CI failure examined
- Workflow: TX205 — Forge 1.20.1 Java 17 build and regression.
- Run: `52966063159`, attempt 2; head commit `c54189952c6112b326ba2ac84d94e0b3ae94dc1c` (not TX249).
- Job: `forge-build`, job ID `164044144811`.
- Job conclusion: failure.
- JDK setup step reported OpenJDK `17.0.21.1`; `JAVA_HOME` and `PATH_JAVA` pointed to Temurin 17.
- Gradle/ForgeGradle Mavenizer child process was invoked as `/usr/lib/jvm/temurin-25-jdk-amd64/bin/java`, then failed during `mergeMappings`.
- The nested cause included `java.net.http.HttpTimeoutException: request timed out`.
- The workflow's single network-signature retry ran; the same timeout signature occurred again.
- No JAR was present under `mod/build/libs` in the evidence manifest.
- GameTests, client path checks, dedicated server smoke, and client smoke were skipped because the build step failed.

## Interpretation (do not overstate)
Two facts are established: (1) the ForgeGradle child process selected Java 25 despite the setup-java step and shell Java being Java 17; (2) the child process also encountered an HTTP timeout while executing `mergeMappings`. The available log does not yet prove why the child selected Java 25. The next diagnosis must compare the Gradle daemon JVM, `java.home`, `JAVA_HOME`, and the Mavenizer child-process selection before changing configuration. Do not classify this as a Java source compilation error.

## Current public compatibility reference
Forge's official 1.20.1 downloads page currently lists 47.4.32 as both Latest and Recommended, dated 2026-12-18. Forge's official repository lists Java 17 for Minecraft 1.18–1.20.4.
- https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- https://github.com/MinecraftForge/MinecraftForge

## Ownership / next action
- DEVOPS + TOOLSMITH: inspect Gradle daemon JVM and child-process Java selection.
- FORGE: after environment correction, rerun the isolated build on a commit that triggers the workflow.
- SENTINEL: only run GameTests after build succeeds.
- OMEGA: independent regression after a successful artifact exists.
- ARGUS: audit CI logs, artifact manifest, and SHA-256 separately.

## Acceptance criteria
1. TX251 records the exact Gradle daemon JVM and Mavenizer child JVM.
2. Corrective change is minimal and isolated; no dependency/code copying.
3. A new workflow run is tied to the corrected commit.
4. Build succeeds and produces a JAR with SHA-256.
5. GameTests and disposable server/client checks complete; their evidence is kept distinct.
6. No merge to `main` without the founder's strategic approval.

## Evidence links
- Failed run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52966063159
- Failed job log: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52966063159
- TX249 branch tip: https://github.com/heitorvirgilio011-rgb/DBU/commit/83023aad1f9b1a8fd273ab63559e57a10cf5c1ad
