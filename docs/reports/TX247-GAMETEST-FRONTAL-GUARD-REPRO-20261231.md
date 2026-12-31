# TX247 — Reprovação documental do Gate 2: proveniência da guarda frontal
Data: 2026-12-31
Branch: `lab/tx237-frontal-guard-event-routing-20261231`
SHA testado: `191aad38c5bf5d5abc1c698e0ce474d45c5ae335`
Run: [TX205 #31](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53042410994)
Job: [forge-build 164244784509](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53042410994/job/164244784509)

## Escopo desta rodada
Auditar diretamente o resultado TX246 e a execução de CI, confirmar se o GameTest focal de defesa frontal está incluído no SHA executado e identificar o limite de cobertura para NPCs. Nenhuma alteração de gameplay nesta rodada.

## Evidência verificável
- O workflow run 53042410994 terminou `completed/success`, no SHA acima e na branch de laboratório acima.
- Job único `forge-build` terminou `success`; JDK Temurin 17.0.21 e Gradle Wrapper validados.
- Passo 9, “Compile and run all configured verification suites”, terminou `success`.
- Passo 10, rotulado “TX224 run all Forge GameTests headless (60 tests)”, terminou `success`. O log anexado contém literalmente “61 GAME TESTS COMPLETE” e “All 61 required tests passed”. Portanto, a evidência correta é **61 GameTests obrigatórios aprovados**, não 60 nem 219 testes unitários (o número 219 não foi comprovado pelos metadados/logs consultados).
- Passos de servidor dedicado descartável e cliente Xvfb terminaram `success`. O log do servidor registra carregamento do namespace do mod, parada via console e encerramento gracioso. O smoke do cliente é uma observação limitada que exige inicialização do gerenciador de recursos e do áudio; não é teste manual de gameplay.
- O artefato `tx205-forge-build-evidence` (ID 18362547045) existe, não expirado na consulta, com digest ZIP SHA-256 `13848fd134b0bbc903e4443a693e67fb5029560d676d4e8dc51bf04bc7753656`. Expiração indicada: 2027-01-07T21:51:04Z.
- Os JARs no manifesto do job:
  - `dbuexperimental-0.0.28-tx153-bootstrap.jar`: `be178591769ba16fedc2123c63019b15125dae04b412a76340d95415185bbfa3`
  - `dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar`: `d376481e19cd01724c8e71295b68143686bdf708f787fcd4e20febbbd5f7bfe0`

## Teste focal
No mesmo ref/SHA, `mod/src/main/java/br/com/dbu/experimental/forge/gametest/DuoGameTests.java` contém `defesaSeguraParteDoFeixe` no batch `duo3`. O cenário levanta a guarda aos 40 ticks, termina o feixe aos 52 e verifica a vida final do defensor como 11 HP aos 90 ticks. O código comenta a expectativa: quatro pulsos mitigados a 25% e dois pulsos de 3 após quebra da guarda.

O log GameTest completo reporta 61/61 testes obrigatórios aprovados. A execução não imprime o nome individual do método no resumo; a prova da inclusão combina a fonte do mesmo SHA, compilação/teste integral com 61 obrigatórios aprovados e ausência de falha no batch. Não há, no log agregado, uma linha nominal “defesaSeguraParteDoFeixe PASS”. Para uma trilha nominal mais forte, deve-se executar isoladamente o teste/batch `duo3` e arquivar a saída dedicada.

## Auditoria do contrato de dano
- `TechniqueDefinition.damageAgainst()` mantém o dano-base para `DEFESA_FRONTAL`; comentário atribui mitigação exclusivamente a `CombatState` via `LivingHurtEvent`.
- `Fighting.onHurt(LivingHurtEvent)` calcula o dano e chama `CombatState.receive(..., frontal(...))`, cancelando dano zero ou substituindo o valor pelo dano mitigado.
- `CombatState.receive()` implementa defesa perfeita, fadiga, dano parcial e quebra da guarda.

## Bloqueio novo identificado: NPCs
O handler `Fighting.onHurt` retorna imediatamente quando a entidade atingida não é `ServerPlayer`. Assim, esta rota de mitigação validada cobre jogadores, mas **não comprova defesa de NPC/mob**. Não se deve declarar cobertura NPC até existir contrato/estado de guarda apropriado para entidades não jogadoras e GameTest específico com um mob defendendo-se do feixe. Não expandir o handler improvisadamente: primeiro CODEX define autoridade, ciclo de vida e persistência do estado de combate de NPC.

## Resultado da rodada
- **CI/build/GameTests/servidor/cliente smoke:** aprovados no escopo descrito acima.
- **Teste focal nominal isolado:** aguardando validação dedicada.
- **Defesa frontal de NPC:** não implementada/comprovada nesta rota; bloqueio de arquitetura.
- **OMEGA (regressão independente) e ARGUS (auditoria independente):** aguardando; esta inspeção documental não substitui esses pareceres.
- **Gate 2:** permanece ABERTO.
- Nenhum merge em `main`, nenhum save real, nenhuma publicação/monetização.

## Próximo responsável e aceite
1. CODEX: definir contrato autoral de guarda para NPC (estado, direção, fadiga, quebra, autoridade server-side, reset/despawn e persistência se aplicável).
2. NEXUS/SYNAPSE: mapear integração sem afetar jogadores e sem duplicar mitigação.
3. SENTINEL/PHOENIX: criar GameTest focal para mob e executar isoladamente `duo3` mais regressões.
4. OMEGA: repetir regressão em execução separada.
5. ARGUS: auditar SHA, logs, artefato e resultados.

Aceite: teste nominal dedicado aprovado; GameTest de NPC aprovado com HP antes/depois calculado a partir do cenário; regressões aprovadas; pareceres independentes anexados. Somente depois submeter parecer estratégico ao fundador.