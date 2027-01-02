# TX272 — Artifact inspection and duplicate Forge entrypoint correction
Date: 2027-01-02
Branch: lab/tx272-single-forge-entrypoint-20270102
Scope: inspect the exact TX270 Actions artifact, correct duplicate @Mod registration, and enforce the invariant in CI.

## Artifact provenance and inspection
- Source workflow run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53325721889
- Artifact ID: 18476363724
- Artifact name: dbu-forge-1.20.1-tx270
- Artifact ZIP SHA-256: 1d9e92a727bf6665a59e47e04166ffea621651b56200854a92434bcda31ec2a9
- ZIP contains exactly one JAR: dragon-ball-ultimate-0.1.0-alpha.jar (3,011 bytes).
- JAR SHA-256: 825fe5172a1bf355473eb338c6d1063f902142f76708d33ace680e5a95dfe945
- JAR contains META-INF/mods.toml, br/com/envisiongames/dbu/DBU.class, and com/envisiongames/dbu/DragonBallUltimate.class.
- mods.toml declares modId="dbu", version="0.1.0-alpha", loaderVersion="[47,)".
- Both classes had runtime-visible @Mod("dbu") annotations. This is a duplicate Forge mod entrypoint defect and may prevent discovery/instantiation correctly; a successful compile did not prove runtime validity.
- Both class files have class-file major version 61 (Java 17).
- Inspection runtime available in this audit container was OpenJDK 21.0.12.1, not Java 17; this run did not launch a Minecraft server.

## Correction applied
- Created isolated branch from lab/tx270-forge-minimal-project-20270102.
- Deleted src/main/java/br/com/envisiongames/dbu/DBU.java (duplicate @Mod entrypoint).
- Kept com.envisiongames.dbu.DragonBallUltimate as the sole entrypoint; it logs DBU_BOOTSTRAP_LOADED.
- Updated .github/workflows/tx270-forge-build.yml to enforce exactly one @Mod( annotation, build with Temurin 17, verify META-INF/mods.toml and modId=dbu, calculate JAR SHA-256, and upload a TX272 artifact.
- CI correction is intentionally scoped to the isolated branch.

## Acceptance status
- Artifact downloaded and ZIP hash verified: PASS.
- Exactly one JAR in artifact ZIP: PASS.
- mods.toml and modId inspection: PASS.
- Duplicate @Mod defect identified: PASS.
- Duplicate source deleted in TX272 branch: PASS (commit 90e8e4f4506eaaf6f38963dace5f36a22d834c28).
- CI invariant added: PASS (workflow commit 71c5a31af118b8a3a94b8bcfd7b5ae18c97f818e).
- Corrected Forge build: WAITING FOR CI.
- Dedicated server startup: NOT RUN.
- In-game mod discovery, player join, character persistence, reconnect: NOT RUN.
- OMEGA regression and ARGUS independent audit: PENDING.

## Next bounded task — TX273
After TX272 CI is green, download and inspect the corrected artifact, then add a disposable dedicated-server startup check under Temurin 17. Use only a newly created empty world. Capture startup log and verify Forge reports modId dbu loaded and server reaches ready state. No real saves, no merge to main, no publication, no monetization.

## Functional ownership
- JARVIS: round integration.
- CODEX: single entrypoint contract.
- FORGE/DEVOPS: build and CI invariant.
- SANDBOX: disposable server runtime.
- SENTINEL: startup acceptance.
- PHOENIX: reproduce/correct startup failures.
- OMEGA: independent regression.
- ARGUS: independent evidence audit.
- ATHENA: reconcile sector inventory.

## Governance
No change to main. No real saves accessed or modified. No official integration approved.
