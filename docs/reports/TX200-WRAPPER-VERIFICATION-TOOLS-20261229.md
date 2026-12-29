# TX200 — Ferramentas de verificacao offline do Gradle Wrapper
Data: 2026-12-29 (BRT)
Base: TX199 commit e1386cf86a5f8ca982435bb5c8deac87490729f3
Escopo: preparar verificacao local do SHA-256 do Wrapper sem executar Gradle, Wrapper ou scripts de build.

## Evidencia consultada
- O GitHub Connector recuperou o arquivo upstream `gradle/wrapper/gradle-wrapper.jar` do repositorio `gradle/gradle`, commit fixo `dcc5ee0ec88270575344e6afd490f96d96f84ab3`.
- O blob Git retornado foi `9fa7f288283f81eec4952784c271abd7e0938dee`, consistente com a evidencia registrada em TX199.
- O arquivo atual do DBU continua com blob Git `e6441136f3d4ba8a0da8d277868979cfbc8ad796`; portanto, os objetos sao diferentes.
- A pagina oficial de checksums lista para Gradle 9.8.2 Wrapper JAR: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.
- A documentacao de seguranca do Gradle instrui validar o Wrapper JAR antes de executar qualquer Wrapper de checkout nao confiavel.

## Entrega
Adicionados dois verificadores locais que:
1. calculam SHA-256 do arquivo existente no checkout;
2. comparam com o valor publicado oficialmente para Gradle 9.8.2;
3. encerram com erro em caso de ausencia, divergencia ou falta da ferramenta de hash;
4. nao executam o Wrapper, Gradle, Forge ou tarefas do projeto.

Arquivos:
- `tools/verify-gradle-wrapper.ps1`
- `tools/verify-gradle-wrapper.sh`

## Limites e resultado
Os verificadores foram registrados, mas nao foram executados nesta rodada. Nao afirmamos que o JAR atual ou o candidato upstream passou na verificacao SHA-256 local. A aquisicao de bytes pelo conector GitHub nao equivale a uma verificacao criptografica independente local.

Status: BLOCKED para executar o build. Nenhuma substituicao do JAR foi feita.

## Proxima acao e criterio de aceite
SANDBOX/AEGIS devem executar um dos verificadores em checkout isolado, com o JAR candidato restaurado a partir do commit upstream fixo. Aceitar somente saida PASS e hash exato. Preservar o JAR atual em checkpoint antes de qualquer substituicao. Depois disso, inspecionar scripts e dependencias; somente entao FORGE pode executar build em JDK 17 e Forge 1.20.1.

## Protecoes
Sem execucao de Wrapper/Gradle/Forge, sem compilacao, sem testes, sem JAR de mod, sem merge, sem alteracao em main, saves ou instalacao principal. Sem publicacao ou monetizacao.
