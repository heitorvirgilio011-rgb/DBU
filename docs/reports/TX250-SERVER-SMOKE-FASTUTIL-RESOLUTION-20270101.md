# TX250 — Diagnóstico e mitigação do smoke test Forge

Data: 2027-01-01
Branch: `lab/tx243-forge-bootstrap-20270101`
Commit da correção: `800b6f958a95e03a980b3b94a3a16dc8be0d3905`

## Evidência anterior

Workflow TX249:
https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53166736072

Job: `164639375101`
Resultado: `failure`.

O job configurou JDK Temurin 17.0.21 e Gradle 8.8, mas não chegou a inicializar o servidor. O Gradle falhou durante a configuração do projeto ao baixar:

`it.unimi.dsi:fastutil:8.5.9`

Origem tentada:
`https://maven.minecraftforge.net/it/unimi/dsi/fastutil/8.5.9/fastutil-8.5.9.jar`

Erro observado:
`Read timed out`

Logo, isto é evidência de timeout de transporte durante resolução de dependência, não evidência de incompatibilidade de código, nem de falha de inicialização do servidor. O marcador `Done (` não foi alcançado.

## Verificação pública

Maven Central publica o artefato `it.unimi.dsi:fastutil:8.5.9`, licenciado Apache 2.0:
https://central.sonatype.com/artifact/it.unimi.dsi/fastutil/8.5.9

Consulta pública realizada em 2027-01-01. A página confirma coordenadas e licença, mas não prova que o runner conseguiu baixar o JAR durante a execução TX249.

## Correção experimental

No commit `800b6f958a95e03a980b3b94a3a16dc8be0d3905`, o `build.gradle` passou a declarar explicitamente:

1. Maven Central.
2. Forge Maven.

A intenção é permitir que bibliotecas comuns, como fastutil, sejam resolvidas pelo repositório central sem remover Forge Maven, necessário para artefatos Forge.

Não foram alteradas versões de dependências, código do mod, dados de jogo ou arquivos de saves.

## Critérios para a nova execução

- Gradle resolve fastutil sem timeout.
- A tarefa `runServer` prossegue além da configuração.
- O log contém o marcador real `Done (`.
- O processo é encerrado controladamente ou pelo timeout após o marcador, sem confundir encerramento com falha de startup.
- O log é preservado como artefato.

## Estado

- Build de JAR: aprovado em TX248, JAR mínimo de 1.548 bytes, SHA-256 previamente registrado no TX249.
- Smoke test de servidor TX249: falhou antes do startup por timeout ao baixar fastutil.
- Correção Maven Central: registrada; ainda aguardando resultado do novo workflow.
- Cliente: não testado.
- Gameplay, persistência e reconexão: não testados.
- OMEGA e ARGUS: aguardando evidência reproduzível para regressão/auditoria independentes.

## Responsáveis funcionais

- PHOENIX: correção técnica baseada no timeout reproduzido.
- FORGE: build/runtime.
- DEVOPS: pipeline e coleta de log.
- JUSTICE: procedência/licença da dependência.
- SENTINEL: validar marcador e exit status.
- OMEGA: repetir o smoke test após correção.
- ARGUS: auditar evidências.
- CODEX: preservar escopo mínimo do bootstrap.

## Governança

Trabalho exclusivamente em laboratório. `main` não foi alterada. Nenhum save real ou instalação principal foi acessado. Sem merge, publicação ou monetização. Sem código copiado de DMZ/DBC. Texturas permanecem exclusivas do fundador.


## Resultado da repetição — 2027-01-01 17:32 UTC

A repetição foi concluída com sucesso após a inclusão do Maven Central:

- Build TX243 / Run 53173581983: job `build` concluído com `success`; etapa `Build Forge mod` concluída e artefato `tx245-forge-jar-and-evidence` preservado.
- Server smoke TX249 / Run 53173582057: job `server-smoke` concluído com `success`; artefato `tx249-dedicated-server-smoke-log` preservado (118.317 bytes; digest SHA-256 do ZIP: `c09507844e764e1090867525cd38a8f2ffa707f4767a6a3d8bf908c224a4c665`).
- Log extraído do artefato: ModLauncher 10.0.9, Java 17.0.21.1, Minecraft 1.20.1, Forge 47.4.32.
- Evidência de inicialização: `Starting minecraft server version 1.20.1` e `Done (24.618s)! For help, type "help"` às 17:32:55.
- O log contém um aviso/erro de leitura de `server.properties` ausente no diretório descartável (`NoSuchFileException`), mas o servidor prosseguiu, preparou a área de spawn e atingiu o marcador `Done (`. Registrar como configuração de teste a limpar, não como falha fatal de startup.

Links de execução:
- https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53173581983
- https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53173582057

Artefatos:
- https://api.github.com/repos/heitorvirgilio011-rgb/DBU/actions/artifacts/18414787474
- https://api.github.com/repos/heitorvirgilio011-rgb/DBU/actions/artifacts/18415920307

## Estado atualizado

- Resolução da dependência: aprovada na repetição.
- Build experimental: aprovado.
- Inicialização de servidor dedicado Forge em ambiente CI descartável: aprovada pelo marcador `Done (`.
- Cliente gráfico: não testado.
- JAR com gameplay DBU funcional: não demonstrado; o artefato de build é bootstrap e não deve ser confundido com alfa jogável.
- Persistência, missão, recompensa única, reconexão e gameplay: não testados.
- Auditoria independente OMEGA/ARGUS: pendente.

A validação de startup cobre somente o runtime dedicado vazio/experimental. Não autoriza integração à branch oficial, instalação principal, uso de saves reais ou publicação.
