# TX230 — Xvfb command-chain correction

Date: 2026-12-31 (UTC)
Repository: heitorvirgilio011-rgb/DBU
Branch: lab/tx230-xvfb-command-chain-fix-20261231
Base: cdaee2027ccb32b5de6af41277b968ce312d8308 (TX229)
Workflow fix commit: ea5826d21211c673261bee0c9b0fc3065db0b9b8

## Scope
Correct only the isolated Forge client smoke invocation. No gameplay code, assets, saves, or official branch changes.

## Evidence reviewed
- GitHub Actions run #24: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52901771164
- Run ID: 52901771164; head SHA: cdaee2027ccb32b5de6af41277b968ce312d8308; conclusion: failure; completed 2026-12-31 04:45 UTC.
- Job: forge-build; job ID: 163778008182.
- The job log reports `xvfb-run: usage error: need a command to run`, followed by the six-minute timeout of step TX206.
- The checked-in workflow placed a shell comment containing a literal `\\n` between a backslash-continued `xvfb-run` line and the `timeout` command. This terminated the intended command chain; Gradle was then invoked outside Xvfb. This is a confirmed workflow-command construction defect, not evidence of a Forge or DBU client crash.
- The same run completed compilation, configured verification suites, Forge GameTests, client-directory isolation checks, and disposable dedicated-server smoke successfully. Client smoke failed.
- Evidence collection copied a client log of approximately 2.1 GB. Treat this as an abnormal diagnostic artifact from the malformed invocation, not a gameplay metric.

## Change
The client invocation is now one continuous command, with the explanatory comment moved above it:

```bash
ALSOFT_DRIVERS=null LIBGL_ALWAYS_SOFTWARE=1 xvfb-run -a -s "-screen 0 1280x720x24" \
  timeout --signal=TERM --kill-after=15s 300s \
  ./gradlew --no-daemon runClient -PdbuClientRunDir=build/tx210-client-smoke \
  > ../tx210-client-smoke.log 2>&1
```

The existing ResourceManager, sound-engine, and fatal-error checks remain unchanged.

## Validation status
- Static workflow edit: committed on this isolated branch.
- TX230 CI: trigger status must be checked separately; no client success is claimed in this report.
- Acceptance: Actions must show Xvfb owns the Gradle client process, then reach `Reloading ResourceManager:` and `Sound engine started`, with no fatal signatures; preserve artifact and hashes.
- If the next run still fails, inspect its fresh bounded log before changing the timeout again.

## Ownership and next step
- FORGE/DEVOPS: inspect and run the corrected CI workflow.
- SENTINEL: verify client markers and timeout behavior.
- PHOENIX: reproduce any actual client failure before changing gameplay code.
- OMEGA: repeat successful GameTest/server regression suites.
- ARGUS: independently audit the new artifact and hashes.

## Guardrails
No merge to main, publication, monetization, real-world save access, legacy modification, DMZ/DBC code copying, or texture changes. The 60-function/14-sector roster reconciliation remains a governance blocker; the supplied roster enumerates 58 functions in 12 sectors.
