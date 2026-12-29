# TX205 — Build Forge Java 17 e regressão automatizada (29/12/2026)

## Escopo da rodada
Criar um pipeline executável e isolado para a próxima validação real do projeto Forge em `mod/`. Não houve execução local do Gradle nesta sessão; por isso, este registro separa configuração criada de resultados ainda não observados.

## Evidências anteriores relidas
- TX204: commit `274bcb844d3e3562cb69794ec60b1f8a9a8ae330`.
- Projeto Gradle em `mod/`; Minecraft 1.20.1; Forge 47.4.32; toolchain Java 17; Gradle 9.8.2.
- `mod/build.gradle` registra seis suítes JavaExec: Core, Combat, Customization, Form, Story e Progression.
- `mod/gradle/wrapper/gradle-wrapper.properties` fixa `gradle-9.8.2-bin.zip` e `distributionSha256Sum=21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`. A soma confere com a página oficial de checksums Gradle consultada em 29/12/2026.
- Wrapper JAR atualmente no DBU: Git blob SHA `e6441136f3d4ba8a0da8d277868979cfbc8ad796`, 43.453 bytes conforme TX204. Esse SHA é identificador de blob Git, não SHA-256 binário.

## Fonte de integridade
A página oficial Gradle Release Checksums lista para 9.8.2:
- ZIP binário: `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`.
- Wrapper JAR: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.

Fonte: https://gradle.org/release-checksums/ (consultada em 29/12/2026).

## Entrega desta rodada
Criado e depois reforçado o workflow `.github/workflows/tx205-forge-build.yml` na branch isolada `lab/tx202-wrapper-version-reconciliation-20261229`.

O pipeline:
1. usa runner Ubuntu e configura Temurin JDK 17;
2. executa Gradle Wrapper Validation;
3. compara explicitamente SHA-256 do `mod/gradle/wrapper/gradle-wrapper.jar` com o valor oficial do Gradle 9.8.2;
4. executa `mod/gradlew --version`;
5. executa `mod/gradlew --no-daemon clean build --stacktrace`, que inclui as seis suítes conectadas a `check`;
6. recolhe logs e SHA-256 dos JARs produzidos em artefato temporário com retenção de sete dias.

Commits:
- Criação do workflow: `97c06e980eb5f1ab48db0fb7775381d4577b9c9a`.
- Inclusão da verificação explícita do Wrapper JAR: `37d77d8e419235acef31d632d9bd56f9066053a4`.

Arquivo: https://github.com/heitorvirgilio011-rgb/DBU/blob/lab/tx202-wrapper-version-reconciliation-20261229/.github/workflows/tx205-forge-build.yml

## Estado de execução
Após a consulta inicial, a execução foi enfileirada pelo GitHub Actions: run ID `52532367332`, run number `2`, job `forge-build` ID `162528840348`, status `queued` (consulta de 29/12/2026). A fila ainda não fornece resultado de execução. Portanto:
- Wrapper JAR SHA-256 no runner: AWAITING CI.
- `gradlew --version`: NOT RUN / AWAITING CI.
- Gradle build: NOT RUN / AWAITING CI.
- seis suítes: NOT RUN / AWAITING CI.
- JAR e checksum: NOT PRODUCED / AWAITING CI.
- inicialização cliente e servidor: NOT RUN.

## Próximo responsável funcional e aceite
- DEVOPS/SANDBOX: observar a execução TX205 e capturar logs.
- PHOENIX + FORGE: se falhar, reproduzir o primeiro erro e preparar correção na branch experimental.
- OMEGA: repetir regressão após correção.
- ARGUS: auditar independentemente logs, checksums e artefato.
- CODEX: decidir compatibilidade de build caso o Gradle/ForgeGradle falhe.

Aceite: Wrapper JAR SHA-256 igual ao checksum oficial; Gradle executando com Java 17; `clean build` verde; seis suítes concluídas; JAR com checksum registrado. Inicialização real do Minecraft permanece um gate separado, a ser executado apenas em instância descartável.

## Governança
Nenhuma alteração em `main`, nenhum merge, nenhuma publicação/release/monetização, nenhum gasto e nenhum acesso a saves reais. Nenhum código DMZ/DBC copiado. Texturas permanecem exclusivas do fundador.
