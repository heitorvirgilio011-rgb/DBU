# TX220 — Diagnóstico de falha de CI e bloqueio de dependências Forge

Data: 2026-12-30  
Setor: 02 Engenharia / 06 Qualidade / 09 Infraestrutura  
Frente: B (validação do cliente), com bloqueio de infraestrutura identificado  
Branch: lab/tx202-wrapper-version-reconciliation-20261229  
Commit analisado: 457e4152527942dd6c5a1f5828d47532c9832468

## Resultado verificável

A execução GitHub Actions 52679741985 (run #15) terminou com conclusão `failure`.

Link: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52679741985

Job: `forge-build`  
Job ID: 163030677567

Etapas concluídas antes da falha:
- Checkout da branch experimental.
- JDK Temurin 17.0.21 instalado.
- Validação do Gradle Wrapper.
- Verificação do checksum e URL do Gradle 9.8.2.
- Registro de ambiente.

A etapa `Compile and run all configured verification suites` falhou. Por isso, a etapa TX219 de isolamento de caminhos e o smoke test do servidor foram ignorados.

## Diagnóstico dos logs

O log mostra:
- ForgeGradle/Mavenizer processando `net.minecraftforge:forge:1.20.1-47.4.32`.
- Falha em `injectData[forge][official-1.20.1]`.
- Causa raiz reportada: `java.net.http.HttpTimeoutException: request timed out`.
- O processo filho do Mavenizer aparece executando com `/usr/lib/jvm/temurin-25-jdk-amd64/bin/java`, embora o launcher Gradle da CI tenha sido configurado com Temurin 17.0.21.

A evidência aponta primeiro para timeout de obtenção/processamento de dependência Forge. A diferença de JVM do processo filho merece investigação separada; não há evidência suficiente para afirmar que ela causou a falha.

## Impacto

- Não há aprovação de build para o commit TX219.
- Os testes de isolamento TX219 não chegaram a executar.
- O smoke test do servidor foi ignorado.
- Nenhum teste de inicialização gráfica do cliente foi executado.
- Nenhum JAR válido foi comprovado por esta execução.
- Não há evidência de alteração ou uso de saves pessoais.

## Próxima ação delimitada

Responsáveis funcionais:
- FORGE + DEVOPS: repetir a compilação em execução limpa, mantendo Java 17, com timeout adequado e sem alterar versões.
- SANDBOX: preservar diretórios separados e não copiar saves reais.
- SENTINEL: capturar a seção completa do erro e confirmar se o timeout é transitório.
- CODEX: revisar por que o processo Mavenizer escolheu Java 25 e decidir se a configuração do toolchain precisa ser explicitada.
- PHOENIX: só corrigir código se houver falha reproduzível de código; não mascarar falha de rede como bug de implementação.
- OMEGA: repetir regressões após build aprovado.
- ARGUS: auditar evidências independentes.

Critério de aceite:
1. Build completo termina com sucesso.
2. TX219 aceita dois diretórios clientes distintos.
3. TX219 rejeita caminho sobreposto ao diretório do servidor.
4. Smoke test do servidor passa.
5. Só então tentar inicialização gráfica real do cliente em ambiente descartável.

## Fontes técnicas consultadas em 30/12/2026

- Forge 1.20.1 downloads: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html (47.4.32 recomendada; listagem registra publicação em 18/12/2026).
- Gradle Compatibility Matrix: https://docs.gradle.org/current/userguide/compatibility.html (Java 17 suportado para execução nas versões Gradle listadas).
- Gradle JVM Toolchains: https://docs.gradle.org/current/userguide/toolchains.html (documenta separação entre JVM de execução, compilação e testes).

## Decisão

Não alterar dependências, não atualizar Forge, não executar cliente e não integrar em main nesta rodada. Repetir a etapa de build e diagnosticar a JVM do processo Mavenizer antes de avançar.
