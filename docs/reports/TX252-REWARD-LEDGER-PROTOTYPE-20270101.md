# TX252 — Protótipo de recompensa única (Java 17)

Data: 2027-01-01  
Branch: `lab/tx252-reward-ledger-prototype-20270101`  
Base: TX251 contract branch  
Setores: Engenharia (CODEX/VAULT/NEXUS), Narrativa (SAGA), Qualidade (PHOENIX/SENTINEL; OMEGA/ARGUS aguardam validação independente).

## Entrega
- Implementado `RewardLedger`, domínio Java 17 sem dependências externas.
- A chave idempotente é UUID do jogador + personagem + missão + recompensa.
- Claim, registro da chave e crédito são executados numa seção crítica sincronizada.
- Valida identidade/propriedade, conclusão da missão, vínculo da recompensa e quantidade/overflow.
- Criado harness executável com seis cenários, incluindo 32 claims concorrentes.
- Criado workflow isolado para compilar e executar os testes em Java 17.

## Evidência e status
- Código e workflow foram adicionados nesta branch isolada.
- Testes: aguardando execução do GitHub Actions após o push.
- Nenhum teste de Forge, cliente, servidor ou persistência em disco foi executado nesta rodada.
- Protótipo é in-memory; reinicialização perde estado. Não declarar como persistência concluída.
- Sem acesso a saves reais ou legado.

## Critério de aceite TX252
GitHub Actions verde com saída `TX252 TESTS PASSED: 6 scenarios`, incluindo exatamente um crédito em 32 chamadas concorrentes.

## Próximo responsável e tarefa
- PHOENIX: revisar cenário negativo e tentar quebrar a idempotência.
- OMEGA: repetir suíte separadamente após resultado verde.
- VAULT: próxima rodada implementar adapter durável com gravação atômica e recuperação.
- CODEX: aprovar integração do domínio com runtime Forge depois de persistência e contratos de rede.
- ARGUS: auditar propriedade, concorrência e recuperação.

## Referências públicas consultadas em 2027-01-01
- Forge 1.20.1 SavedData: https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/
- Forge 1.20.1 Capabilities: https://docs.minecraftforge.net/en/1.20.1/datastorage/capabilities/
- Forge Getting Started / Java 17: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/

## Governança
Nenhum merge para main, publicação, monetização, gastos, cópia de código de terceiros ou alteração de saves reais. Texturas continuam exclusivas do fundador.
