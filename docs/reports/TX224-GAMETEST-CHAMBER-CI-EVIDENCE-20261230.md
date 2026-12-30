# TX224 — Câmara de GameTest livre de terreno, correção de mira da rajada e evidência de CI

**Data:** 30/12/2026
**Setores:** Engenharia / Qualidade (SENTINEL/OMEGA) / DevOps (FORGE) / CODEX
**Repositório:** https://github.com/heitorvirgilio011-rgb/DBU
**Branch de trabalho:** `lab/tx224-gametest-terrain-ci-evidence-20261230`
**Base:** `origin/lab/tx210-headless-openal-null-20261230` (`aee0e4e`)
**Escopo:** correção de bugs reproduzidos localmente, sem merge em `main`, sem push/release, sem tocar em saves pessoais ou na arte do fundador.

## 1. Resumo executivo

- O build completo do mod (Forge 1.20.1, Java 17) foi reproduzido localmente: **BUILD SUCCESSFUL** em 14m26s no baseline `aee0e4e`, com as 6 suítes puras verdes.
- Ao executar o `runGameTestServer` (que a CI do TX205 **não** executa), o baseline revelou **2 GameTests obrigatórios falhando de forma determinística**:
  - `soconaoatravessaparede` — `sem parede o soco nao acertou`.
  - `defesasegurapartedofeixe` — `vida de quem defendeu: veio 10.0, esperado 11.0`.
- Causa raiz comum confirmada por inspeção do mundo de testes salvo: o `GameTestServer` do Forge roda um mundo **normal** (seed 0) com lotes na origem `(0,-60,0)`; o template `empty.nbt` continha apenas o piso de pedra (81 blocos em y=0) e **não limpava o volume**. Terreno natural (cascalho/pedra) invadia a câmara em alguns lotes, causando sufocamento (`inWall`, 10 eventos em cada lote falho) e bloqueando linha de visão.
- Correção do ativo de teste: `empty.nbt` regenerado no mesmo schema/DataVersion 3465, com piso de pedra e **ar explícito em todo o volume 9×5×9** acima do piso. Após a correção: **60/60 GameTests passando**; após adicionar teste de canário: **61/61**.
- Bug de servidor corrigido no comando `/dbu rajada`: a mira própria não respeitava espectadores nem `canHarmPlayer`/PvP (diferente do caminho de combate), e a recarga era gravada antes de o dano ser confirmado. Coberto pelo GameTest existente `rajadaRespeitaParedeERecarga`, que continuou verde.
- Workflow TX205 corrigido no ponto que produzia artefato de 174 bytes (TX223): o passo de evidência abortava no pipeline de hash quando `mod/build/libs` não existia (`bash -e -o pipefail`), antes dos `cp`. Agora ele é tolerante a falhas, registra manifesto com tamanhos, faz alias do log real do cliente (`tx210`) para o nome histórico `tx206`, e o upload inclui o diagnóstico de rede.
- A CI ganha: (a) etapa `runGameTestServer` com marcador de conclusão e falha explícita; (b) diagnóstico não bloqueante do `installertools-1.4.5-fatjar.jar` com SHA-1 esperado `e31ccb8926b0dfbe9e64e36c63e91dd6ec71eecb`; (c) uma única repetição do build apenas quando o log mostra assinatura de timeout/rede (TX211).

## 2. Evidência de baseline (antes da correção)

Ambiente local:

- JDK: `C:\Users\T-GAMER\Downloads\DBU-dev\jdk17\jdk-17.0.21.1+2` (Temurin 17.0.21).
- `GRADLE_USER_HOME=C:\Users\T-GAMER\Downloads\DBU-dev\gradle-home`.
- Comandos Gradle a partir de `mod/`.

### 2.1 Build e suítes puras — PASS

`gradlew --no-daemon clean build` em `aee0e4e`: **BUILD SUCCESSFUL in 14m 26s**.

