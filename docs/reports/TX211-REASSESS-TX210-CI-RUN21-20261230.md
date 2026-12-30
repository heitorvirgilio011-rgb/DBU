# TX211 — Reavaliação da falha TX210 / execução CI #21

Data: 2026-12-30
Repositório: heitorvirgilio011-rgb/DBU
Branch: lab/tx210-headless-openal-null-20261230

## Escopo desta rodada
Revisar o último registro TX210, consultar o workflow e os jobs reais do GitHub Actions, e localizar a primeira falha da nova execução. Nenhum código de jogo foi alterado nesta rodada.

## Evidência GitHub
- Run #21: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52770945116
- Run ID: 52770945116
- Job ID: 163335258978
- Conclusão: failure.
- A etapa TX210 de cliente gráfico foi ignorada porque a compilação falhou antes.
- Artefato: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52770945116/artifacts/18248349240
- O artefato tem 174 bytes e não contém os logs completos; não é evidência de cliente iniciado.

## Primeira falha observada
A etapa "Compile and run all configured verification suites" falhou durante a configuração do ForgeGradle/Mavenizer, antes de compilar ou executar o cliente.

Trechos do log do job:
- RuntimeException: Failed to execute task srg2names[official-1.20.1].
- Causa principal observada: java.net.http.HttpTimeoutException: request timed out.
- Falhas suplementares 404 para installertools-1.4.5-fatjar.jar em maven.neoforged.net e libraries.minecraft.net.
- O processo Mavenizer foi iniciado usando /usr/lib/jvm/temurin-25-jdk-amd64/bin/java e terminou com exit value 1.

## Correção de interpretação
A variável ALSOFT_DRIVERS=null está presente no workflow, mas não foi exercitada nesta execução. Como a compilação falhou antes da etapa TX210, não há evidência nova sobre o backend OpenAL nulo. Não declarar a hipótese aprovada ou reprovada.

## Problemas de observabilidade identificados
1. O upload do artefato executou, mas apenas um arquivo de 174 bytes foi incluído; os logs esperados não foram preservados no pacote.
2. O diagnóstico TX221 imprime JAVA_HOME e caminho do java principal, mas não captura a linha de comando/ambiente real do subprocesso Mavenizer. Portanto, não prova por si só a origem da seleção de Java 25.
3. O build falhou antes dos testes de isolamento, servidor e cliente. Esses testes ficam sem resultado nesta execução.

## Próxima ação recomendada
- Reproduzir o fetch do artefato installertools 1.4.5 com URL, status HTTP, tentativas e checksum, sem trocar dependências por versões não verificadas.
- Instrumentar a execução Mavenizer para registrar o executável Java efetivamente invocado (process command line/logs) e sua versão.
- Ajustar o passo de evidências para sempre anexar tx205-build.log e tx210-client-smoke.log mesmo quando existirem falhas; verificar explicitamente tamanho e existência dos arquivos antes do upload.
- Só repetir o teste OpenAL/Xvfb depois de build e smoke do servidor passarem.

## Critérios de aceite
1. Resolução de installertools 1.4.5 demonstrada com URL e checksum compatíveis com a dependência declarada.
2. JVM do subprocesso Mavenizer identificada por evidência direta; Java 17 aplicado ou incompatibilidade explicada.
3. Build e suítes passam.
4. Servidor descartável inicia e encerra normalmente.
5. Cliente Xvfb executa TX210; ResourceManager e backend de áudio são verificados.
6. Logs completos anexados; OMEGA repete a regressão e ARGUS audita separadamente.

## Responsáveis funcionais
FORGE/DEVOPS: instrumentação e resolução da dependência; CODEX: revisar a configuração; PHOENIX: corrigir somente falha reproduzida; SENTINEL: testes; OMEGA: regressão independente; ARGUS: auditoria.

## Guardrails
Somente laboratório isolado. Sem merge em main, publicação, monetização, alteração de saves reais ou modificação de texturas do fundador.
