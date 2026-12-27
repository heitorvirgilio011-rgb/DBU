# TX163 — GitHub Actions dispatch gate: clarification and safe path (27/12/2026)

## Scope
Re-check TX161 workflow behavior against current GitHub documentation and repository state. No workflow execution, no hosted runner, no changes to main, no code merge.

## Repository evidence inspected
- Default branch README says the main mod code has not been imported; main is a coordination/documentation branch.
- TX161 workflow exists only in `lab/tx161-manual-forge-ci-validation-20261227`.
- Workflow file declares `workflow_dispatch`, read-only `contents: read`, and jobs for JDK 17, `./gradlew clean build`, and `./gradlew runGameTestServer`.
- GitHub Actions lookup for TX161 commit and `workflow_dispatch` returned zero runs.

## Important documentation nuance
GitHub's current docs say a `workflow_dispatch` workflow must exist on the default branch to receive the dispatch event and expose the normal manual-run path. The Events documentation adds that once a workflow has run at least once, it can then be dispatched against any branch or tag using the API/CLI. Therefore, merely selecting the TX161 branch in the Actions UI is not a valid next step while the workflow has never run and exists only on the feature branch.

Sources checked on 27/12/2026:
- https://docs.github.com/en/actions/how-tos/manage-workflow-runs/manually-run-a-workflow
- https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows
- https://docs.github.com/en/actions/reference/workflows-and-actions/workflow-syntax

## Safe decision
Do not copy the workflow to `main` automatically. Although the current main README describes a coordination-only repository, adding CI configuration to the default branch is still a strategic repository change. Founder approval is required before that change. Do not use a push trigger as a workaround: it would start hosted Actions compute and may consume quota, contrary to the no-spending constraint.

## Accepted paths to resume
A. Founder approves a narrowly scoped PR that adds only this workflow file to the default branch (no mod source, no JAR, no merge of experimental code). After it exists on default branch, run it manually against the experimental TX158/TX161 branch and inspect logs.
B. Use a local/offline runner with JDK 17 and dependencies already provisioned; run `cd mod && ./gradlew --no-daemon --stacktrace clean build` and `./gradlew --no-daemon --stacktrace runGameTestServer`, preserve full logs.

## Status
- Workflow static inspection: PASS.
- GitHub Actions run: NOT RUN (zero runs found).
- Forge build: NOT RUN.
- Forge GameTests: NOT RUN.
- Client launch: NOT RUN.
- Dedicated server / two-player: NOT RUN.

## Functional ownership / acceptance
- JARVIS + THEMIS: keep change within approved scope; acceptance is explicit founder approval for default-branch CI configuration.
- DEVOPS / SANDBOX: enable safe runner path; acceptance is reproducible run ID and retained logs.
- FORGE: compile; acceptance is BUILD SUCCESSFUL.
- SENTINEL / OMEGA: execute GameTests and regression suite; acceptance is all required tests passing.
- ARGUS: independent review of run metadata and logs.
- CODEX: no architecture or gameplay change in this round.

No modifications to main, no publication, no monetization, no external contact, and no real saves or game installation touched.
