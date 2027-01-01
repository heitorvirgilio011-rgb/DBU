# TX248 — Contrato autoral de combate defensivo para NPCs
Data: 2026-12-31
Base: `lab/tx237-frontal-guard-event-routing-20261231`
Escopo: contrato técnico/documental; nenhuma alteração de gameplay nesta rodada.

## 1. Evidência de origem (inspecionada nesta rodada)
- `mod/src/main/java/br/com/dbu/experimental/forge/fight/Fighting.java` (blob `1b310f099d15905cc590eeab78cb9b9fafd7ab4e`): `onHurt(LivingHurtEvent)` retorna imediatamente se a entidade atingida não for `ServerPlayer`. A mitigação atual portanto não cobre mobs/NPCs.
- `mod/src/main/java/br/com/dbu/experimental/core/combat/CombatState.java` (blob `1164fb6c974f1faf7b92a742255bbafce73f693c`): máquina de guarda sem dependência de Minecraft, com `receive(now, damage, kind, frontal)`, fadiga, defesa perfeita e quebra. O comentário atual descreve estado de um jogador e não salvo.
- `mod/src/main/java/br/com/dbu/experimental/core/combat/HitKind.java` (blob `32e20816a3d3fab5aff4afb8cef005bb5385b870`): distingue GOLPE, TECNICA e AMBIENTE; dano ambiental deve continuar fora da mitigação.
- `DuoGameTests.java` (blob `568c372bf840287ea32c1c3d54f7c017b69a359f`): `defesaSeguraParteDoFeixe` cobre dois jogadores e vida final 11 HP; não cobre mob defendendo-se.

## 2. Contrato funcional
1. **Opt-in explícito:** somente NPCs/mobs que implementem o contrato de combatente defensivo podem levantar guarda. Não aplicar defesa global a todas as entidades vivas.
2. **Autoridade:** decisões, relógio de combate, direção frontal, fadiga, quebra e alteração do dano são exclusivamente server-side e na thread do servidor. O cliente não envia resultado de mitigação.
3. **Estado:** uma instância de estado por entidade elegível e por vida/instância ativa. Não compartilhar estado entre entidades. A implementação deve definir armazenamento runtime com limpeza garantida em morte, remoção/despawn, unload de dimensão e parada do servidor; evitar mapa estático com referências fortes sem ciclo de limpeza.
4. **Persistência:** guarda ativa, janela de defesa perfeita, fadiga momentânea, atordoamento e quebra são transitórios e não devem ser persistidos por padrão. Em unload/reload, a entidade retorna sem guarda ativa e sem invulnerabilidade residual. Qualquer progressão permanente de NPC exigirá decisão arquitetural separada.
5. **Origem do ataque:** usar a posição real do atacante no servidor para determinar frontal/traseiro; não confiar em direção fornecida pelo cliente. Dano sem atacante ou de ambiente não aciona guarda.
6. **Tipos de dano:** GOLPE e TECNICA seguem a máquina de combate; AMBIENTE (queda, fogo, veneno, vazio, /kill e equivalentes) mantém a semântica atual e não pode virar invulnerabilidade de guarda.
7. **Compatibilidade:** não alterar o caminho atual de jogadores, PvP, dano vanilla de entidades não elegíveis, armas vanilla, missões, recompensas, TP ou saves. O novo caminho deve ser isolado por elegibilidade explícita.
8. **Reuso do núcleo:** CODEX deve avaliar reutilização direta de `CombatState` (que é puro e sem APIs Minecraft) ou extração de uma interface/contrato genérico. Não duplicar a fórmula de defesa em uma segunda implementação. Não mudar semântica de jogadores para acomodar NPCs.
9. **Falha segura:** se estado ausente, inválido ou entidade não elegível, manter dano vanilla integral. Falha de relógio/estado nunca concede invulnerabilidade.
10. **Sem recompensa colateral:** bloquear dano não concede TP, domínio, Ki, missão ou recompensa; não deve disparar efeitos de dano/knockback como se o golpe tivesse passado.

## 3. API conceitual mínima (não é código implementado)
- `isGuardEligible(LivingEntity entity)`: opt-in server-side.
- `guardState(LivingEntity entity)`: estado runtime isolado da entidade elegível.
- `isFrontal(LivingEntity target, Vec3 attackerPosition)`: cálculo autoritativo.
- `applyGuard(LivingHurtEvent event)`: aplica somente para entidade elegível e dano com atacante; preserva demais eventos.

Os nomes são rótulos de contrato, não APIs existentes.

## 4. Matriz de testes obrigatória
| Caso | Preparação | Aceite |
|---|---|---|
| NPC sem guarda | mob elegível, ataque frontal | dano integral |
| NPC guarda frontal | mob ativa guarda, ataque dentro da janela | dano mitigado conforme núcleo |
| NPC guarda traseira | atacante atrás | dano integral |
| Defesa perfeita | guarda levantada dentro da janela perfeita | dano zero e reação definida sem duplicar dano |
| Fadiga/quebra | pulsos repetidos de feixe | quebra no limiar idêntico ao núcleo; dano subsequente integral |
| Dano ambiental | fogo/queda sem atacante | sem mitigação de guarda |
| Não elegível | mob vanilla sem opt-in | comportamento vanilla inalterado |
| Morte/despawn/unload | entidade removida durante guarda | estado runtime removido; sem vazamento/reuso |
| Reentrada/reload | NPC reaparece/recarrega | sem guarda ou proteção residual |
| Regressão jogador | repetir duo1/duo3 | mesmos resultados e HP do cenário anterior |

Cada GameTest deve verificar HP inicial/final, tipo e direção do dano, e o estado pós-evento. O teste focal deve ser executável isoladamente e emitir resultado nominal arquivável.

## 5. Donos funcionais e critério de aceite
- CODEX: parecer de arquitetura sobre estado, elegibilidade, ciclo de vida e reuso de `CombatState`.
- NEXUS: integração com entidade/NPC e lifecycle.
- SENTINEL + PHOENIX: teste que falha antes da implementação e reprodução determinística; PHOENIX conduz correção apenas após teste vermelho.
- OMEGA: regressão em execução distinta, sem reutilizar o mesmo resultado da CI de desenvolvimento.
- ARGUS: auditoria de SHA, logs, cobertura e ausência de alteração em `main`/saves.
- Fundador: aprovação estratégica antes de qualquer integração oficial.

**Aceite da TX248:** contrato revisado pelo CODEX; API e ciclo de vida decididos; GameTests da matriz implementados em laboratório; teste focal isolado aprovado; regressão independente OMEGA aprovada; auditoria ARGUS anexada. Até lá, NPC guard permanece NÃO IMPLEMENTADO e Gate 2 permanece ABERTO.

## 6. Correção de proveniência a acompanhar
TX246 registra `CombatSelfTest 219/219 PASS`; TX247 diz que o número 219 não foi comprovado pelos metadados/logs que consultou. Esta é uma divergência documental, não uma falha de código. Manter o número como **registrado em TX246, aguardando conferência direta do log/artefato bruto**; não o apagar nem tratá-lo como validação independente até reconciliação.

## 7. Limites de governança
Somente documentação na branch de laboratório. Sem alteração de código, merge, release, publicação, monetização, acesso a saves reais ou cópia de código DMZ/DBC. Texturas permanecem sob controle exclusivo do fundador.
