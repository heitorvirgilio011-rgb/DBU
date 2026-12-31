# TX231 — Câmara de GameTest determinística e correção de alvos/PvP na rajada

**Data:** 30/12/2026 (noite, BRT)
**Setores:** CODEX / SENTINEL / FORGE
**Repositório:** https://github.com/heitorvirgilio011-rgb/DBU
**Branch:** `lab/tx231-gametest-chamber-blast-fix-20261230`
**Base:** `origin/lab/tx230-tecnicas-anime-20261230` (`72d2781`, inclui TX215 base unificada + TX230 técnicas)
**Escopo:** correções de bug verificadas localmente e em run do GitHub Actions; sem merge em `main`, sem release, sem tocar saves pessoais ou arte do fundador.

> Nota de numeração/realinhamento: esta rodada começou sobre `aee0e4e` (TX210) como "TX224". Durante o trabalho, o repositório recebeu as linhas TX212–TX225 e TX230 de outros agentes, e **TX224 já foi usado** por `lab/tx224-mavenizer-timeout-diagnostic-20261230`. O trabalho de CI (evidência e installertools) já foi tratado nas linhas TX212/TX225. Por isso o conteúdo de jogo foi renumerado para **TX231** e rebaseado no tip `tx230`; as mudanças de workflow ficaram apenas na branch descartável `lab/tx224-gametest-terrain-ci-evidence-20261230`, cuja run no GitHub fornece evidência (seção 5).

## 1. Defeito raiz: terreno natural dentro das câmaras do GameTest

O `GameTestServer` do Forge 1.20.1 (confirmado no bytecode de `net.minecraft.gametest.framework.GameTestServer`) cria um mundo **normal** com `WorldOptions(seed=0, ...)` e posiciona a grade de lotes em `new BlockPos(0, -60, 0)`. O template `data/dbuexperimental/structures/empty.nbt` (idêntico em TX210 e TX230: blob `24efae9c…`, `size=[9,6,9]`, palette apenas `minecraft:stone`, 81 blocos no y=0) **só tem o piso**; ele não limpa o volume. O terreno natural do seed 0 (pedra/cascalho) pode, portanto, ocupar o espaço dos entidades.

### Evidência no TX210 (60 testes, 2 falhas)

`runGameTestServer` em `aee0e4e`:

```
========= 60 GAME TESTS COMPLETE ======================
2 required tests failed :(
   - soconaoatravessaparede
   - defesasegurapartedofeixe
```

- `soconaoatravessaparede failed! sem parede o soco nao acertou`
- `defesasegurapartedofeixe failed! vida de quem defendeu: veio 10.0, esperado 11.0`

O `TestWatch` registrou 10 eventos `inWall` do Pig em `(1,-58,2)` e 10 de `duoB` em `(287,-58,5)`. Leitura dos MCAs do mundo salvo:

| Posição | Bloco |
|---|---|
| (1,-59,2), (287,-59,5) | `minecraft:stone` (piso) |
| (1,-58,2), (287,-58,5) | `minecraft:gravel` (terreno invadindo a câmara) |
| (300,-58,5) (lote que passou) | `minecraft:air` |

O dano de sufocamento explicava a vida 10 (esperado 11) no teste do feixe, e o cascalho à frente do Pig bloqueava a linha de visão do soco mesmo depois de removida a parede do teste.

### Situação no TX230 (76 testes, todos verdes, mas defeito latente)

No tip `tx230`, a suíte cresceu para 27 arquivos de GameTest (era 19) e o layout da grade mudou: baseline local com **76/76 passando** e 0 `inWall`. Os dois testes antigos passam por realocação de coordenadas, **não por correção do template**. Uma nova adição/remoção de testes ou mudança de seed pode trazer o flake de volta. Por isso a correção determinística do template e um canário continuam válidos.

## 2. Correções

### 2.1 `empty.nbt` com volume de ar explícito

Arquivo: `mod/src/main/resources/data/dbuexperimental/structures/empty.nbt`.

- Mesmo schema e `DataVersion=3465`; `size=[9,6,9]`; `entities=[]`.
- Palette `minecraft:air` (state 0) + `minecraft:stone` (state 1); 486 blocos: piso de pedra no y=0 e ar explícito em y=1..5.
- O ar do template sobrescreve o terreno no posicionamento do lote.
- O arquivo segue excluído do JAR de produção pela regra do `build.gradle`; é ativo só no runtime de teste.
- Backup do original (fora do repo): `%TEMP%\opencode\dbu\empty.nbt.orig`.

### 2.2 Canário `ChamberGameTests`

Novo: `mod/src/main/java/br/com/dbu/experimental/forge/gametest/ChamberGameTests.java`.

- `camaraDoTemplateFicaLivre`: piso de pedra no y=1 (coordenada relativa do helper) e ar em y=2..4 nos 9×9. Falha com mensagem direta se o template for regenerado só com piso.

### 2.3 `/dbu rajada`: alvos inválidos e cooldown antes do dano

Arquivo: `mod/src/main/java/br/com/dbu/experimental/forge/DbuExperimentalMod.java`, `blast`.

