# TX206 — bounded graphical Forge client smoke test

Date: 2026-12-30
Branch: `lab/tx206-client-graphical-smoke-20261230`
Base: `0531d7c01e951afec6786d7e7b0b9c96992ed534`
Workflow change: `10e98aa8eddca53be111b8b85c44bc685d1d9bdc`

## Scope
Add a bounded, disposable graphical-client startup probe to the existing Java 17 / Forge 1.20.1 laboratory workflow. This is not an official integration and does not touch real user saves or the main branch.

## Verified baseline
The preceding workflow run `52721646892` completed successfully. Its job `forge-build` passed compilation, configured verification suites, two distinct client-directory dry-run checks, the negative overlap guard, and a disposable dedicated Forge server startup/shutdown. Its artifact `18228469685` is retained until 2027-01-06 and includes the experimental JARs and logs. None of those checks launched the graphical Minecraft client.

## Change
The workflow now:
- includes this isolated branch in the push trigger;
- launches `runClient` under Xvfb with software OpenGL and a 150-second bounded observation window;
- uses the TX218 isolated client run directory;
- requires Minecraft session initialization and sound-engine startup markers;
- fails on early exit or crash signatures;
- captures the client log in the existing evidence artifact.

The timeout is intentional: a healthy interactive client is expected to remain open, so the workflow terminates it after the observation window. A timeout alone is not success; required initialization markers must also be present.

## Evidence status
Implementation is committed. The workflow result is pending. No claim is made yet that the graphical client launched successfully, reached the title screen, or rendered correctly. Xvfb is a headless CI display and is not a substitute for a founder-side visual inspection.

## Acceptance
1. Workflow runs on this branch.
2. Gradle launches Forge `runClient` without dry-run.
3. Session initialization and sound-engine markers appear.
4. No early process exit or crash signature.
5. Client log is uploaded as an artifact.
6. Existing build, isolation and server checks remain green.

## Ownership by function
- DEVOPS / SANDBOX: isolated Xvfb execution and evidence capture.
- FORGE: client launch.
- SENTINEL: startup markers and crash detection.
- PHOENIX: only correct reproducible failures.
- OMEGA: repeat regression after any fix.
- ARGUS: independent evidence review.
- CODEX: architecture review; founder approval remains required for strategic integration.

## Guardrails
No merge to `main`, no publishing, no monetization, no real saves, no third-party DBZ/DBC/DMZ code, and no founder-owned texture changes.
