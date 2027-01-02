# TX262 — Smoke test do artefato TX261 no servidor dedicado

Data: 2027-01-02
Escopo: laboratório isolado, branch `lab/tx262-tx261-server-smoke-20270102`. Nenhuma alteração em `main`.

## Ponto de partida auditado

- Branch TX261 e relatório TX261 recuperados pelo GitHub.
- Build TX261: run [53261279451](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53261279451), conclusão `success`.
- Job `forge-build`: checkout, Java 17, Gradle 8.1.1, build, upload concluídos.
- Artefato exato: `dbu-forge-1.20.1-tx261`, ID `18450956471`, ZIP SHA-256 `13d604ccd1675e2dc40507039a1a32f60cef55b8036963f778d152393e8d4bf3`.
- O TX260 validou servidor com JAR TX255, não com TX261. Não reutilizar essa evidência como validação de TX261.

## Entrega TX262

Criado workflow isolado:

`.github/workflows/tx262-tx261-server-smoke.yml`

Commit: `c9c1da18808df0a8c16ccd97c6e71b2fac22f5c1`

O workflow:
1. Baixa o artefato TX261 usando o run ID `53261279451`.
2. Exige exatamente um JAR e inspeciona `META-INF/mods.toml`, a classe principal e `pack.mcmeta`.
3. Instala Forge 1.20.1-47.4.32 em diretório descartável.
4. Inicializa servidor dedicado Java 17.
5. Exige os marcadores `MinecraftForge v47.4.32 Initialized`, `DBU_BOOTSTRAP_LOADED modId=dbu` e `Done (`.
6. Envia `stop`, espera encerramento e verifica exit code.
7. Preserva logs e hash como artefato por sete dias.

## Estado de execução — sem inferência

Após o commit, a consulta ao endpoint de Actions filtrada pela branch retornou `total_count: 0`; a consulta de runs associada ao commit também retornou lista vazia.

Portanto:
- PASS: workflow TX262 criado e commitado.
- PASS: artefato TX261 e run de build identificados.
- NOT RUN: servidor com TX261.
- NOT VERIFIED: marcador `DBU_BOOTSTRAP_LOADED` em runtime.
- BLOQUEIO: falta disparar/observar a execução do workflow no GitHub Actions. O conector GitHub disponível nesta rodada não expõe ação de dispatch; não afirmar que o workflow rodou.

## Responsabilidade e aceite

- DEVOPS/FORGE: disparar e acompanhar o workflow TX262.
- SENTINEL: verificar READY, marcador DBU e encerramento.
- OMEGA: repetir regressão após primeiro PASS.
- ARGUS: auditar separadamente logs e hash.

Aceite: execução Actions verde, hash do JAR identificado, log com `DBU_BOOTSTRAP_LOADED modId=dbu`, servidor READY e encerramento limpo.

Nenhuma alteração em `main`, merge, publicação, monetização, save real ou asset/textura. Nenhum código DMZ/DBC copiado.
