# TX176 — Alinhamento do Gradle Wrapper 8.8

Data: 2026-12-28
Base: `lab/tx175-wrapper-version-identification-20261228`
Branch: `lab/tx176-align-wrapper-8.8-20261228`

## Objetivo

Eliminar a divergência entre o Wrapper JAR existente e a distribuição declarada, com a alteração mínima e isolada.

## Evidências verificadas antes da alteração

- O SHA-256 do `gradle-wrapper.jar` existente é `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`.
- A tabela oficial do Gradle identifica esse checksum como Wrapper JAR 8.8.
- O arquivo anterior `gradle-wrapper.properties` declarava Gradle 9.8.2.
- O build usa ForgeGradle `[7.0,8)`, Renamer `1.1.8+` e Java Toolchain 17.

Fonte primária: https://gradle.org/release-checksums/
Referência de segurança: https://docs.gradle.org/current/userguide/securing_build_tool.html

## Alteração experimental

A distribuição foi alinhada para Gradle 8.8, preservando o Wrapper JAR já presente e verificado por checksum oficial.

- URL: `https://services.gradle.org/distributions/gradle-8.8-bin.zip`
- SHA-256 da distribuição binária: `a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`
- SHA-256 do Wrapper JAR 8.8: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`

## Limites e segurança

- Alteração somente na branch experimental TX176.
- Nenhum Wrapper foi executado nesta rodada.
- Nenhuma distribuição foi baixada nesta rodada.
- Nenhum build Forge foi executado.
- Compatibilidade efetiva ForgeGradle/Renamer com Gradle 8.8 ainda precisa ser comprovada por build isolado.
- A alteração é uma proposta de alinhamento mínimo, não aprovação do Gate 2.
- Não houve merge, publicação, monetização, alteração em main, saves ou instalação real.

## Próximo responsável e critério de aceite

TOOLSMITH/AEGIS: confirmar novamente os dois checksums e inspecionar scripts do Wrapper.
SANDBOX/DEVOPS: obter executor gratuito e isolado com JDK 17.
FORGE: somente após validação estática, executar `gradlew --version`, depois `clean build`.
SENTINEL/OMEGA: executar suites e regressões.
CODEX: decidir se Gradle 8.8 permanece ou se será necessário atualizar Wrapper JAR e distribuição juntos.

Aceite: hashes correspondentes a Gradle 8.8; execução de versão bem-sucedida com JDK 17; build limpo; testes reproduzíveis; logs e artefato com SHA-256.
