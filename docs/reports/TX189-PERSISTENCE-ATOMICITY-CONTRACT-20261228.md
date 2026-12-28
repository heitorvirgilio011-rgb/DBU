# TX189 — Contrato de atomicidade da recompensa e recuperação

Data: 2026-12-28
Branch: `lab/tx189-persistence-atomicity-contract-20261228`
Base: `lab/tx188-mission-reward-idempotency-20261228`
Escopo: contrato de persistência e plano de falhas para a recompensa única da missão Saiyajin. Somente documentação; sem alteração de produção, adaptador, save ou instalação.

## 1. Evidências lidas nesta rodada

- TX188 e `ProgressionSelfTest.java` foram relidos diretamente no GitHub.
- `PlayerProfile.java` foi lido integralmente na branch `lab/tx155-codigo-mod-20261227`.
- `PlayerProfile.completeMission()` altera em memória, na mesma chamada, `missionRewarded=true`, `stage=COMPLETED` e credita `QUEST_REWARD_TP`.
- `PlayerProfile.restore(...)` rejeita estados incoerentes entre `COMPLETED` e `missionRewarded`, e valida limites básicos do perfil.
- `SAVE_VERSION=1` existe no agregado, mas a leitura feita nesta rodada não identificou nem validou um adaptador real de gravação atômica no servidor. O adaptador e seu comportamento permanecem NÃO VERIFICADOS.
- O workflow push consultado para o commit do teste TX188 retornou lista vazia. Não houve evidência de execução de Gradle ou Actions.

## 2. Contrato obrigatório proposto para VAULT/SYNAPSE

A unidade lógica de persistência deve incluir, no mesmo snapshot versionado do jogador:
- identificador do jogador;
- versão do schema;
- TP após a recompensa;
- estado da missão;
- flag `missionRewarded`;
- demais campos do `PlayerProfile` necessários para restauração coerente.

A operação de conclusão precisa seguir esta ordem transacional:
1. Carregar o snapshot atual e sua revisão.
2. Aplicar a conclusão ao estado em memória.
3. Serializar um snapshot completo para uma gravação temporária/atômica, sem sobrescrever o último snapshot válido antes da confirmação.
4. Confirmar a persistência do snapshot inteiro.
5. Só então confirmar sucesso ao chamador/cliente.

Se a tecnologia de save não permitir atomic rename/commit, usar mecanismo equivalente de journal ou ledger idempotente com chave estável `playerId + missionId + rewardId`, revisão e deduplicação no servidor. Não usar apenas um booleano enviado pelo cliente.

## 3. Matriz de falhas requerida

| Ponto de interrupção | Estado aceitável após restart |
|---|---|
| Antes de aplicar recompensa | Missão ainda não paga; pode tentar novamente |
| Após alterar memória, antes de iniciar gravação | Snapshot anterior íntegro; pode tentar novamente |
| Durante gravação temporária | Snapshot anterior íntegro; temporário incompleto descartado |
| Após commit persistente, antes da resposta | Recompensa consta exatamente uma vez; retry não credita novamente |
| Após resposta ao cliente | Recompensa consta exatamente uma vez |
| Snapshot corrompido/inválido | Não apagar silenciosamente; preservar backup e falhar de modo explícito |

A condição de sucesso é: TP e marcador de recompensa correspondem à mesma revisão persistida. Não pode existir snapshot válido com TP creditado e `missionRewarded=false`, nem com `missionRewarded=true` e TP anterior ao crédito esperado.

## 4. Testes necessários antes de Gate 2

- Teste de unidade TX188: executar a suíte e confirmar que a recompensa não duplica após restauração lógica.
- Teste do adaptador: gravar, fechar processo e reabrir usando o backend real de save.
- Teste de crash: interromper o processo em cada janela da matriz e validar a recuperação.
- Teste de retry: repetir o pedido após timeout/perda da resposta.
- Teste concorrente: duas solicitações de conclusão para o mesmo jogador/missão; somente uma revisão pode efetivar o crédito.
- Teste de compatibilidade: ler snapshot anterior e preservar dados desconhecidos/versões futuras conforme política explícita, sem reset destrutivo.
- OMEGA deve repetir os testes independentemente; ARGUS deve revisar logs, hashes e snapshots antes/depois.

## 5. Limites e bloqueios

- Não foi encontrado/validado nesta rodada o caminho concreto do adaptador Forge SavedData/NBT ou armazenamento equivalente; não afirmar que o mecanismo proposto já existe.
- Sem executor JDK 17 + checkout, TX188 permanece NOT RUN; não há prova de compilação.
- Sem instância descartável e backend de save real, crash recovery, reconexão e servidor dedicado permanecem NOT RUN.
- Não foi criado JAR nem SHA-256.
- Gate 2 permanece PENDENTE.

## 6. Responsáveis funcionais e aceite

- VAULT: identificar o adaptador real e implementar/confirmar snapshot atômico ou ledger idempotente.
- SYNAPSE: garantir autoridade do servidor, serialização de pedidos e proteção contra retries/concorrência.
- SENTINEL: automatizar a matriz de falhas.
- PHOENIX: reproduzir primeiro qualquer falha com teste vermelho e corrigir com o dono do módulo.
- OMEGA: regressão independente.
- ARGUS: auditoria independente de evidências e dados.
- CODEX: decidir o contrato técnico; fundador aprova qualquer mudança estratégica.

Aceite: build e testes executados; recompensa única confirmada após save/relog, retry, concorrência e interrupção controlada; último snapshot íntegro preservado; logs e hashes anexados.

## 7. Proteções

Sem merge, alteração de `main`, publicação, monetização, gastos, alteração de instalação principal ou saves reais. Sem cópia de código/ativos DMZ ou DBC. Texturas continuam exclusivas do fundador.