- A varredura própria de alvos não respeitava espectadores nem `Player.canHarmPlayer` (PvP desligado), ao contrário do caminho de combate em `Fighting.targets`.
- `BLAST_READY` era gravado antes de `target.hurt`; um dano recusado travava o jogador em recarga sem efeito.
- Correção: filtro com `!x.isSpectator()` e `!(x instanceof Player other && !p.canHarmPlayer(other))`; cooldown gravado só após `hurt` verdadeiro. A relê/gravação do perfil após o dano (morte pode concluir missão) foi preservada.
- Cobertura: `DbuGameTests.rajadaRespeitaParedeERecarga` (parede, Ki 100→80→60, recarga) passou na suíte.

## 3. Verificação local (TX231)

Ambiente: Temurin 17.0.21 (`C:\Users\T-GAMER\Downloads\DBU-dev\jdk17\...`), `GRADLE_USER_HOME=C:\Users\T-GAMER\Downloads\DBU-dev\gradle-home`, a partir de `mod/`.

| Verificação | Status | Evidência |
|---|---|---|
| Baseline `runGameTestServer` no tx230 (mundo limpo) | PASS (76/76), defeito latente | `%TEMP%\opencode\dbu\tx231-baseline-gametest.log` |
| `clean build` TX231 | **PASS** | BUILD SUCCESSFUL in 1m04s, 13 tasks; JARs gerados. Log `%TEMP%\opencode\dbu\tx231-build.log` |
| `runGameTestServer` TX231 (mundo limpo) | **PASS** | `77 GAME TESTS COMPLETE` / `All 77 required tests passed` (76 do TX230 + canário); 0 `inWall`. Log `%TEMP%\opencode\dbu\tx231-gametest.log` |

Suítes puras no código TX230/TX231 (o código evoluiu em TX215/TX230): Core **90**, Combate **250**, Customização **2092**, Formas **299**, Saga **17/0**, Progressão **318** — todas PASS. No baseline TX210/TX224 os valores eram 79, 219, 1871, 59, 17 e 287, também verdes.

## 4. CI do GitHub Actions (evidência da branch irmã TX224)

Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52865412222 (branch `lab/tx224-gametest-terrain-ci-evidence-20261230`, commit `2f889e3`), artefato `tx205-forge-build-evidence` (2,78 MB) baixado e inspecionado.

| Etapa | Conclusão |
|---|---|
| Build + suítes | **success** |
| GameTestServer (com o `empty.nbt` corrigido + canário) | **success** — `61 GAME TESTS COMPLETE` / `All 61 required tests passed` no Linux do GitHub |
| Isolamento de diretório TX218/TX219 | **success** |
| Smoke de servidor dedicado | **success** — `Done (5.556s)`, `Enabled Gametest Namespaces: [dbuexperimental]`, `Stopping server` |
| Smoke de cliente Xvfb/TX210 | **failure** — fronteira conhecida; o log chega ao GL 4.6 llvmpipe/Mesa e ao início do carregamento de mods/assets; o passo de 90s encerra antes de `Reloading ResourceManager`/`Sound engine started` |
| Coleta de evidência + upload | **success** — manifesto, todos os logs, JARs e `tx224-netdiag` anexados |

Diagnóstico do `installertools-1.4.5-fatjar.jar`: HTTP 200 em 0,58 s, 913.230 bytes, SHA-1 `e31ccb8926b0dfbe9e64e36c63e91dd6ec71eecb` **confere**. Os 404 em `maven.neoforged.net`/`libraries.minecraft.net` são procura normal entre repositórios; o artefato está no Forge Maven.

A branch TX224 também continha: passo de GameTest na CI, evidência tolerante a falhas (o bug do artefato de 174 bytes do TX223: `pipefail`/`errexit` abortava o hash antes dos `cp`), alias `tx206`→`tx210`, retry único de build para assinaturas de rede e diagnóstico de installertools. Como TX212/TX225 já tratam evidência/proveniência em outra linhagem, essas mudanças **não** foram reenviadas no TX231 para evitar conflito; ficam como referência validada para o responsável de CI.

## 5. Limitações

- GameTest é teste headless de servidor; não substitui gameplay, cliente gráfico ou multiplayer.
- Smoke de cliente Xvfb/OpenAL (TX210) continua sem evidência de sucesso; a hipótese `ALSOFT_DRIVERS=null` permanece não comprovada em CI.
- Smoke de servidor local no Windows não foi repetido (passo da CI usa `mkfifo`/bash); o smoke do GitHub passou.
- A auditoria ampla de rede/cliente iniciada no TX210 não foi concluída; este TX231 fecha apenas defeitos reproduzidos.
- Nenhum merge em `main`, release, alteração de save real ou arte do fundador.

## 6. Próximo passo

1. Revisar/mergear TX231 na linhagem de código corrente (hoje `tx230`/TX215) a critério do fundador.
2. O responsável de CI pode importar o passo `runGameTestServer` validado na run 52865412222 para a linhagem TX225.
3. Tratar o cliente Xvfb separadamente (tempo frio de download de assets vs timeout de 90s; possível cache de assets e timeout maior), sem declarar TX210 aprovado antes do marcador de áudio.
