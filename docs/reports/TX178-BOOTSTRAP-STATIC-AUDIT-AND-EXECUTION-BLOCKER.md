# TX178 — Auditoria estática do bootstrap Forge e bloqueio de execução

Data: 2026-12-28
Branch: lab/tx176-align-wrapper-8.8-20261228
Escopo: auditoria somente leitura dos metadados de build e disponibilidade de evidência de CI. Nenhum código de gameplay alterado.

## Resultado da rodada

A configuração versionada declara Minecraft 1.20.1, Forge 47.4.32 e toolchain Java 17. O build.gradle usa ForgeGradle [7.0,8), Renamer 1.1.8+ e toolchain Java 17. O Wrapper configurado aponta para Gradle 8.8 binário com o checksum correspondente já corrigido na TX177.

Arquivos lidos diretamente da branch:
- mod/gradle/wrapper/gradle-wrapper.properties — blob SHA: cba8592e333b81f57131b15407d588b80d4cfc48
- mod/gradle.properties — blob SHA: ec0aebabc7b62b0265fc409e459ffd00c2cee209
- mod/settings.gradle — blob SHA: d9f631154470a1a1df1662dd58236cc926def0ee
- mod/build.gradle — blob SHA: 2cbf77758e53459211b263fe91309aa34fc9ba1d
- mod/gradlew — blob SHA: aeb74cbb43e3931a2455a838345c3f6b8131aaa2
- mod/gradlew.bat — blob SHA: 6689b85beecde676054c39c2408085f41e6be6dc
- mod/gradle/wrapper/gradle-wrapper.jar — objeto presente na branch; blob SHA Git: e6441136f3d4ba8a0da8d277868979cfbc8ad796

A presença do Wrapper JAR foi confirmada por leitura do arquivo no GitHub. O SHA acima é o identificador do blob Git, não um SHA-256 do conteúdo.

## Verificações

- Configuração MC/Forge: PASS (valores coerentes nos gradle.properties).
- Toolchain declarada Java 17: PASS (configuração estática em build.gradle).
- Wrapper URL e checksum binário: PASS (leitura posterior confirma Gradle 8.8 -bin e SHA-256 a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612).
- Wrapper JAR presente: PASS (arquivo localizado na branch).
- Execução local do projeto: NOT RUN. O executor disponível não tem checkout do repositório; o único Java instalado observado é OpenJDK 21.0.12.1. Não foi identificado JDK 17 neste executor.
- GitHub Actions push para o commit TX177 d0624dffd6c730d1d551a9a474ec73a451dc25d8: nenhum workflow run retornado.
- Gradle --version, clean build, GameTests, client e servidor: NOT RUN.
- JAR: não produzido.
- Inicialização em instância Minecraft: não testada.

## Bloqueio e retomada

Bloqueio concreto: falta um executor com checkout do projeto e JDK 17. Não tratar Java 21 como substituto para o aceite de Java 17, nem declarar build aprovado.

Passos para retomar:
1. Disponibilizar checkout limpo desta branch em SANDBOX/DEVOPS.
2. Instalar/selecionar JDK 17 de 64 bits e registrar java -version e JAVA_HOME.
3. Conferir o SHA-256 real do Wrapper JAR contra a fonte oficial do Gradle (não confundir com blob SHA do Git).
4. Executar ./gradlew --version.
5. Executar ./gradlew clean build e guardar stdout/stderr e código de saída.
6. Executar as seis suites declaradas no build e GameTests; repetir em regressão.
7. ARGUS audita logs, JAR e hashes; somente então considerar inicialização em instância descartável.

## Responsáveis funcionais e aceite

SANDBOX/DEVOPS: preparar executor JDK 17 com checkout isolado.
AEGIS/TOOLSMITH: validar independentemente o Wrapper JAR e os checksums.
FORGE: executar Gradle e build.
SENTINEL: testar suites/GameTests.
OMEGA: repetir regressão.
ARGUS: auditar evidências.

Aceite: JDK 17 confirmado, Wrapper executado, build limpo reproduzível, testes aprovados, JAR com hash e inicialização real em instância descartável. Gate 2 permanece NÃO APROVADO até o conjunto de evidências.

Nenhuma alteração em main, saves ou instalação real. Sem merge, publicação, monetização ou gastos.
