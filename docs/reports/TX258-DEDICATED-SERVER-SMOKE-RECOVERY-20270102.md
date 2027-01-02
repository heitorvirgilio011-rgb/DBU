# TX258 — Dedicated server smoke recovery (2027-01-02)

## Scope
Investigate the TX257 dedicated-server run, preserve its evidence, and correct the isolated smoke workflow. No official branch, production save, publication, or monetization was touched.

## Evidence reviewed
- Repository: `heitorvirgilio011-rgb/DBU`
- Previous run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53236698460
- Job: `164862257631`
- Branch: `lab/tx257-dedicated-server-smoke-20270101`
- Commit under test: `08cd337c7abd91ab92d514bdfb6dc0a05dbadd9d`
- Exact TX255 artifact was downloaded successfully and its GitHub artifact digest matched: `3995f9b404f8c2e8a2d4528839557a2d14f1ab2c8b1f564498b78c7a42f5c7bf`.
- Inner staged JAR SHA-256: `59f8edabff9a1c04e19c7ce4963c5458803497af301c9f9d56b1c0f62c50dce0`.
- Forge installer: 1.20.1-47.4.32; Java runtime: Temurin 17.0.21.1.
- Server log reached `Done (21.475s)!` at 2027-01-02 02:36:54Z.
- Forge logged `MinecraftForge v47.4.32 Initialized`.
- The run was ultimately cancelled at 02:56:09Z because the smoke step did not complete shutdown; no run artifact was retained.

## Findings
1. The disposable dedicated server did reach the normal ready marker. This is evidence of Forge server startup with the DBU JAR staged, but not proof that the DBU mod constructor ran: the bootstrap constructor is currently side-effect-free and emits no identifying log marker.
2. TX257 omitted `server.properties`, producing a `NoSuchFileException` diagnostic during initial property loading. The server recovered and continued to startup.
3. TX257 sent SIGINT to the background Java PID and waited indefinitely. The job was cancelled after 20 minutes.
4. Forge also logged `Missing data pack mod:dbu`. This is not, by itself, proof that the Forge mod was not discovered; the current bootstrap does not provide a data-pack implementation. Mod discovery needs an explicit constructor marker in a later compiled artifact.

## TX258 change
Updated the isolated workflow to:
- create an empty disposable `server.properties` before launch;
- attach a named FIFO to the server console and send the documented `stop` command;
- bound shutdown waiting and fail if graceful shutdown does not occur;
- preserve server logs as a seven-day Actions artifact even when a step fails;
- use Java setup action v5.

## Acceptance criteria
- CI reaches Forge startup and `Done (...)` on a clean disposable directory;
- no missing-properties error;
- console `stop` causes process exit without timeout;
- diagnostic artifact is uploaded;
- a subsequent build adds an explicit DBU constructor log marker before claiming mod-class initialization.

## Next owner / task
- FORGE + DEVOPS: inspect TX258 workflow run and logs.
- NEXUS + CODEX: add an explicit, harmless server-side bootstrap log marker to the experimental mod constructor and produce a new JAR.
- SENTINEL: verify mod marker and clean shutdown.
- OMEGA: repeat startup/shutdown independently.
- ARGUS: audit the artifact and log evidence separately.

## Status
TX257: server ready marker observed, job cancelled during shutdown; overall run is NOT PASS.
TX258: workflow fix committed. A follow-up commit corrected the branch filter so the push trigger matches this isolated branch. The connector did not return a workflow run for the fix commits at the time of this report; execution is therefore NOT VERIFIED.
