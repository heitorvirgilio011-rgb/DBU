# TX182 — Plano de alinhamento Gradle/ForgeGradle com evidência pública atual

Data: 2026-12-28
Branch: `lab/tx176-align-wrapper-8.8-20261228`
Escopo: transformar a causa raiz TX181 em uma proposta de correção mínima, sem alterar configuração, scripts, dependências ou código executável nesta rodada.

## Estado do laboratório relido

Arquivos recuperados diretamente da branch:
- `mod/build.gradle`: ForgeGradle dinâmico `[7.0,8)`, Renamer `1.1.8+`, Java Toolchain 17.
- `mod/gradle/wrapper/gradle-wrapper.properties`: Gradle 8.8-bin, SHA-256 da distribuição 8.8.
- `mod/settings.gradle`: Foojay resolver convention 1.0.0.
- `mod/gradle.properties`: Minecraft 1.20.1, Forge 47.4.32, mappings official 1.20.1.

TX181 confirmou por código-fonte oficial que ForgeGradle 7 exige Gradle >= 9.3.0. O intervalo dinâmico atual pode resolver ForgeGradle 7.x; portanto Gradle 8.8 não satisfaz o requisito.

## Pesquisa pública desta rodada — 2026-12-28

1. ForgeGradle downloads oficiais: 7.0.42 é a versão latest, publicada em 2026-12-10.
   https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
2. Código oficial ForgeGradle FG_7.0: MINIMUM_GRADLE = 9.3.0.
   https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/runtime-environment-check/src/main/java/net/minecraftforge/gradle/internal/ForgeGradlePluginEntry.java
3. Gradle release page consultada: 9.3.1 é o patch mais recente da linha 9.3; a página atual também lista Gradle 9.9.4 como release final mais recente em 2026-12-28.
   https://gradle.org/releases/
4. Checksums oficiais:
   - Gradle 9.3.1 bin ZIP: `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`
   - Gradle 9.3.1 Wrapper JAR: `b3a875ddc1f044746e1b1a55f645584505f4a10438c1afea9f15e92a7c42ec13`
   https://gradle.org/release-checksums/
5. Gradle compatibility matrix: Java 17 pode executar Gradle 9.3.1 e suporta toolchains.
   https://docs.gradle.org/current/userguide/compatibility.html
6. Forge 1.20.1 / 47.4.32 é a versão latest e recommended listada, publicada em 2026-12-18.
   https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Proposta técnica para avaliação CODEX/JUSTICE

Candidato conservador: Gradle 9.3.1 (patch mais recente da linha mínima 9.3), JDK 17, ForgeGradle explicitamente fixado em 7.0.42, Forge 47.4.32 e Renamer mantido inicialmente em 1.1.8+ apenas para o primeiro ensaio isolado.

Esta é uma proposta, não uma aprovação de compatibilidade. Antes de editar:
- confirmar se ForgeGradle 7.0.42 e Renamer 1.1.8+ resolvem e configuram com Gradle 9.3.1;
- conferir a compatibilidade do plugin Foojay 1.0.0;
- conferir os scripts gradlew/gradlew.bat e substituir o Wrapper JAR pelo artefato oficial 9.3.1 se a versão do Wrapper for atualizada;
- fixar as versões dos plugins para evitar resolução dinâmica durante o ensaio;
- verificar checksums antes de executar qualquer script.

## Evidência GitHub / CI

- TX181 commit relido: `96b5301a35d1504cd020adf6ed1f4263fa440cde`.
- Consulta de workflow runs para esse commit, evento push: lista vazia.
- Nenhum build ou teste foi executado nesta rodada.

## Matriz de execução

| Item | Estado |
|---|---|
| Inspeção estática dos arquivos | PASS |
| Requisito mínimo ForgeGradle | PASS por fonte oficial |
| Candidato Gradle 9.3.1 e checksums | PASS por fonte oficial |
| Compatibilidade de todos os plugins | PENDENTE |
| Executor JDK 17 | PENDENTE |
| `./gradlew --version` | NOT RUN |
| `./gradlew clean build` | NOT RUN |
| Seis SelfTests / GameTests | NOT RUN |
| Cliente Minecraft / servidor dedicado | NOT RUN |
| JAR e SHA-256 | NÃO EXISTEM |

## Próximos responsáveis e critérios

- CODEX + JUSTICE: parecer de compatibilidade do conjunto de plugins; aceite: versões fixadas e justificadas.
- SANDBOX/DEVOPS: checkout isolado com JDK 17; aceite: `java -version` confirma 17 e diretório de trabalho descartável.
- TOOLSMITH: preparar Wrapper Gradle 9.3.1 e validar Wrapper JAR + distribuição pelos hashes oficiais.
- FORGE: executar `./gradlew --version`, depois `./gradlew clean build`; aceite: saída reproduzível sem erro de resolução/configuração.
- SENTINEL: executar as seis suítes declaradas e GameTests; aceite: todas passam.
- OMEGA: repetir regressão independentemente.
- ARGUS: auditar logs, artefato e SHA-256.

## Restrições

Nenhuma alteração em main, nenhum merge, nenhuma instalação de Minecraft ou save real acessado, nenhuma publicação/monetização e nenhum gasto. Nenhum código DMZ/DBC utilizado. Gate 2 permanece NÃO APROVADO.

## Correção de governança

A estrutura apresentada pelo fundador contém 12 setores listados, totalizando 60 funções (5+6+7+6+5+4+4+3+4+2+6+6 = 58? Revisar contagem antes de fechar). A meta declarada de 14 setores/60 funções não pode ser certificada até ATHENA reconciliar os dois setores ausentes e duas funções faltantes.
