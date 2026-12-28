# TX179 — Verificação do SHA-256 real do Gradle Wrapper JAR

Data: 2026-12-28
Branch: `lab/tx176-align-wrapper-8.8-20261228`
Base técnica: TX176

## Objetivo

Fechar a lacuna explicitamente deixada pela TX178: calcular o SHA-256 do conteúdo binário efetivamente versionado em `mod/gradle/wrapper/gradle-wrapper.jar`, sem confundir o identificador do blob Git com o hash SHA-256 do arquivo.

## Evidência reproduzida nesta rodada

Arquivo recuperado diretamente da branch pelo GitHub Contents API em codificação Base64 e decodificado antes do cálculo.

- Caminho: `mod/gradle/wrapper/gradle-wrapper.jar`
- Git blob SHA: `e6441136f3d4ba8a0da8d277868979cfbc8ad796` (identificador Git; não é o SHA-256 do conteúdo)
- Tamanho binário decodificado: 43,520 bytes
- SHA-256 calculado do conteúdo: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`
- SHA-256 oficial esperado para Gradle Wrapper JAR 8.8: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`
- Resultado: **MATCH / PASS**.

A mesma branch contém `mod/gradle/wrapper/gradle-wrapper.properties` com:
- `gradle-8.8-bin.zip`
- `distributionSha256Sum=a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`

A fonte oficial do Gradle lista separadamente os hashes da distribuição binária, distribuição completa e Wrapper JAR: https://gradle.org/release-checksums/
A documentação de segurança do Wrapper recomenda verificar ambos os artefatos e inspecionar os scripts antes de executar um checkout: https://docs.gradle.org/current/userguide/securing_build_tool.html

## Compatibilidade de plataforma consultada

A página oficial do Forge para Minecraft 1.20.1 lista 47.4.32 como Recommended/Latest, com data de 2026-12-18:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

Isso confirma a versão publicada pelo fornecedor; não prova que o projeto DBU compila ou inicia com ela.

## Limites

- Hash real do Wrapper JAR: **PASS**.
- Checksum oficial da distribuição Gradle 8.8: **PASS** por comparação do valor versionado com a tabela oficial.
- Execução de `./gradlew --version`: **NOT RUN**.
- Download/validação local da distribuição: **NOT RUN**.
- `clean build`, seis suítes, GameTests: **NOT RUN**.
- Inicialização em cliente/servidor Minecraft: **NOT RUN**.
- JAR do DBU: não produzido.
- CI push consultado para commits TX177/TX178: nenhum workflow run retornado.

## Próximo responsável e critério de aceite

SANDBOX/DEVOPS: fornecer checkout isolado e executor sem custo com JDK 17 de 64 bits.
FORGE: após revisão dos scripts, executar `./gradlew --version` e `./gradlew clean build`.
SENTINEL/OMEGA: executar as suítes e GameTests, repetir regressões.
ARGUS: auditar logs, ambiente, SHA-256 do JAR e evidência de inicialização descartável.

Gate 1/2 permanecem pendentes; este PASS cobre somente a integridade do Wrapper JAR.

Sem alteração em main, sem merge, sem alteração de saves/instalações reais, sem gastos, publicação ou monetização.
