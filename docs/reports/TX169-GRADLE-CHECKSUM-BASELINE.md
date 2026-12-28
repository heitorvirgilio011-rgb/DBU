# TX169 — Baseline oficial de checksums do Gradle Wrapper

Data: 2026-12-27 (BRT)
Base: TX168 / `lab/tx168-build-supply-chain-hardening-audit-20261227`
Branch: `lab/tx169-gradle-checksum-baseline-20261227`
Frente: B — DEVOPS / SANDBOX / AEGIS / FORGE
Escopo: completar a evidência de integridade do Gradle 9.8.2 sem executar o Wrapper, alterar dependências ou iniciar build.

## Estado recuperado do repositório

Arquivo: `mod/gradle/wrapper/gradle-wrapper.properties`
Blob SHA: `d4fc8e0f901738d2b60c3bde93d1859c36636cfe`
URL: https://github.com/heitorvirgilio011-rgb/DBU/blob/lab/tx167-forge-bootstrap-static-compatibility-audit-20261227/mod/gradle/wrapper/gradle-wrapper.properties

Conteúdo relevante:
- distributionUrl=https\\://services.gradle.org/distributions/gradle-9.8.2-bin.zip
- `distributionSha256Sum` ausente.

Arquivo: `mod/build.gradle`
Blob SHA: `2cbf77758e53459211b263fe91309aa34fc9ba1d`
- ForgeGradle: `[7.0,8)` (faixa dinâmica).
- Forge Renamer: `1.1.8+` (faixa dinâmica).
- Java toolchain declarada: 17.

Arquivo: `mod/gradle.properties`
Blob SHA: `ec0aebabc7b62b0265fc409e459ffd00c2cee209`
- Minecraft 1.20.1.
- Forge 47.4.32.

## Checksums oficiais encontrados

Fonte primária: https://gradle.org/release-checksums/
A página lista, para Gradle 9.8.2:
- Distribuição binária `gradle-9.8.2-bin.zip`: `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`.
- Wrapper JAR da versão 9.8.2: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.

O diretório oficial de distribuições também lista os artefatos `.sha256` e `.asc` para Gradle 9.8.2:
https://services.gradle.org/distributions/

A documentação do Gradle confirma que `distributionSha256Sum` valida o ZIP baixado e que o Wrapper JAR deve ser comparado com o checksum oficial antes de ser executado:
https://docs.gradle.org/current/userguide/securing_build_tool.html

## Limite da verificação nesta rodada

- Os dois valores acima são os valores esperados publicados pelo Gradle.
- Não foi calculado nesta rodada o SHA-256 dos bytes locais de `mod/gradle/wrapper/gradle-wrapper.jar`; portanto, a igualdade do Wrapper JAR do repositório continua **PENDENTE**.
- O ZIP Gradle 9.8.2 não foi baixado nem validado nesta rodada.
- O executor previamente diagnosticado não possui JDK 17 nem checkout local do projeto. Nenhum Wrapper foi executado.
- Não alterei `gradle-wrapper.properties`, `build.gradle`, `settings.gradle` ou `main`.

## Ação técnica recomendada — ainda não aplicada

Depois de validar o Wrapper JAR e preparar um executor isolado com JDK 17 (64-bit):
1. adicionar a propriedade `distributionSha256Sum=21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607` em branch de hardening;
2. comparar o SHA-256 real do Wrapper JAR com `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`;
3. só então executar `./gradlew --version` e `./gradlew clean build`, guardando logs integrais;
4. fixar ForgeGradle/Renamer em commits separados, depois de identificar versões exatas e validar o build.

## Registro de aceite

| Item | Estado |
|---|---|
| URL Gradle 9.8.2 fixada em HTTPS | PASS — inspeção estática |
| SHA-256 oficial do ZIP identificado | PASS — fonte primária |
| SHA-256 oficial do Wrapper JAR identificado | PASS — fonte primária |
| SHA-256 local do Wrapper JAR comparado | PENDING |
| `distributionSha256Sum` aplicado | NOT APPLIED |
| JDK 17 disponível | BLOCKED |
| Wrapper executado | NOT RUN |
| Build/JAR/cliente/servidor | NOT RUN |
| Gate 1 / Gate 2 | PENDING / NOT ELIGIBLE |

Nenhuma integração ao projeto oficial, publicação, monetização, runner hospedado, gasto, alteração de instalação principal ou save real. Nenhum código ou asset de DBC/DMZ utilizado. Texturas permanecem exclusivas do fundador.