- `CoreSelfTest`: 79 verificações PASS.
- `combat.CombatSelfTest`: 219/219 PASS.
- `custom.CustomizationSelfTest`: 1871 verificações, 0 falhas.
- `form.FormSelfTest`: 59/59 PASS.
- `story.StorySelfTest`: 17 PASS / 0 FAIL.
- `progression.ProgressionSelfTest`: 287/287 PASS.

Log: `%TEMP%\opencode\dbu\baseline-build2.log`.

### 2.2 GameTests — FAIL (2 de 60)

`gradlew --no-daemon runGameTestServer` em `aee0e4e`:

```
========= 60 GAME TESTS COMPLETE ======================
2 required tests failed :(
   - soconaoatravessaparede
   - defesasegurapartedofeixe
```

Mensagens do `LogTestReporter`:

- `soconaoatravessaparede failed! sem parede o soco nao acertou`
- `defesasegurapartedofeixe failed! vida de quem defendeu: veio 10.0, esperado 11.0`

O `TestWatch` registrou, nos lotes desses dois testes:

- 10× `DBU_FERIU Pig por inWall ... em BlockPos{x=1, y=-58, z=2}` (lote do `guarda1`).
- 10× `DBU_FERIU duoB por inWall ... em BlockPos{x=287, y=-58, z=5}` (lote do `duo3`).

Logs: `%TEMP%\opencode\dbu\baseline-gametest2.log`.

### 2.3 Causa raiz confirmada no mundo salvo

O `runGameTestServer` salvou `mod/run/world`. Leitura direta dos MCAs (script auxiliar em `%TEMP%\opencode\dbu\mca_blocks.py`):

| Posição | Bloco antes do TX224 |
|---|---|
| (1,-59,2) | `minecraft:stone` (piso do template) |
| (1,-58,2) | `minecraft:gravel` (terreno natural dentro da câmara) |
| (287,-59,5) | `minecraft:stone` |
| (287,-58,5) | `minecraft:gravel` |
| (300,-58,5) (lote que passou, `duo2`) | `minecraft:air` |

Ou seja: o mesmo template falhava ou passava conforme o terreno natural do seed 0 em cada lote — flake ambiental determinístico por coordenada.

Bytecode do `net.minecraft.gametest.framework.GameTestServer` (jar SRG 1.20.1):

- `WorldOptions(seed=0, generateStructures=false, ...)` no static initializer.
- Chamada de `GameTestRunner.runBatches(..., new BlockPos(0, -60, 0), Rotation.NONE, level, ticker, 8)`.
- `LevelSettings` com `GameType.CREATIVE`, dificuldade `NORMAL` e `GameRules` padrão do servidor de teste.

O `empty.nbt` original (332 bytes gzip; 3032 bytes decompactados) tem `size=[9,6,9]`, `palette=[minecraft:stone]`, 81 blocos todos em y=0 e `DataVersion=3465`. Não havia nenhum bloco de ar explícito para sobrescrever o terreno.

## 3. Correções aplicadas

### 3.1 `empty.nbt` regenerado (correção dos 2 GameTests)

Arquivo: `mod/src/main/resources/data/dbuexperimental/structures/empty.nbt`.

- Mesmo formato NBT e `DataVersion=3465`; `size=[9,6,9]`; `entities=[]`.
- Palette: `minecraft:air` (state 0) e `minecraft:stone` (state 1).
- 486 blocos: piso de pedra em y=0 (81) e ar explícito em y=1..5 (405).
- O ar do template é aplicado sobre o terreno no posicionamento do lote, limpando a câmara de forma determinística.
- Backup do original fora do repositório: `%TEMP%\opencode\dbu\empty.nbt.orig`.
- O arquivo continua excluído do JAR de produção pela regra existente no `build.gradle` (`exclude ... 'data/dbuexperimental/structures/empty.nbt'`); é ativo apenas no runtime de teste.

### 3.2 Canário de regressão

Novo: `mod/src/main/java/br/com/dbu/experimental/forge/gametest/ChamberGameTests.java`.

