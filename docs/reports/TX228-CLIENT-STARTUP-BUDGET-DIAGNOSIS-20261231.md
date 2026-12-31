# TX228 — Diagnóstico do orçamento de inicialização do cliente gráfico

**Data:** 2026-12-31  
**Frente:** B — laboratório Forge 1.20.1 / Java 17  
**Setores funcionais:** 02 Engenharia; 06 Qualidade; 09 Infraestrutura; 12 Experiência  
**Branch:** `lab/tx228-client-startup-budget-diagnosis-20261231`  
**Base:** TX227, commit `0a59c222be4207053e845ba7c4c3a83570087918`

## Objetivo delimitado

Investigar o motivo verificável da falha de inicialização gráfica do workflow #23, inspecionando o job, o YAML executado e o ZIP de evidências. Não alterar gameplay nem atribuir os testes do run a commits que não foram executados.

## Fonte primária e proveniência

- Workflow: TX205 — Forge 1.20.1 Java 17 build and regression.
- Run #23 / ID `52865412222`: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52865412222
- Head branch: `lab/tx224-gametest-terrain-ci-evidence-20261230`.
- Head SHA executado: `2f889e34635aa6e5f8a8165706d69f6348b27ff8`.
- Conclusão do run: `failure`.
- Job `forge-build`, ID `163657265799`: `failure`.
- Artefato `tx205-forge-build-evidence`, ID `18289326396`, 2.781.651 bytes.
- Digest ZIP publicado pelo GitHub: `sha256:933b79522e0868acf9bceff72ec40861b4faa51c2b14f5cd782728e5d049b2be`.
- O artefato foi baixado e inspecionado nesta rodada; contém build log, GameTest log, servidor, cliente, manifesto e dois JARs.

## Resultado por etapa do run #23

- JDK 17 e validação do Gradle Wrapper: PASS.
- Verificação do checksum/distribution URL Gradle 9.8.2: PASS.
- `clean build` e suites configuradas: PASS.
- Forge GameTests: PASS — marcador literal `61 GAME TESTS COMPLETE` no `tx224-gametest.log`.
- Isolamento de diretórios do cliente: PASS.
- Servidor Forge descartável: PASS (etapa concluída).
- Cliente gráfico TX206: FAIL.
- Coleta de logs, hashes e upload do artefato: PASS.

**Importante:** os 61 GameTests pertencem ao SHA TX224 listado acima, não ao commit TX227 nem a TX226.

## Diagnóstico concreto da falha gráfica

O YAML do commit executado envolve todo o comando Gradle em:

`timeout --signal=TERM --kill-after=10s 90s ./gradlew ... runClient`

O log efetivo do cliente informa:

- `Slime Launcher has finished setting up, took 78500ms`.
- ModLauncher só registra início às `23:58:29`.
- O último registro é `No dependencies to load found. Skipping!` às `23:58:32`.
- Não há `Reloading ResourceManager:` nem `Sound engine started`.
- A busca no log não encontrou `Exception`, `ERROR`, `FATAL`, `OutOfMemory` ou `Caused by`.

O limite de 90 segundos cobre também a preparação do Slime Launcher, que consumiu aproximadamente 78,5 segundos. Assim, sobraram apenas cerca de 11,5 segundos para o Gradle iniciar a JVM do Minecraft; o log mostra apenas cerca de 3 segundos de ModLauncher antes de o registro terminar. Isso explica por que o smoke não alcançou o marcador, mas **não prova que o cliente terminaria de inicializar se recebesse mais tempo**.

A falha observada é, portanto, um timeout do teste de inicialização com orçamento total insuficiente para a preparação + boot, e não um crash confirmado. Causa final do atraso ainda não isolada.

## Correção recomendada para a próxima rodada

1. Separar a fase de preparação do Slime Launcher do orçamento de observação do Minecraft, ou aumentar o limite total para 240–300 segundos em runner frio.
2. Registrar timestamps imediatamente antes/depois da preparação, do início do ModLauncher, do ResourceManager e do áudio.
3. Preservar timeout externo para evitar job infinito.
4. Exigir os marcadores `Reloading ResourceManager:` e `Sound engine started`, além de rejeitar assinaturas fatais.
5. Reexecutar em commit identificado e inspecionar o novo artefato. Não transformar um timeout em PASS sem os marcadores.

## Correção de proveniência do histórico

A consulta da lista de branches confirmou TX227 como última branch Saiyajin antes desta entrega; não havia branch TX228 no repositório no início desta rodada. O commit TX227 `0a59c222...` existe e contém apenas o relatório de auditoria estática. O run #23 não executou TX227: executou TX224 `2f889e34...`. Portanto, não se deve atribuir o resultado do run #23 ao TX227.

## Próximo responsável e aceite

- **FORGE / DEVOPS:** instrumentar e corrigir o orçamento de tempo do smoke.
- **SENTINEL:** manter critérios explícitos dos marcadores.
- **PHOENIX:** investigar apenas se a nova execução revelar erro reproduzível, sem classificar timeout como crash.
- **OMEGA:** repetir GameTests e regressões após alteração.
- **ARGUS:** auditar SHA, artefato e logs separadamente.

**Aceite:** novo run no SHA da correção, build e 61 GameTests verdes, servidor descartável pronto, cliente alcançando ResourceManager e áudio, artefato baixado e hashes conferidos.

## Governança

Somente branch experimental. Nenhum código de gameplay foi alterado nesta rodada. Nenhum merge em `main`, publicação, monetização, gasto, alteração de instalação principal ou saves reais. Nenhum código DMZ/DBC. Texturas permanecem exclusivas do fundador.
