# TX203 — Integridade do resultado de build e reconciliação do estado real (30/12/2026)

## Escopo
Rodada delimitada de infraestrutura/CI na branch isolada `lab/tx203-build-pipeline-exitcode-20261230`. Nenhuma alteração em `main`, instalação principal ou saves. Nenhuma publicação ou monetização.

## Estado do repositório verificado nesta execução
- Repositório: `heitorvirgilio011-rgb/DBU`.
- Busca de commits recentes retornou como commit mais recente acessível `a5d554b5ca18eb7cdc625bcc57b3eeb26d97312b`, datado de 25/12/2026.
- Busca de branches laboratoriais encontrou `lab/tx200-wrapper-verification-tools-20261229`, `lab/tx201-wrapper-validation-ci-20261229` e `lab/tx202-wrapper-version-reconciliation-20261229`; não encontrou branches TX218–TX223.
- O relatório TX202 foi lido diretamente no GitHub. Ele registra que o wrapper JAR tem SHA-256 `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`, reconhecido pela ação oficial como Wrapper Gradle 8.8/8.7, enquanto `gradle-wrapper.properties` solicita Gradle 9.8.2.
- A configuração do wrapper solicita URL 9.8.2 e checksum de distribuição `21bd5da2...`; a divergência do JAR do wrapper e a versão da distribuição precisam ser tratadas como itens distintos.

## Defeito concreto encontrado na CI
O passo `Compile and run all configured verification suites` executava:
`./gradlew --no-daemon clean build --stacktrace 2>&1 | tee ../tx205-build.log`
sem `set -o pipefail`. Em Bash, o status do pipeline pode ser o status de `tee`, mascarando o código de saída de Gradle. Assim, o job poderia continuar mesmo quando o build falhasse. Isso reduz a confiabilidade de qualquer status posterior e precisa ser corrigido antes de confiar na CI.

## Alteração TX203
No workflow `.github/workflows/tx205-forge-build.yml`:
1. Adicionada a branch TX203 ao filtro de push do workflow.
2. O passo de build agora usa `set -euo pipefail` antes de executar Gradle com `tee`, preservando o código de falha do processo Gradle.
3. Nenhuma versão de Java, Forge ou Gradle foi alterada.
4. Nenhuma lógica do mod ou save foi modificada.

Commit da alteração: `0531d7c01e951afec6786d7e7b0b9c96992ed534`.

## Limites da evidência
- A alteração foi gravada no GitHub; ainda requer execução de Actions para validar o comportamento.
- Nenhuma compilação, suíte, JAR, servidor ou cliente foi executado nesta rodada.
- Não há evidência acessível nesta rodada para confirmar as alegadas execuções TX218–TX223 descritas em respostas anteriores. Essas referências não aparecem na busca atual de commits/branches do repositório acessível; portanto, não devem ser tratadas como fatos verificados.
- O relatório TX202 documenta a última evidência de validação de Wrapper: ação oficial concluiu com sucesso ao reconhecer o hash como Wrapper oficial conhecido, mas não executou Gradle/Forge.

## Próximo passo e aceite
Responsável funcional: DEVOPS/FORGE, com CODEX revisando a cadeia de build e SENTINEL observando os resultados.
1. Executar o workflow TX203 em Actions.
2. Confirmar que falha intencional/real de Gradle faz o job falhar apesar do `tee` (sem introduzir falha artificial no build de produto; usar validação isolada do shell se necessário).
3. Depois, resolver separadamente a divergência entre Wrapper JAR (8.8/8.7) e distribuição Gradle 9.8.2 usando artefato oficial e checksum oficial.
4. Só então executar build, suítes, smoke test de servidor e, em etapa distinta, cliente gráfico.

Critério de aceite TX203: workflow executado na branch TX203; código de saída Gradle propagado; logs preservados mesmo em falha; wrapper alinhado e validado antes de qualquer alegação de build aprovado.

## Governança
Trabalho exclusivamente laboratorial. Sem merge em `main`, sem PR de integração, sem saves reais, sem publicação, sem monetização e sem gastos. Texturas permanecem sob controle exclusivo do fundador.