- `camaraDoTemplateFicaLivre`: afirma piso de pedra em y=1 (coordenada relativa do helper) e ar em y=2..4 para todo o footprint 9×9.
- Se alguém regenerar o template só com piso, o teste falha com mensagem direta.

### 3.3 Bug de mira/PvP na `/dbu rajada`

Arquivo: `mod/src/main/java/br/com/dbu/experimental/forge/DbuExperimentalMod.java`, método `blast`.

Antes:

- A varredura própria de alvos aceitava qualquer `LivingEntity` viva, não-invulnerável e visível, incluindo espectadores e jogadores protegidos por PvP.
- `BLAST_READY` era gravado antes de `target.hurt(...)`; um dano recusado ainda assim colocava o jogador em recarga.

Depois:

- Filtro alinhado ao de `Fighting.targets`: exclui espectadores e aplica `!(x instanceof Player other && !p.canHarmPlayer(other))`.
- Recarga só é gravada após `hurt` retornar verdadeiro.
- A ordem de leitura/escrita do perfil (relê após o dano porque a morte pode concluir a missão e gravar o perfil) foi preservada.

Cobertura: `DbuGameTests.rajadaRespeitaParedeERecarga` (parede bloqueia sem gastar Ki; sem parede gasta 20 Ki e causa dano; recarga imediata bloqueia; após 30 ticks libera de novo) — passou na execução de 61 testes.

### 3.4 Workflow TX205 (CI)

Arquivo: `.github/workflows/tx205-forge-build.yml`.

1. **Evidência (causa do artefato de 174 bytes, TX223):**
   - O passo usava o shell padrão do Actions (`bash --noprofile --norc -eo pipefail`). O pipeline `find mod/build/libs ... | xargs ... | tee` retornava código diferente de zero quando o diretório/JAR não existia (build falhava antes do `jar`); o `pipefail` + `errexit` abortava o passo antes dos `cp`.
   - Novo passo com `set +e`, manifesto (`MANIFEST.txt`) com data, job/run/attempt e tamanho de cada log, hash dos JARs tolerante à ausência, e cópia explícita dos logs conhecidos (`tx205-build`, `tx224-gametest`, `tx205-server-smoke`, `tx219-*`, `tx210-client-smoke`, `tx221-*`), registrando `MISSING` sem falhar.
   - `tx210-client-smoke.log` é copiado também como `tx206-client-smoke.log` (alias histórico), eliminando o arquivo `tx206` vazio criado com `: >` e nunca escrito.
2. **GameTest na CI:** nova etapa `TX224 run all Forge GameTests headless`, com `eula=true`, `runGameTestServer`, marcador `N GAME TESTS COMPLETE` e falha se `required tests failed` aparecer.
3. **Diagnóstico de dependência (TX211):** etapa não bloqueante baixa `installertools-1.4.5-fatjar.jar` do `https://maven.minecraftforge.net/...`, registra HTTP/tempo e SHA-1; valor esperado confirmado no cache local: `e31ccb8926b0dfbe9e64e36c63e91dd6ec71eecb` (913.230 bytes; `.sha1` confere). Os 404 em `maven.neoforged.net`/`libraries.minecraft.net` são procura normal entre repositórios; o artefato existe no Forge Maven.
4. **Retry de rede:** o build agora tem uma única repetição (sem `clean`) apenas se o log contiver assinaturas como `HttpTimeoutException`, `request timed out`, `Connection reset/timed out`, `502/503/504`, `Could not (GET|download|resolve)`. Falha de compilação ou teste não é repetida.
5. **Trigger:** inclui a branch `lab/tx224-gametest-terrain-ci-evidence-20261230`.
6. Upload do artefato passa a incluir `tx224-netdiag/`.

Validação estática do workflow: YAML carregado com PyYAML (14 passos no job `forge-build`) e todos os 10 blocos `run` extraídos e aprovados em `bash -n` (Git Bash).

## 4. Verificação após as correções

