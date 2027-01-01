# TX255 — Plano executável de falha e idempotência de recompensas
Data: 2027-01-01
Frente: A — VAULT / SAGA / PHOENIX / SENTINEL
Branch: lab/tx237-frontal-guard-event-routing-20261231
Base documental: TX254 (blob 3a8f5f2141e504d736f3a098f5d541c138821577)

## Resultado desta rodada
A TX254 foi recuperada do GitHub. A tentativa de localizar os fontes Java citados no relatório (Saga.java, StoryReward.java, StorySession.java, ProfileStore.java) por seus caminhos presumidos retornou HTTP 404. A busca de código no repositório conectado também não encontrou esses símbolos no índice pesquisável (o índice cobre a branch padrão). Portanto, não foi possível confirmar os caminhos reais dos fontes nem editar implementação com segurança. Nenhum código de gameplay foi alterado.

## Decisão técnica
Não usar uma sequência ingênua gravar PENDING, entregar, gravar DELIVERED se a entrega externa (inventário/TP) não compartilhar a mesma transação durável. Uma queda entre o efeito e o registro final ainda pode duplicar a entrega.

O contrato de implementação deve escolher uma destas estratégias:
1. Efeito idempotente por rewardId (preferida para TP): persistir um ledger de IDs aplicados e fazer a aplicação do TP consultar/atualizar o ledger na mesma mutação serializada do perfil. A repetição do pedido com o mesmo ID torna-se no-op.
2. Inbox durável (itens): inserir uma entrada imutável na inbox com rewardId, item, quantidade e estado; a reivindicação move a entrada por operação serializada e idempotente. Não usar drop no mundo como fallback.
3. Se a entrega não puder ser tornada atômica: tratar a inbox como fonte da verdade e só considerar entregue quando a retirada for confirmada por uma operação que também atualize o inventário e o ledger; documentar explicitamente os limites de crash do mecanismo de persistência escolhido.

Estados sugeridos: PENDING, CLAIMING (com token/nonce estável), DELIVERED. CLAIMING sozinho não prova que o efeito ocorreu e precisa de reconciliação conservadora; nunca reaplicar automaticamente um efeito ambíguo que não seja idempotente.

## Matriz de injeção de falhas
| Ponto de falha | Estado durável esperado | Recuperação esperada |
|---|---|---|
| Antes de criar claim | Sem claim | Pedido pode ser processado uma vez |
| Depois de criar claim, antes do efeito | PENDING | Reconciliar e aplicar uma vez |
| Durante efeito TP | Ledger/profile update atômico | Repetição vira no-op |
| Depois de inserir inbox, antes de confirmar resposta | Inbox contém rewardId | Repetição não cria segunda entrada |
| Inventário cheio | Entrada continua na inbox | Resgate posterior, sem drop |
| Desconexão durante pedido | Resultado determinado pelo ledger/inbox | Repetição pelo cliente é segura |
| NBT malformado/versão futura | Perfil em estado protegido | Não resetar nem sobrescrever |
| Dois pedidos simultâneos iguais | Um único claim serializado | Um efeito no máximo |

## Casos de teste mínimos (SENTINEL)
1. sameRewardId_tp_isAppliedOnce: solicitar 3 vezes, saldo aumenta uma vez.
2. sameRewardId_item_createsOneInboxEntry: solicitar 3 vezes, uma entrada na inbox.
3. crashAfterPending_recovers: falha antes do efeito, reiniciar/reconectar e aplicar uma vez.
4. crashAfterEffect_tp_isNoOp: falha após efeito TP; repetir não altera saldo novamente.
5. fullInventory_usesInboxNotWorldDrop: inventário cheio nunca gera drop de recompensa.
6. duplicateConcurrentClaims_areSerialized: pedidos concorrentes para mesmo ID não duplicam.
7. futureOrCorruptData_isProtected: preservar payload inválido/versão futura.
8. legacyMissionReward_remainsOnce: regressão de PlayerProfile.completeMission().

## Divisão e aceite
- CODEX: escolher estratégia de atomicidade compatível com o armazenamento efetivo.
- VAULT: localizar o verdadeiro limite transacional e implementar ledger/inbox.
- SAGA: tornar o avanço narrativo um pedido idempotente por rewardId.
- PHOENIX: primeiro escrever o teste que falha contra a implementação atual; depois corrigir com o dono do módulo.
- SENTINEL: executar a matriz no GameTest/servidor descartável.
- OMEGA: repetir os testes em execução separada.
- ARGUS: conferir logs, hash do JAR, branch e ausência de alterações em main/saves reais.

Aceite: os oito testes aprovados, logs preservados, JAR identificado por SHA-256 e revisão independente concluída. Nenhuma integração oficial sem aprovação estratégica do fundador.

## Evidência e limites
- Fonte documental TX254: blob SHA 3a8f5f2141e504d736f3a098f5d541c138821577.
- Caminhos Java presumidos: 404 na branch consultada; não inferir que os arquivos não existem em outro diretório.
- Busca de símbolos: sem resultados no índice da branch padrão; não é prova de ausência na branch experimental.
- Nenhum GameTest, crash real ou build foi executado nesta rodada.
