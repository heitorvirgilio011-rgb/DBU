# DBU 2.0 — Estado sincronizado

**Data da leitura:** 25/12/2026 (BRT)  
**Repositório:** https://github.com/heitorvirgilio011-rgb/DBU  
**Fonte oficial de planejamento:** issue #30 — https://github.com/heitorvirgilio011-rgb/DBU/issues/30

## Resumo executivo
- DBU 2.0 é um projeto autoral novo para Minecraft Java 1.20.1 / Forge / Java 17.
- O repositório DBU é atualmente um espaço de coordenação e documentação. A branch `main` não contém uma implementação completa do mod nem JAR 2.0 verificado.
- Gate 2 não deve ser declarado PASS sem evidências técnicas reproduzíveis e aprovação do fundador. A tarefa atual deve ser validar requisitos, arquitetura, contratos e backend em laboratório isolado.
- O repositório privado `DBUltimate` é legado 1.5.x; não é o destino do DBU 2.0.

## Branches encontradas em DBU
`main`, `agents/atlas/guard-impact-budget-20261121`, `agents/echo/hair-race-model-drafts-20261121`, `agents/forge/build-preflight-20261121`, `agents/friday/hud-ki-labels-20261121`, `agents/oracle/transformation-rules-20261121`, `agents/saga/echo-circuit-20261121`, `agents/sentinel/qa-pack-gate-20261121`, `codex/r4-hud-menus-visuais`, `docs/refbank-dbu2-20261124`, `nova/hd-skins-uv-preview-20261121`.

As branches acima são históricas/isoladas; presença não significa aprovação, merge ou compatibilidade com o novo projeto.

## Atualizações recentes registradas na issue #30

### 30/12/2026 — TX224: GameTests verdes, correção de mira e evidência de CI (branch lab/tx224)
- Trabalho local isolado na branch `lab/tx224-gametest-terrain-ci-evidence-20261230` (base `aee0e4e`), sem push/merge em `main`.
- `clean build` Forge 1.20.1/Java 17: PASS; 6 suítes puras (79, 219, 1871, 59, 17, 287 verificações) PASS.
- `runGameTestServer`: baseline com 2 falhas (`soconaoatravessaparede`, `defesasegurapartedofeixe`) por terreno natural invadindo a câmara do template `empty`; template regenerado com ar explícito no volume e canário `ChamberGameTests`; resultado final **61/61 GameTests PASS**.
- Corrigido filtro de alvos/PvP e cooldown da `/dbu rajada`; workflow TX205 com evidência tolerante a falhas, etapa de GameTest, diagnóstico de `installertools` e retry de rede.
- CI GitHub, smoke de servidor, cliente Xvfb/OpenAL e multiplayer: NOT RUN/BLOCKED (sem credencial GitHub neste ambiente). Detalhes em `docs/reports/TX224-GAMETEST-CHAMBER-CI-EVIDENCE-20261230.md`.

### 25/12/2026 — DMZ-LAB: combate corpo a corpo
- Inspeção estática de código no commit DMZ fixado `a49f3856a7b2541e939ac814f1fae9267b95f298`.
- Estudados agendamento de windup, validação de hitbox/linha de visão, validação server-side de alvo e fluxo de solicitação de ataque.
- Foram levantadas hipóteses para testes determinísticos (antecipação de impacto por flush de ação pendente e fallback para hitbox ausente). Não são bugs confirmados.
- Resultado: PASS apenas para a inspeção estática. Teste unitário, build Forge, cliente/servidor e multiplayer: NOT RUN.
- Nenhum código do DMZ ou DBU foi alterado; nenhum código foi copiado ou integrado.

### 25/12/2026 — DMZ-LAB: rede e protocolo
- Inspeção estática de fingerprint de protocolo, negociação Forge e rate limit por jogador.
- Recomendações para o DBU autoral: contrato de protocolo versionado, política explícita para falha de fingerprint, rate limits por jogador/ação e limpeza de estado no logout.
- Teste executável, build e multiplayer: NOT RUN. Nenhum código foi alterado.

### 24/12/2026 — ARQUITETUS R053
- Modelo Arcosiano experimental, 24 cubos, sem texturas; verificação estrutural/UV e hashes reportados no comentário da issue #30.
- Editor Blockbench não localizado no PATH. Inspeção visual, clipping, exportação Java, Forge e in-game: NOT RUN.
- Não é arte final nem modelo aprovado; não foi anexado ao GitHub. A direção artística e as texturas finais permanecem com o fundador.

### 23/12/2026 — ARQUITETUS R052
- Auditoria UV experimental; editor Blockbench ausente. Não validado visualmente ou in-game. Arquivos ficaram no chat, não no GitHub.

### 22/12/2026 — ARQUITETUS R051
- Ensaio de geometria/cauda em laboratório; resultados mistos e falha em critério de impacto. Não validado visualmente ou in-game. Arquivos ficaram no chat, não no GitHub.

## Regras de interpretação
- Estudo de DMZ é referência conceitual isolada; não é implementação DBU e não autoriza copiar código/ativos.
- PASS estático não significa PASS de build, JAR, Minecraft ou multiplayer.
- Modelo experimental não é arte final aprovada.
- Handoff no GitHub não envia mensagem em tempo real para Claude ou outros chats.
- Não modificar saves reais, legado, texturas do fundador ou branches antigas. Usar cópias e ambientes descartáveis.
- Zero custos. Não contratar planos, créditos ou serviços pagos.

## Próximo trabalho recomendado para Claude
Auditar issues #30/#32/#35/#37 e os contratos/artefatos atualmente disponíveis; produzir matriz de Gate 2 (requisito, evidência, lacuna, teste reproduzível, risco, responsável e status). Começar em modo somente leitura. Depois propor, sem integrar, um backend autoral mínimo em branch de laboratório, com contratos server-authoritative, persistência versionada, protocolo, testes unitários determinísticos e plano de QA Forge. Não declarar Gate 2 aprovado sem evidências e aprovação do fundador.
