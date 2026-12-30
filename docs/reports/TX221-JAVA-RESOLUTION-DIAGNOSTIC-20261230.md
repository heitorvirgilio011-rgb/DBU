# TX221 — Instrumentação da resolução de Java na CI

Data: 2026-12-30
Setores: 02 Engenharia / 06 Qualidade / 09 Infraestrutura
Frente: B — recuperação do build antes do smoke test do cliente
Branch: lab/tx202-wrapper-version-reconciliation-20261229

## Leitura do registro anterior
O relatório TX220 foi relido na branch. A execução 52679741985 terminou em failure na etapa de compilação. Os passos de isolamento TX219 e smoke test do servidor foram ignorados. O log reportado indicou HttpTimeoutException durante injectData de Forge 1.20.1-47.4.32. O processo filho Mavenizer apareceu associado a Temurin 25, enquanto o setup da CI declara Temurin 17. A relação causal não foi demonstrada.

## Entrega desta rodada
Foi adicionada ao workflow .github/workflows/tx205-forge-build.yml uma etapa de diagnóstico antes da compilação. Ela registra:
- JAVA_HOME (sem despejar outras variáveis de ambiente);
- caminho de java resolvido no PATH;
- saída de java -version;
- caminho real do executável resolvido.

Commit da instrumentação: 62b56e2503f5458551d76a4b92182140c7eee296

## Limites
A etapa de diagnóstico não altera versões, dependências, cache, saves, diretórios de execução nem configuração do Forge. Não força Java 17 no processo Mavenizer, pois ainda não há prova de que a seleção da JVM seja a causa do timeout. Também não mascara erros de rede nem repete automaticamente downloads.

## Validação
O commit dispara o workflow TX205 pela regra de push. O diagnóstico só será considerado observado quando a execução associada terminar e o log tx221-java-resolution.log estiver disponível. Nesta gravação, não declarar build aprovado nem cliente iniciado.

## Próximos responsáveis funcionais
- DEVOPS + FORGE: observar o log TX221 e classificar se o Java efetivo resolvido é 17 ou 25.
- CODEX: se houver divergência reproduzível, definir correção explícita de JVM sem atualizar dependências.
- SENTINEL: confirmar se o timeout Forge é transitório ou repetível.
- PHOENIX: corrigir apenas defeito de código reproduzido, não timeout externo.
- OMEGA: repetir regressões após build completo.
- ARGUS: auditar log e artefatos separadamente.

## Critério de aceite
1. Log de resolução Java presente e legível.
2. Build completo termina com sucesso.
3. Teste TX219 de dois diretórios distintos e rejeição de sobreposição executa.
4. Smoke test do servidor passa.
5. Só então iniciar cliente gráfico em ambiente descartável.

Sem merge em main, sem publicação, sem monetização e sem uso de saves pessoais.
