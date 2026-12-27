# TX159 — auditoria de prontidão de testes da correção TX158 (27/12/2026)

## Setores e escopo
06 Qualidade (SENTINEL/OMEGA/ARGUS), 09 Infraestrutura (SANDBOX/DEVOPS) e 02 Engenharia (FORGE/CODEX).
Auditoria documental e de configuração do teste adicionado na TX158. Nenhum código de gameplay alterado.

## Verificações realizadas nesta rodada
- Releitura do último registro TX158 na issue #38.
- Recuperação do commit TX158 e inspeção do diff, dos dois arquivos Java alterados e do build.gradle.
- Consulta dos GitHub Actions runs associados ao commit TX158 e da coleção recente de workflows.
- Diagnóstico real do executor: OpenJDK/Javac 21.0.12.1; nenhum JDK 17 listado; Gradle global ausente; DNS github.com sem resposta; checkout local inexistente.

## Constatações
1. O teste `ProfileStoreGuardGameTests.campoObrigatorioAusenteProtegePerfil` está no código-fonte e usa `@GameTestHolder`, `@PrefixGameTestTemplate(false)` e template `empty`.
2. `build.gradle` configura toolchain Java 17, exclui `**/gametest/**` do JAR de distribuição e define a run configuration `gameTestServer` do Forge. A exclusão do JAR não prova nem invalida a descoberta do teste na execução de desenvolvimento; isso precisa ser confirmado pelo log real de `runGameTestServer`.
3. O build também liga seis suites Java autocontidas ao task `check`: Core, Combat, Customization, Form, Story e Progression.
4. A consulta à API GitHub retornou zero workflow runs associados ao commit TX158 e zero runs na listagem consultada; portanto não existe evidência de CI executada para esse commit.
5. Nenhuma compilação ou GameTest foi executado neste executor. Resultado Forge/GameTest: NOT RUN.

## Risco e decisão
A correção TX158 permanece candidata, não validada. O teste foi criado, mas sua compilação, descoberta pelo Forge e execução ainda não foram comprovadas. Não marcar Gate 2 como aprovado.

## Próximos responsáveis e aceite
- SANDBOX/DEVOPS: disponibilizar checkout TX158 e JDK 17 (64-bit), com acesso às dependências Maven/Forge.
- FORGE: executar `cd mod && ./gradlew build` e guardar log integral.
- SENTINEL/OMEGA: executar `cd mod && ./gradlew runGameTestServer`; confirmar explicitamente o nome do novo GameTest no resumo e a ausência de falhas/regressões.
- ARGUS: auditar diff e logs independentemente.
- Aceite: build PASS; novo GameTest descoberto e PASS; seis suites `check` PASS; log reproduzível anexado. Cliente Minecraft e servidor dedicado continuam validações separadas.

## Segurança e limites
Sem merge, sem publicação, sem monetização, sem alteração de saves/instalação principal. Branch experimental isolada. A cobertura do organograma segue limitada ao plano fornecido: ele lista 12 setores e 58 funções, embora a meta declarada seja 14 setores e 60 funções; os dois setores/funções ausentes não foram inventados.
