# DBU TX148 — Regressão concorrente de recompensa única

Data: 2026-12-27 03:38 BRT  
Base: `lab/tx147-reward-atomicity-contract-20261227`  
Frente: A — persistência/anti-duplicação (a Frente B foi reavaliada e continua bloqueada por DNS).  
Setores/funções: Engenharia (VAULT/CODEX), Qualidade (PHOENIX/SENTINEL/OMEGA), Infraestrutura (TOOLSMITH), Administração (JARVIS/ATHENA).

## Objetivo delimitado
Estressar o contrato TX147 sob concorrência: doze solicitações simultâneas para a mesma combinação jogador/missão devem produzir exatamente uma recompensa e uma linha no ledger. Este é um teste isolado de persistência; não é integração Minecraft.

## Artefato
`docs/lab/tx148/test_concurrent_reward_claim.py`

SHA-256: `e8ad415a07864295d8f22b7c4084794faaa654b1fa499fd2fbb178c0cb50c4be`

Ambiente: Linux x86_64, Python 3.13.5, SQLite da biblioteca padrão. Banco temporário descartável por caso.

## Evidência executada
Comando: `python3 /tmp/tx148_concurrency.py`  
Resultado de uma execução: 12 workers sincronizados por barreira; 1 reivindicação vencedora; saldo final 150 TP (inicial 100 + 50); 1 linha de ledger.

Stress adicional: 25 casos isolados consecutivos, total de 300 tentativas concorrentes.  
Resultado: 25/25 casos PASS; em cada banco, exatamente 1 crédito, saldo 150 e 1 linha de ledger. Nenhum banco/salve real foi usado.

## Limites
- Teste em SQLite/Python, não Java/Forge.
- Concorrência entre threads/processos no mesmo host não representa automaticamente cliente-servidor Minecraft nem falha abrupta de SO/energia.
- A execução local do teste e o código publicado são evidências distintas; o hash acima identifica o script versionado.
- ARGUS ainda não realizou auditoria independente; repetição no mesmo executor não conta como validação independente.

## Frente B — verificação de ambiente nesta rodada
Nova verificação em 2026-12-27 03:37 BRT:
- Debian Linux x86_64.
- OpenJDK/Javac 21.0.12.1; Java 17 não disponível.
- Gradle não encontrado no PATH.
- `getent ahostsv4` não retornou endereços para `files.minecraftforge.net`, `maven.minecraftforge.net`, `learn.microsoft.com` ou `aka.ms`.
- Não foi baixado MDK/JDK; nenhum build, JAR, inicialização cliente ou servidor ocorreu.

Pesquisa pública nesta rodada:
- Forge oficial lista 1.20.1-47.4.32 como Latest e Recommended, com data 2026-12-18 e MDK SHA-1 `bddc4cafd9e0d28d504e59a77e2eb092d7516502`: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Documentação oficial Forge 1.20.1 exige JDK 17 de 64 bits: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/
- Microsoft Learn lista OpenJDK 17.0.21.1 para Linux x64, com SHA-256 e assinatura para verificação: https://learn.microsoft.com/java/openjdk/older-releases

## Governança / próximo passo
Issue #30 continua sendo a fonte oficial de planejamento; Etapa 1 requer projeto isolado, build reproduzível, JAR com log/hash e inicialização em mundo descartável. TX148 não satisfaz esse gate.
- TOOLSMITH: desbloquear resolução DNS/rede do executor; aceite: resolução e HTTPS aos domínios oficiais.
- JUSTICE: obter JDK 17 Linux x64 e verificar SHA-256/assinatura; aceite: `java -version` e `javac -version` em 17.
- FORGE/DEVOPS: obter MDK 47.4.32, verificar integridade, executar Gradle wrapper; aceite: build reproduzível com log e JAR SHA-256.
- SENTINEL: inicializar cliente e mundo descartável; depois servidor dedicado/reconexão.
- ARGUS: revisar independentemente TX147/TX148, concorrência, rollback e limites.

Nenhuma alteração em `main`, nenhum merge, publicação, monetização, contato externo, uso de saves reais ou incorporação de código DMZ/DBC. TX148 permanece em branch de laboratório.
