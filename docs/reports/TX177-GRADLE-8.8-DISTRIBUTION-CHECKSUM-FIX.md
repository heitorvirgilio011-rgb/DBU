# TX177 — Correção do checksum da distribuição Gradle 8.8

Data: 2026-12-28
Base: lab/tx176-align-wrapper-8.8-20261228
Escopo: correção isolada de metadados de integridade; nenhuma execução do Wrapper.

## Achado

A TX176 configurou a URL `gradle-8.8-bin.zip`, mas registrou o SHA-256 da distribuição `-all.zip` (`f8b4f477...`). Isso é uma incompatibilidade: o checksum precisa corresponder exatamente ao arquivo indicado por `distributionUrl`.

## Correção aplicada

Em `mod/gradle/wrapper/gradle-wrapper.properties`:
- URL: `https://services.gradle.org/distributions/gradle-8.8-bin.zip`
- SHA-256 correto da distribuição binária: `a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`
- Wrapper JAR Gradle 8.8 identificado: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`

Fonte primária: https://gradle.org/release-checksums/
A página distingue explicitamente checksums de distribuição `-bin`, `-all` e Wrapper JAR.

## Evidência

- Atualização do arquivo feita pela API de conteúdo do GitHub na branch experimental.
- Leitura posterior do arquivo no GitHub confirmou a URL `gradle-8.8-bin.zip` e o checksum binário `a4b415...`.
- O SHA retornado na releitura foi `cba8592e333b81f57131b15407d588b80d4cfc48`.

## Estado dos testes

- Correção de metadados: PASS (write confirmado pelo GitHub).
- Leitura posterior: PASS (conteúdo remoto conferido).
- Download e validação real da distribuição: NOT RUN.
- Execução de `./gradlew --version`: NOT RUN.
- Build Forge: NOT RUN.
- JDK 17: ainda não confirmado neste executor.
- JAR / cliente / servidor: não produzidos/testados.

## Próximo responsável e aceite

AEGIS/TOOLSMITH: conferir independentemente os dois checksums.
SANDBOX/DEVOPS: disponibilizar ambiente isolado com JDK 17.
FORGE: executar `./gradlew --version` somente após inspeção dos scripts; depois executar build limpo.
SENTINEL/OMEGA: validar suites e regressões; ARGUS audita logs e hash do artefato.

Aceite: checksum binário exato, Wrapper JAR compatível, Gradle inicializando sob JDK 17 e build Forge reproduzível. Esta alteração não aprova Gate 2.

Nenhuma alteração em main, saves ou instalação real. Sem merge, publicação, monetização ou gastos.
