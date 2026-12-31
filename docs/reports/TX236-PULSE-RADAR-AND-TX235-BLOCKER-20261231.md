# TX236 — PULSE/RADAR: pesquisa pública e bloqueios de proveniência
Data: 2026-12-31
Repositório: heitorvirgilio011-rgb/DBU
Branch: lab/tx236-pulse-market-scan-20261231
Base: lab/tx234-combat-source-audit-20261231
Escopo: pesquisa pública de demandas/tendências e reconciliação do bloqueio TX235. Nenhum código de terceiros foi copiado; nenhum código de gameplay foi alterado.

## 1. Achados públicos novos consultados nesta rodada

### A. DragonMine Z — página CurseForge
URL: https://www.curseforge.com/minecraft/mc-mods/dragonminez
Consulta: 2026-12-31.
A página identifica Forge 1.20.1, release 2.2.1 em 2026-10-30, licença GPLv3, mais de 1,1 milhão de downloads e recursos descritos como criação de personagem, raças, personalização, atributos, técnicas, transformações, NPCs, estruturas e dimensões.
Interpretação DBU: evidência de que personalização/progressão e conteúdo de exploração continuam compondo a proposta central desse subgênero. Não é evidência de que cada recurso seja solicitado individualmente pela comunidade. Não reutilizar código ou assets.

### B. Reddit — feedback em mod Dragon Ball em desenvolvimento
URL: https://www.reddit.com/r/feedthebeast/comments/1rnrat1/
Publicação original: 2026-03-08 (data mostrada no resultado consultado); consulta: 2026-12-31.
Amostra visível: 108 votos no post; comentários visíveis incluem pergunta sobre ataques (24 votos), elogio às animações de cabelo (11), elogio às animações de voo (3) e sugestão/pergunta sobre voo funcional (3; resposta do autor diz que o voo mostrado já era funcional).
Interpretação DBU: sinal pequeno e enviesado de interesse em animação de cabelo, voo e combate/ataques. A amostra é um único post e não representa consenso nem frequência independente.

### C. Reddit — preferência por combate mais dinâmico
URL: https://www.reddit.com/r/feedthebeast/comments/1x2482l/
Publicação original: 2026-10-10 (data mostrada no resultado consultado); consulta: 2026-12-31.
Amostra visível: 78 votos no post; o autor descreve intenção de evitar combate rígido e ataques de Ki pouco responsivos; comentários visíveis incluem elogios à proposta. 
Interpretação DBU: sinal de interesse por combate responsivo e técnicas úteis, mas autorrelato de um criador, não medição comparativa de satisfação.

### D. DBC Reforged — página CurseForge
URL: https://www.curseforge.com/minecraft/mc-mods/dbc-reforged
Consulta: 2026-12-31.
A página lista foco em compatibilidade, correções, sagas persistentes, técnicas e sistemas configuráveis. A listagem consultada mostra atualização em 2026-12-27 para 1.7.10.
Interpretação DBU: referência de temas de manutenção e persistência; não é evidência de defeito em DBU nem permissão para copiar implementação. A página não é pesquisa independente de usuários.

## 2. Deduplicação e qualidade da evidência
- Fontes de plataformas diferentes: CurseForge e Reddit.
- DBC Reforged e DragonMine Z são páginas de projeto, não relatos independentes de jogadores.
- Os dois posts do Reddit são amostras pontuais; não extrapolar para toda a comunidade.
- Não foram encontrados nesta rodada dados comparáveis de frequência de pedidos ao longo do tempo.
- Não houve contato externo, publicação em comunidade ou envio de mensagens.
- Não foi possível confirmar fontes públicas independentes suficientes para afirmar consenso.

## 3. Sugestões ao backlog (não aprovadas)
1. Combate responsivo e feedback claro de impacto: teste de aceitação futuro deve medir latência percebida/resultado determinístico dos pulsos e garantir utilidade das técnicas; não iniciar antes de estabilizar o contrato de dano.
2. Voo e animação de cabelo: manter no backlog visual/controle; validar com protótipos autorais e teste de acessibilidade, sem reutilizar assets.
3. Progressão/missões persistentes: priorizar idempotência e reconexão; teste de aceitação deve impedir recompensa duplicada após relog/reenvio.

## 4. Bloqueio de engenharia TX235
Issue: https://github.com/heitorvirgilio011-rgb/DBU/issues/41
TX234 commit: https://github.com/heitorvirgilio011-rgb/DBU/commit/f96cc1c6e4b5c3d5ac3cde3403ea31306123189a
Consulta de workflow push para SHA TX234 em 2026-12-31: zero execuções retornadas.
O commit TX234 contém apenas o relatório de auditoria (diff do commit confirma um único arquivo Markdown). Logo, não há código de correção nem execução associada a esse SHA.
O issue #41 registra o bloqueio: os paths completos dos fontes e do GameTest não foram preservados no handoff TX234. Blob SHAs isolados não bastam para recuperar conteúdo sem paths.
Próximo passo obrigatório: localizar via branch de laboratório os caminhos exatos de DuoGameTests.java, Fighting.java, TechniqueDefinition.java e CombatState.java; então ler os arquivos no mesmo ref, executar o teste focal pré-correção e registrar SHA/log antes de modificar código.
Não adivinhar caminhos nem fabricar teste/runtime.

## 5. Responsáveis funcionais e aceite
- PULSE/RADAR: pesquisa pública e deduplicação — concluída com limitações descritas.
- STRATEGOS: avaliar sugestões; não há aprovação automática.
- PHOENIX/CODEX: retomar correção apenas quando os paths/fontes forem recuperados.
- SENTINEL: executar teste focal pré-correção no SHA exato.
- OMEGA: regressão independente pós-correção.
- ARGUS: auditar diff, SHA, workflow, logs e artefatos.

Aceite desta rodada: relatório versionado e linkável; fontes/datas/vieses explícitos; bloqueio de engenharia corretamente descrito. Não implica aprovação do Gate 2.

## 6. Plataforma
Forge oficial lista Minecraft 1.20.1 - 47.4.32 (publicado em 2026-12-18): https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
Documentação oficial Forge 1.20.x exige JDK/JVM 17 de 64 bits: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
Sem mudança recomendada na plataforma nesta rodada.

## Guardrails
Laboratório isolado; sem merge em main, sem saves reais, sem publicação/monetização, sem código/asset DMZ/DBC copiado e sem edição de texturas.
