# TX199 — Proveniencia do Gradle Wrapper JAR
Data: 2026-12-29 (BRT)
Base: commit TX198 bd51ff1b4c6e10c252f75637a0ea59244ff701b6
Escopo: identificar fonte upstream reproduzivel para o Wrapper Gradle 9.8.2 sem executar o artefato nem alterar o projeto oficial.

## Resultado da investigacao

A auditoria do PR Apache Kafka #23770 (KAFKA-21299), ja merged, documenta uma armadilha relevante: a tag de release do repositorio gradle/gradle pode conter o Wrapper JAR de bootstrap da versao anterior, nao o JAR correspondente ao checksum publicado. O PR fixa o artefato no commit Gradle dcc5ee0ec88270575344e6afd490f96d96f84ab3 e declara que esse arquivo corresponde ao checksum publicado 3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98. O PR foi merged em 22/10/2026.

Referencias:
- https://github.com/apache/kafka/pull/23770
- https://issues.apache.org/jira/browse/KAFKA-21299
- https://services.gradle.org/distributions/
- https://github.com/gradle/gradle/commit/dcc5ee0ec88270575344e6afd490f96d96f84ab3

## Evidencia cruzada no GitHub

- Wrapper JAR atual do DBU, branch lab/tx197-build-script-static-review-20261229: Git blob SHA e6441136f3d4ba8a0da8d277868979cfbc8ad796.
- Wrapper JAR no upstream gradle/gradle, commit dcc5ee0ec88270575344e6afd490f96d96f84ab3: Git blob SHA 9fa7f288283f81eec4952784c271abd7e0938dee.
- Os blobs diferem. Portanto, o arquivo do DBU nao e identico ao artefato upstream fixado pelo PR.
- gradle-wrapper.properties do DBU aponta para gradle-9.8.2-bin.zip e contem distributionSha256Sum 21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607.
- mod/gradlew e mod/gradlew.bat apontam para mod/gradle/wrapper/gradle-wrapper.jar por meio do classpath. A revisao foi estatica; nenhum script foi executado.

## Decisao

Status: BLOCKED para execucao do Wrapper e build.

O commit upstream dcc5ee0... e a fonte candidata correta a obter, mas esta rodada nao transferiu os bytes para o laboratorio nem calculou SHA-256 local do candidato. Nao copiar o JAR ainda. O checksum oficial esperado permanece 3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98, conforme a evidencia do PR e a listagem oficial de checksums.

## Proxima acao e criterio de aceite

Responsaveis: AEGIS + SANDBOX; FORGE somente depois da liberacao.
1. Obter gradle/wrapper/gradle-wrapper.jar do commit upstream dcc5ee0ec88270575344e6afd490f96d96f84ab3.
2. Calcular SHA-256 sobre os bytes transferidos localmente.
3. Aceitar somente igualdade exata com 3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98.
4. Substituir o arquivo somente nesta branch experimental, preservando o arquivo original em checkpoint.
5. Recalcular o hash apos gravacao e inspecionar scripts/configuracoes antes de qualquer execucao.

Apos aceite: executar build em ambiente descartavel com JDK 17, capturar logs, rodar as seis suites e validar inicializacao Forge separadamente.

## Limites desta rodada
- Nenhuma execucao do Wrapper, Gradle, Forge ou jogo.
- Nenhuma compilacao ou teste automatizado.
- Nenhum JAR de mod produzido.
- Nenhuma alteracao em main, saves, instalacao principal ou branches historicas.
- Sem merge, publicacao ou monetizacao.
