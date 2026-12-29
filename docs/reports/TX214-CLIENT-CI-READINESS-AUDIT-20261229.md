# TX214 — Auditoria de prontidão do cliente e lacuna da CI

Data: 2026-12-29
Frente: B — alfa jogável em laboratório isolado
Branch: lab/tx202-wrapper-version-reconciliation-20261229
Estado: AUDITORIA CONCLUÍDA / CLIENTE AINDA NÃO EXECUTADO

## Escopo desta rodada

Inspecionar o contrato TX213 e os arquivos reais de build/CI para determinar se o cliente Forge pode ser executado no laboratório atual, sem iniciar o cliente, sem tocar em saves e sem alterar main.

## Evidência examinada

1. `.github/workflows/tx205-forge-build.yml` (blob SHA `1a94692c48781c9a95fffa036a68338bd3a7a049`):
   - O workflow compila e executa `runServer`.
   - Não contém etapa `runClient`, Xvfb, captura de tela ou marcador de readiness do cliente.
   - O job executa em `ubuntu-latest`, timeout global de 45 minutos.
2. `mod/build.gradle` (blob SHA `2cbf77758e53459211b263fe91309aa34fc9ba1d`):
   - ForgeGradle registra explicitamente `runs.client`.
   - O runClient define namespace GameTest e limite de heap de 2 GiB.
   - Há opções de roteiro automático por propriedade Gradle, mas esta rodada não executou nem validou esses roteiros.
3. TX213 (commit `90651ed869fe4e699c80bc5bb16f1b393c112b2f`):
   - O contrato corretamente exige duas inicializações limpas e logs/hashes.
   - A própria especificação marca cliente, login, multiplayer e reconexão como NÃO EXECUTADOS.
4. TX212 (run `52607856861`):
   - Confirma apenas build + servidor dedicado e encerramento gracioso.

## Diagnóstico

O projeto já declara uma configuração ForgeGradle `runClient`; portanto, não há evidência de que falte uma task de cliente no build.gradle. A lacuna concreta está na automação: o workflow TX205 nunca chama `runClient` e não prepara/inspeciona um display virtual.

Não é correto declarar o cliente bloqueado por ausência de implementação antes de tentar executar a task existente. Também não é correto declarar cliente validado com base no smoke test do servidor.

## Próxima execução técnica proposta

Criar uma etapa de CI isolada, inicialmente experimental, que:
1. prepare display virtual (Xvfb) no runner Linux;
2. execute `./gradlew --no-daemon runClient` com diretório de execução descartável e timeout próprio;
3. capture stdout/stderr, `run/logs/latest.log` e crash reports;
4. detecte explicitamente o carregamento do mod e um marcador inequívoco de tela/menu principal;
5. encerre o cliente por mecanismo controlado; se o mecanismo de encerramento ainda não existir, registrar timeout controlado como resultado inconclusivo, nunca como PASS;
6. publique somente logs de teste como artefato, sem saves reais.

Antes de adicionar a etapa, identificar no código do cliente um marcador seguro de readiness e um mecanismo de saída limpa. Não presumir que `timeout` ou kill do processo equivalem a encerramento normal. A execução inicial deve ser manual/disparada na branch de laboratório, não em main.

## Critérios para TX215

- A task runClient é iniciada no runner gráfico virtual.
- O log confirma registro/carregamento do DBU.
- Existe marcador verificável de cliente pronto (tela principal).
- O processo termina pelo mecanismo documentado, sem crash/timeout.
- Logs e crash reports são arquivados.
- Nenhum diretório de save pessoal é usado.
- O teste é repetido uma segunda vez antes de aceite independente.

## Responsáveis funcionais

- SANDBOX/DEVOPS: preparar Xvfb e isolamento do diretório de execução.
- NEXUS/FRIDAY: localizar ou implementar marcador de readiness e encerramento de teste, sem interface final ou texturas.
- FORGE: integrar a etapa manual de runClient na branch experimental.
- SENTINEL: classificar log e resultado.
- PHOENIX: reproduzir falhas confirmadas.
- OMEGA: repetir após correção.
- ARGUS: auditar artefatos e hashes.
- CODEX: revisar a solução antes de qualquer expansão.
- Fundador: aprovar qualquer integração estratégica.

## Decisão

TX214 entrega diagnóstico concreto: `runClient` já está configurado no build, mas ausente da CI. Próxima tarefa é localizar no código o ponto de readiness/saída controlada e então acrescentar um job de cliente experimental. Nenhum cliente foi iniciado nesta rodada.

Gate 2 permanece ABERTO. TX212 aprova somente build + servidor dedicado. Login/multiplayer, persistência/reconexão e gameplay Saiyajin continuam sem evidência.

## Restrições preservadas

Sem merge em main, publicação, monetização, alteração da instalação principal, acesso a saves reais ou cópia de código DMZ/DBC. Texturas continuam exclusivas do fundador.
