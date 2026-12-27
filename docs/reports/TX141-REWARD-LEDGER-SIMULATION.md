# DBU TX141 — Simulador isolado de ledger de recompensas

Data: 2026-12-26
Setores: Engenharia (VAULT/CODEX), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX)
Base: TX140, sem integração ao mod.

## Entrega
Harness de referência em Python + SQLite com banco temporário e UUID sintético. Não é código de produção Forge nem implementação Java. A configuração de recompensas é mantida no servidor simulado; o chamador informa apenas o identificador da recompensa, nunca a quantidade.

## Auditoria corretiva
A revisão do arquivo versionado encontrou cinco chamadas de teste que passavam o inteiro `100` como quarto argumento posicional de `grant`. Esse parâmetro é `fail_before_commit`, não a quantidade de TP. Logo, os testes de replay, concorrência e recuperação acionavam a falha injetada em vez de testar os cenários pretendidos. A alegação anterior de 6/6 aprovações não era sustentada pelo arquivo versionado e foi retirada.

PHOENIX reproduziu o defeito na versão anterior:
- 6 testes: 1 erro e 1 falha;
- correção: removidos os cinco argumentos posicionais indevidos;
- versão corrigida: 6 testes executados, 0 falhas, 0 erros, em SQLite temporário nesta sessão.

## Casos após correção
- concessão única;
- repetição idempotente;
- 20 solicitações concorrentes;
- rollback de falha antes do commit;
- commit durável com resposta perdida e replay;
- rejeição de identificador de recompensa desconhecido.

## Evidência e limites
A correção foi gravada nesta branch de laboratório. A suíte corrigida foi executada nesta sessão usando SQLite temporário. Não houve Forge, Minecraft, servidor dedicado, rede real ou saves do DBU envolvidos. O teste demonstra o comportamento do simulador, não prova a implementação final nem atomicidade de um backend de produção.

## Bloqueios e próximos responsáveis
- CODEX/VAULT: revisar contrato e adaptação para persistência Java/Forge.
- OMEGA: repetir os casos de forma independente, incluindo múltiplas execuções concorrentes.
- ARGUS: auditar o harness, o diff e os resultados independentemente.
- SENTINEL: acrescentar reinício de processo e teste de recuperação após reabrir o mesmo banco.
- Fundador: aprovar qualquer integração estratégica.

Aceite desta rodada: defeito reproduzido, cinco chamadas corrigidas e seis testes aprovados após correção. Gate 2 permanece aberto.
