# TX261 — Auditoria do JAR e marcador de inicialização DBU

Data: 2027-01-02
Escopo: laboratório isolado, branch `lab/tx261-dbu-entrypoint-audit-20270102`. Nenhuma alteração em `main`.

## Evidência revisada

- Smoke test TX260: run [53254682240](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53254682240), job `dedicated-server-smoke`, conclusão `success`.
- Job steps: checkout, Java 17, recuperação do JAR TX255, staging, instalação Forge, start/inspect/stop e preservação de diagnósticos — todos `success`.
- Artefato de logs: `tx258-server-smoke-logs`, ID `18448795163`, SHA-256 `506ddcc2435da3607f8909d3ea79c18a85af27ee1ad5f733e1ea4485c1eb7b7c`.
- JAR TX255 baixado do artefato GitHub ID `18434773234` e inspecionado localmente, sem alterar o artefato.
- JAR interno: `dragon-ball-ultimate-0.1.0-alpha.jar`, 1.548 bytes, SHA-256 `59f8edabff9a1c04e19c7ce4963c5458803497af301c9f9d56b1c0f62c50dce0`.
- Conteúdo observado: `META-INF/mods.toml`, `com/envisiongames/dbu/DragonBallUltimate.class` e demais diretórios mínimos.
- `mods.toml` declara `modId="dbu"`, versão `0.1.0-alpha`.
- `javap -v` confirmou `RuntimeVisibleAnnotations` com `net.minecraftforge.fml.common.Mod(value="dbu")`; classe compilada em bytecode Java 17 (major 61).
- Código-fonte atual já tinha `@Mod("dbu")`, mas o construtor não emitia marcador próprio. Logo, ausência de mensagem explícita não era prova de que a classe principal não foi descoberta.
- Logs do servidor mostram Forge inicializado e mundo pronto. Os avisos `Missing metadata in pack mod:dbu` e `Missing data pack mod:dbu` são referentes à metadata do pack, não evidência suficiente de falha na anotação `@Mod`.

## Alterações TX261

1. `src/main/java/com/envisiongames/dbu/DragonBallUltimate.java`: adiciona log explícito `DBU_BOOTSTRAP_LOADED modId=dbu version=0.1.0-alpha` no construtor.
2. `src/main/resources/pack.mcmeta`: adiciona metadata mínima de data pack para Minecraft 1.20.1 (`pack_format: 15`).
3. `.github/workflows/tx255-forge-build.yml`: habilita build isolado na branch TX261 e nomeia o artefato `dbu-forge-1.20.1-tx261`.

Commits:
- Código: `958be23a1096e1fb1f07ae1a223bb3b9cef45625`
- Workflow: `37510a61a75f56a304c1b739b7805df0da39c2c7`
- Metadata: `81c416d72e381c8ab68ac162ae948fec1b42bc34`

## Estado dos testes

- PASS: download e inspeção ZIP/JAR.
- PASS: presença de `mods.toml` e classe principal.
- PASS: anotação Forge `@Mod("dbu")` presente no bytecode.
- PASS: compatibilidade de bytecode Java 17.
- PASS: TX260 smoke test de servidor, mundo e encerramento limpo.
- NOT YET VERIFIED: novo build TX261 e novo JAR com marcador/pack metadata; consulta inicial de workflow runs ainda não retornou execução associada aos commits TX261.
- NOT RUN: smoke test do servidor usando o novo artefato TX261.
- NOT RUN: cliente gráfico e gameplay.

## Próxima ação e aceite

FORGE/DEVOPS devem confirmar a execução do build TX261. SENTINEL deve então rodar o servidor descartável com o novo artefato, confirmando o marcador `DBU_BOOTSTRAP_LOADED` e ausência dos avisos de metadata do pack. OMEGA repete o smoke test e ARGUS audita separadamente.

Critério de aceite: build TX261 verde; log contendo `DBU_BOOTSTRAP_LOADED modId=dbu`; servidor READY e encerramento limpo; artefato e hash registrados. Não declarar gameplay ou cliente validado.

Nenhuma alteração em `main`, nenhum merge, publicação, monetização ou uso de saves reais. Nenhum código/asset DMZ ou DBC foi copiado.
