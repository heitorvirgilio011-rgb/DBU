# TX160 — revisão do toolchain e da lacuna de CI (27/12/2026)

## Escopo
Frente B / setores 02 Engenharia (FORGE/CODEX) e 09 Infraestrutura (SANDBOX/DEVOPS). Revisão documental do ambiente e do caminho de build, sem alterar código de gameplay.

## Fontes consultadas nesta rodada
- Forge oficial — página de downloads Minecraft 1.20.1: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html (consultada em 27/12/2026). Lista 47.4.32 como Latest e Recommended; publicação 18/12/2026.
- Forge oficial — documentação Getting Started 1.20.x: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/ (consultada em 27/12/2026). Requer JDK 17 64-bit.
- Gradle — matriz de compatibilidade: https://docs.gradle.org/current/userguide/compatibility.html (consultada em 27/12/2026). Java 21 é suportado para executar Gradle a partir de 8.5.
- ForgeGradle 7 — overview: https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/docs/Overview.md (consultada em 27/12/2026).

## Inspeção do projeto TX158/TX159
- Wrapper: Gradle 9.8.2 em `mod/gradle/wrapper/gradle-wrapper.properties`.
- `mod/settings.gradle` aplica `org.gradle.toolchains.foojay-resolver-convention` versão 1.0.0.
- `mod/build.gradle` define toolchain Java 17, ForgeGradle `[7.0,8)`, Renamer 1.1.8+ e configuração `gameTestServer`.
- O wrapper está versionado no checkout; Gradle global não é requisito se o wrapper e sua distribuição puderem ser acessados.
- O JDK 21 do executor é compatível como JVM para executar Gradle 9.8.2. O build ainda precisa de toolchain Java 17; Foojay resolver pode provisioná-la automaticamente quando a rede e os repositórios estiverem acessíveis.
- A API GitHub Actions do repositório retornou `total_count: 0` para workflow runs consultados; não há evidência de CI executada para TX158/TX159.

## Diagnóstico real do executor
Em 27/12/2026, este executor apresentou:
- `java -version`: OpenJDK 21.0.12.1.
- `javac -version`: 21.0.12.1.
- `gradle --version`: comando não encontrado.
- `getent hosts github.com`: sem resposta.
- checkout local do DBU: ausente.
- espaço em /tmp: aproximadamente 30 GB livres.

## Correção do diagnóstico anterior
A ausência de JDK 17 instalado não significa, por si só, bloqueio definitivo: o projeto já declara Foojay toolchain resolver. O bloqueio concreto atual é a falta de checkout e de conectividade DNS para baixar a distribuição Gradle, toolchain JDK 17 e dependências Forge/Maven. Java 21 pode executar a versão Gradle do wrapper; não deve ser confundido com a toolchain alvo do mod.

## Decisão
- Build: NOT RUN.
- GameTests Forge: NOT RUN.
- Cliente Minecraft: NOT RUN.
- Servidor dedicado: NOT RUN.
- Nenhum JAR produzido neste executor.
- TX158 continua candidata, aguardando build e GameTest reais.

## Próximo responsável e critério de aceite
- SANDBOX/DEVOPS: restaurar DNS/acesso HTTPS a GitHub, services.gradle.org, Foojay/Adoptium e repositórios Maven/Forge, ou fornecer checkout e caches offline verificados.
- FORGE: executar `cd mod && ./gradlew --version`, `./gradlew build`, `./gradlew runGameTestServer`; guardar logs completos e confirmar Java 17 selecionado pela toolchain.
- SENTINEL/OMEGA: confirmar que o teste `campoObrigatorioAusenteProtegePerfil` foi descoberto e passou, e que as seis suites puras do task `check` passaram.
- ARGUS: auditoria independente do diff e logs.

Aceite: wrapper executado; Java 17 selecionado; build PASS; GameTest novo PASS; regressões PASS; logs reproduzíveis anexados.

## Segurança e governança
Branch documental/laboratorial isolada. Sem merge em main, sem alteração de saves ou instalação principal, sem publicação/monetização. Nenhum código de terceiros foi copiado.
