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
