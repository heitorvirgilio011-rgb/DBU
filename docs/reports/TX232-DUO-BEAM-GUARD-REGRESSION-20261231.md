# TX232 — Duo beam guard regression

Date: 2026-12-31 (UTC)
Repository: heitorvirgilio011-rgb/DBU
Scope: triage the first real regression exposed by the TX230-triggered workflow run. No gameplay code changed.

## Run evidence
- GitHub Actions run: 52909762497 (run #25)
- Run URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52909762497
- Head SHA: 6dac6ef5d85687ca6b9ed4a205c0c5de769abbeb
- Job: forge-build, job ID 163804112272
- Result: failure at step 10, TX224 Forge GameTests headless.
- 61 GameTests completed; one required test failed.
- Exact failure: defesasegurapartedofeixe failed; defender health was 20.0, expected 11.0.
- Client directory, disposable server, and Xvfb client steps were skipped because GameTests failed. Run #25 does not validate TX230/Xvfb runtime.
- Evidence artifact ID 18307686224; ZIP SHA-256 9483677284e8793c456c04eb5e6d4946859cc5f1514b310690ab3f35f3ba0c49.

## Reproduction path
- Source: mod/src/main/java/br/com/dbu/experimental/forge/gametest/DuoGameTests.java
- Test: defesaSeguraParteDoFeixe (batch duo3; source line approximately 154).
- Scenario: two online test players; Saiyajin starts Kamehameha, defender raises guard after 40 ticks, attacker releases after 52 ticks.
- Expected: guard partially passes four 25% pulses, breaks on the fifth, final defender health 11.
- Observed: defender health remains 20.0 after the beam.

## Code-level diagnosis
- Fighting.beamPulse() routes each beam pulse through hit(...).
- Fighting.hit() calculates a guard boolean from the defender session's combat.isGuarding() and frontal() check.
- It passes that boolean into TechniqueDefinition.damageAgainst(new TargetContext(...)).
- TechniqueDefinition.damageAgainst() returns 0 for weakness DEFESA_FRONTAL when guardingFront is true.
- Fighting.hit() exits early when damage <= 0.
- This bypasses CombatState.receive(), which owns guard fatigue, partial damage passage, and guard-break timing.
- Therefore the beam is fully cancelled while the defender guards; fatigue is never accumulated and guard never breaks. This matches the observed 20.0 HP and conflicts with the test's intended partial-block/break behavior.

## Ownership and next action
- PHOENIX: maintain a focused failing regression for beam-vs-guard and coordinate with the combat-module owner.
- CODEX / Fighting owner: define one authoritative server-side damage path. Avoid double-applying guard or granting client authority. Route technique impacts through the defense resolver so fatigue and guard-break semantics apply consistently while preserving technique-specific weaknesses.
- SENTINEL: prove the focused test fails before correction and passes after.
- OMEGA: rerun all GameTests, server startup/shutdown, and combat regressions after correction.
- ARGUS: independently inspect the diff and verify no save schema or network contract changed unintentionally.

## Acceptance criteria
1. defesaSeguraParteDoFeixe yields defender HP 11.0 under the existing scenario.
2. A separate frontal-guard test still proves expected reduction and guard-break behavior for ordinary strikes.
3. PvP-disabled test still causes no damage.
4. Existing Kamehameha damage, Ki cost, pulse count, wall collision, logout cancellation, and reconnection tests pass.
5. All GameTests complete without required failures.
6. Only after GameTests pass should CI proceed to client directory, disposable server, and Xvfb client smoke.

## Guardrails
No merge to main; no official integration; no real saves; no publication or monetization; no DMZ/DBC code copying; no texture edits. This is a reproduced regression and code-path diagnosis, not a gameplay fix. TX230 client runtime remains unvalidated.