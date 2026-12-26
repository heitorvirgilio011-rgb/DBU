# DBU TX139 — Forge 1.20.1 MDK artifact lock

Data: 2026-12-26
Workstream: B — isolated Forge bootstrap
Base: lab/tx138-adoptium-metadata-risk-update-20261226

## Scope
Pin the exact Forge MDK artifact from the official Forge version index before any acquisition. This is source verification and repository documentation only; it is not a download, build, game launch, or server test.

## Official source verification
- Official version index: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Minecraft: 1.20.1
- Forge: 47.4.32 (listed as both Latest and Recommended; dated 2026-12-18)
- MDK direct artifact URL: https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.32/forge-1.20.1-47.4.32-mdk.zip
- Published MD5: e2374a80e9ecc5c964083f7eddb183f6
- Published SHA-1: bddc4cafd9e0d28d504e59a77e2eb092d7516502
- Forge Gradle coordinate: 1.20.1-47.4.32

The official index shows 47.4.32 at the top as Latest and Recommended and gives the above MDK hashes and Gradle coordinate. The MDK direct-download destination is hosted on maven.minecraftforge.net.

## Acquisition and acceptance procedure
1. Download only the exact MDK URL above into a new disposable workspace.
2. Record final URL after redirects, UTC timestamp, byte size, and tool exit code.
3. Calculate local MD5 and SHA-1; compare with the official index values above. Do not use a checksum copied from an unrelated mirror.
4. If either digest differs, quarantine the archive and stop.
5. Extract into an empty isolated directory; preserve the original archive and its digests.
6. Verify the included Gradle Wrapper files and inspect build.gradle before executing anything.
7. Use a separately authenticated 64-bit JDK 17. The Adoptium marketplace metadata incident described in TX138 means marketplace listing signatures alone are not an acceptable trust root for the JDK binary.
8. Run the Wrapper build only after JDK and MDK integrity checks pass. Capture complete logs and the resulting JAR SHA-256.
9. Test client and dedicated server separately in disposable instances. These are distinct evidence categories.

## Current evidence state
- Official Forge index opened and inspected on 2026-12-26.
- Exact version, MDK URL, published MD5, published SHA-1, and Gradle coordinate read from the official index.
- No MDK download performed in this round.
- No local digest calculation performed.
- No JDK download, installation, or authentication performed.
- No Gradle task, compilation, JAR creation, client launch, or dedicated-server launch performed.
- No production installation, legacy DBU files, or real saves accessed.

## Next owners and acceptance
- TOOLSMITH + JUSTICE: identify the actual executor OS/architecture and authenticate a JDK 17 binary via an independent release-signature trust path.
- FORGE: acquire the exact MDK URL above.
- SANDBOX: create an empty disposable workspace.
- DEVOPS: run the included Wrapper after integrity checks.
- SENTINEL: verify build, client, and dedicated server independently.
- OMEGA: repeat the regression sequence.
- ARGUS: audit source URLs, hashes, logs, and artifact identity independently.

Acceptance: locally verified MDK hashes; authenticated JDK 17; successful Wrapper build; JAR SHA-256; separate client and dedicated-server startup logs.

## Guardrails
No merge to main, no release/publication/monetization, no DMZ/DBC code copying, no legacy DBU modification, no real-save access, and no texture creation or modification. Gate 2 remains open.
