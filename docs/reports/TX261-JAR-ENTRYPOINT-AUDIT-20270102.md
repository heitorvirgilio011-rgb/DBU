# TX261 — Auditoria do JAR e marcador de inicialização DBU

Data: 2027-01-02
Escopo: laboratório isolado, branch `lab/tx261-dbu-entrypoint-audit-20270102`. Nenhuma alteração em `main`.

## Evidência revisada

- Smoke test TX260: run [53254682240](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53254682240), job `dedicated-server-smoke`, conclusão `success`.
- TX260 usou o JAR TX255. Não confundir esse resultado com teste de servidor do novo JAR TX261.
- JAR TX255 baixado do artefato GitHub ID `18434773234` e inspecionado localmente, sem alterar o artefato.
- JAR interno TX255: `dragon-ball-ultimate-0.1.0-alpha.jar`, 1.548 bytes, SHA-256 `59f8edabff9a1c04e19c7ce4963c5458803497af301c9f9d56b1c0f62c50dce0`.
- Conteúdo observado: `META-INF/mods.toml`, `com/envisiongames/dbu/DragonBallUltimate.class`.
- `mods.toml` declara `modId="dbu"`, versão `0.1.0-alpha`.
- `javap -v` confirmou `@Mod("dbu")`; bytecode Java 17 (major 61).
- O bootstrap original já possuía `@Mod`; a ausência de log próprio não era prova de que o mod não foi descoberto.

## Alterações TX261

1. `src/main/java/com/envisiongames/dbu/DragonBallUltimate.java`: adiciona log explícito `DBU_BOOTSTRAP_LOADED modId={} version=0.1.0-alpha` no construtor.
2. `src/main/resources/pack.mcmeta`: metadata mínima de data pack para Minecraft 1.20.1 (`pack_format: 15`).
3. `.github/workflows/tx255-forge-build.yml`: habilita build na branch TX261 e nomeia o artefato `dbu-forge-1.20.1-tx261`.

Commits:
- Código: `958be23a1096e1fb1f07ae1a223bb3b9cef45625`
- Workflow: `37510a61a75f56a304c1b739b7805df0da39c2c7`
- Metadata: `81c416d72e381c8ab68ac162ae948fec1b42bc34`

## Resultado de build TX261 — verificado nesta rodada

- Run [53261273035](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53261273035), workflow `TX255 Forge 1.20.1 build preflight`, conclusão `success`; job `forge-build` e todas as etapas concluídas.
- Run [53261279451](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53261279451), disparado pelo commit de metadata, conclusão `success`; job `forge-build` e todas as etapas concluídas.
- Log do segundo build confirma Temurin `17.0.21.1`, Gradle `8.1.1`, `compileJava`, `processResources`, `jar`, `reobfJar` e `BUILD SUCCESSFUL`.
- Artefato final: [dbu-forge-1.20.1-tx261 — ID 18450956471](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53261279451/artifacts/18450956471), 1.428 bytes (ZIP do artefato), SHA-256 do ZIP `13d604ccd1675e2dc40507039a1a32f60cef55b8036963f778d152393e8d4bf3`, expira em 2027-01-09 06:40:37 UTC.
- O build executou `compileTestJava NO-SOURCE` e `test NO-SOURCE`: não existem testes automatizados Java neste escopo. Build verde não significa testes de gameplay.

## Estado dos testes

- PASS: inspeção do JAR TX255 e da anotação `@Mod("dbu")`.
- PASS: build TX261 em Java 17/Forge 47.4.32 (runs 53261273035 e 53261279451).
- PASS: artefato TX261 produzido e registrado (ID 18450956471).
- NOT YET VERIFIED: conteúdo interno do novo JAR TX261 ainda não foi inspecionado.
- NOT RUN: servidor descartável com o artefato TX261.
- NOT RUN: confirmação do marcador `DBU_BOOTSTRAP_LOADED` nos logs.
- NOT RUN: cliente gráfico e gameplay.

## Próxima ação e aceite

SENTINEL/DEVOPS devem executar smoke test do servidor descartável usando especificamente o artefato TX261 ID `18450956471`, não o antigo TX255. Aceite: log contendo `DBU_BOOTSTRAP_LOADED modId=dbu`, servidor READY e encerramento limpo. OMEGA repete o smoke test e ARGUS audita separadamente.

Nenhuma alteração em `main`, nenhum merge, publicação, monetização ou uso de saves reais. Nenhum código/asset DMZ ou DBC foi copiado.
