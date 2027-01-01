# TX252 — Auditoria de limites e concorrência do RewardLedger

Data: 2027-01-01  
Branch: `lab/tx252-reward-ledger-prototype-20270101`  
Setores: Engenharia (CODEX/VAULT/NEXUS), Qualidade (PHOENIX/SENTINEL; OMEGA/ARGUS aguardam repetição/auditoria independente).

## Verificação do estado anterior
- Código-fonte e harness lidos diretamente da branch.
- Workflow `TX252 Reward Ledger Tests` confirmado.
- GitHub Actions run `53196372230`: job `reward-ledger` concluído com `success`.
- As seis verificações originais compilaram e executaram em Java 17, incluindo 32 claims concorrentes com exatamente um crédito.

## Entrega desta rodada
O harness foi ampliado com um sétimo cenário:
- rejeitar identificador de personagem vazio;
- aceitar um crédito grande válido próximo do limite de `long`;
- rejeitar operação que causaria overflow;
- garantir que o saldo permaneça inalterado após a rejeição.

Arquivo alterado:
`lab/backend/src/test/java/com/envisiongames/dbu/progress/RewardLedgerTest.java`

Commit do teste: `29d091f747aaf840944dde3a96e0f0cc42bd44b6`  
Commit do relatório atualizado: registrado no histórico desta branch.

## Resultado de validação
- Suíte ampliada (7 cenários): PASS.
- GitHub Actions run `53202724856`: concluído com `success`.
- Job `reward-ledger`: checkout, Java 17, compilação e execução dos cenários concluídos com sucesso.
- A suíte inclui 32 claims concorrentes e verifica exatamente um crédito, além de IDs vazios e overflow.
- Esta evidência é validação automatizada da mesma branch; não equivale a auditoria independente de OMEGA/ARGUS.
- Nenhum teste de persistência em disco, reinicialização, Forge, cliente ou servidor foi executado nesta rodada.

## Limitações técnicas identificadas
- `RewardLedger` permanece exclusivamente em memória; reinicialização perde saldo e chaves de idempotência.
- `missionCompleted` e `rewardBelongsToMission` são fatos booleanos recebidos como argumentos. O comentário exige que sejam derivados de estado confiável do servidor; o futuro handler de rede não pode repassar afirmações do cliente.
- `synchronized` protege somente uma instância dentro de um processo; não fornece transação entre processos/servidores.
- A identidade/posse deve ser resolvida no servidor a partir da sessão autenticada e do registro do personagem.

## Próxima entrega
VAULT/CODEX: projetar e implementar adapter durável versionado com gravação atômica e recuperação; manter o domínio desacoplado do Forge.
PHOENIX: revisar os cenários negativos e tentar quebrar a idempotência.
OMEGA: repetir a suíte em execução independente e registrar resultado separado.
ARGUS: auditar a fronteira de confiança dos fatos de missão e propriedade.
Critério de aceite da persistência: após claim, fechar/reabrir armazenamento, repetir a mesma chave e observar `ALREADY_CLAIMED` com saldo idêntico.

## Referências oficiais consultadas
- Forge SavedData 1.20.1: https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/
- Forge Getting Started (Java 17): https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
- Forge physical/logical sides: https://docs.minecraftforge.net/en/1.20.x/concepts/sides/

## Governança
Branch de laboratório isolada. Nenhum merge para `main`, publicação, monetização, gasto, cópia de código DMZ/DBC ou acesso/modificação de saves reais. Texturas continuam exclusivas do fundador.