| Verificação | Status | Evidência |
|---|---|---|
| `runGameTestServer` após `empty.nbt` (mundo limpo) | **PASS** | `60 GAME TESTS COMPLETE` / `All 60 required tests passed`; 0 `inWall`; 0 falhas. Log `%TEMP%\opencode\dbu\tx224-gametest-run1.log` |
| `runGameTestServer` após canário | **PASS** | `61 GAME TESTS COMPLETE` / `All 61 required tests passed`. Log `tx224-gametest-run2.log` |
| `gradlew build` incremental com código TX224 | **PASS** | BUILD SUCCESSFUL in 34s; 6 suítes verdes; `compileJava`/`jar`/`check` executados. Log `tx224-build.log` |
| `gradlew clean build` final TX224 | **PASS** | BUILD SUCCESSFUL in 35s (13 tasks); 6 suítes verdes (79, 219, 1871, 59, 17, 287); JARs `dbuexperimental-0.0.28-tx153-bootstrap.jar` (599.383 bytes) e `-unobfuscated.jar` (598.541) gerados. Log `tx224-clean-build.log` |
| YAML do workflow + `bash -n` | **PASS (estático)** | PyYAML OK; 10/10 scripts sem erro de sintaxe |
| CI do GitHub Actions (run real) | **BLOCKED/NOT RUN** | sem push ainda; `gh` não autenticado e sem `GH_TOKEN`/`GITHUB_TOKEN` |
| Smoke de servidor dedicado local | **NOT RUN** | passo da CI usa `mkfifo`/bash no Linux; startup do servidor não foi alterado |
| Smoke de cliente Xvfb/OpenAL (TX210) | **NOT RUN** | ambiente Windows sem Xvfb; hipótese do backend OpenAL nulo permanece não comprovada |
| Teste em Minecraft real / multiplayer | **NOT RUN** | GameTest é teste headless do servidor; não substitui gameplay |

## 5. Arquivos alterados

```
M  .github/workflows/tx205-forge-build.yml
M  mod/src/main/java/br/com/dbu/experimental/forge/DbuExperimentalMod.java
M  mod/src/main/resources/data/dbuexperimental/structures/empty.nbt
A  mod/src/main/java/br/com/dbu/experimental/forge/gametest/ChamberGameTests.java
A  docs/reports/TX224-GAMETEST-CHAMBER-CI-EVIDENCE-20261230.md
```

Artefatos locais ignorados pelo Git: `mod/build/`, `mod/run/` (mundo de GameTest descartável; o mundo pré-TX224 foi movido para `%TEMP%\opencode\dbu\world-pre-tx224`).

## 6. Risco, rollback e segurança

- **Risco do `empty.nbt`:** afeta apenas o runtime de GameTest (excluído do JAR). Se algum teste dependesse de terreno natural dentro da câmara, ele falharia de forma explícita; os 61 testes passaram. Rollback: restaurar o backup `empty.nbt.orig` ou `git checkout -- <arquivo>`.
- **Risco da rajada:** mudança só no filtro de alvos e no instante da coleta de cooldown; nenhum dado de save, protocolo ou NBT alterado. Rollback por revert do commit.
- **Risco da CI:** retry limitado a 1 tentativa e a falhas de rede; evidência nunca mascara o status dos passos (o upload é `if: always()` e o passo de build continua retornando o código correto).
- Nenhum save pessoal, mundo real, textura/modelo do fundador ou dependência externa paga foi usado.

## 7. Próximo passo

1. Publicar a branch e abrir PR (ou comentar na issue #30) assim que houver credencial GitHub (`gh auth login` ou token com `repo`/`workflow`).
2. Observar a primeira run do TX205 com a etapa de GameTest e o novo passo de evidência; se o timeout do Mavenizer repetir, o retry TX224 deve contornar a falha transitória e o `tx224-netdiag` anexa o diagnóstico.
3. Só depois de build + 61 GameTests + smoke de servidor verdes na CI, retomar o smoke de cliente Xvfb/TX210.
4. Outros candidatos a bug (revisão estática de rede/persistência e client) ficam para a próxima rodada, sem integrar nada sem aprovação do fundador.
