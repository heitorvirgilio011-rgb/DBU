# TX186 — Reconciliação da fonte de verdade e bloqueio de execução
Data: 2026-12-28
Escopo: Frente B; ler TX185, issue #38, branch TX155 e fontes públicas atuais. Sem execução de Gradle nesta rodada.

## 1. Leitura do último registro e fonte de verdade
- TX185 foi relida na branch lab/tx185-toolchain-baseline-audit-20261228.
- Issue #38 foi lida, incluindo o handoff original e comentários até TX185.
- Branch lab/tx155-codigo-mod-20261227: lidos mod/build.gradle e mod/gradle/wrapper/gradle-wrapper.properties.
- A tentativa de ler build.gradle na raiz da branch TX155 retornou 404; o caminho real é mod/build.gradle. Isso foi corrigido antes da conclusão.
- A branch TX155 realmente configura Gradle 9.8.2 no Wrapper, ForgeGradle [7.0,8), Renamer 1.1.8+, Java toolchain 17, Minecraft 1.20.1 e Forge 47.4.32.
- O projeto declara seis suítes JavaExec ligadas a check: CoreSelfTest, CombatSelfTest, CustomizationSelfTest, FormSelfTest, StorySelfTest e ProgressionSelfTest.

## 2. Reconciliação de branches — correção importante
As rodadas TX176/TX179 pertencem à branch lab/tx176-align-wrapper-8.8-20261228 e alinharam/verificaram um Wrapper 8.8 nessa branch. Isso não prova que a branch TX155 use o mesmo Wrapper JAR. A branch TX155 tem seu próprio gradle-wrapper.properties apontando para Gradle 9.8.2. Não misturar os artefatos e hashes das duas branches.
A TX185 já apontava para essa distinção. TX186 a torna explícita para impedir novas conclusões incorretas sobre o projeto completo.

## 3. Compatibilidade pública atual
- Forge oficial lista 1.20.1-47.4.32 como Recommended e Latest; página consultada em 28/12/2026: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- ForgeGradle 7.0.42 aparece como latest, publicado em 10/12/2026: https://plugins.gradle.org/plugin/net.minecraftforge.gradle
- A documentação/código oficial do ForgeGradle 7 estabelece mínimo Gradle 9.3.0: https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/runtime-environment-check/src/main/java/net/minecraftforge/gradle/internal/ForgeGradlePluginEntry.java
- Gradle 9.8.2 atende ao requisito mínimo 9.3.0. A matriz oficial confirma Java 17 suportado para executar Gradle 9.8.2: https://docs.gradle.org/current/userguide/compatibility.html
- Portanto, a baseline TX155 (Gradle 9.8.2 + JDK 17) não está bloqueada pelo requisito mínimo do ForgeGradle 7. Não há fundamento para trocar para 9.9.4 antes da reprodução.
- Os intervalos dinâmicos [7.0,8) e 1.1.8+ permanecem risco de reprodutibilidade; a versão realmente resolvida ainda precisa ser capturada num build com --info/--stacktrace ou relatório de dependências.

## 4. Resultado desta rodada
| Item | Estado |
|---|---|
| TX185 e issue #38 lidas | PASS |
| build.gradle TX155 lido | PASS |
| Wrapper properties TX155 lido | PASS |
| Fontes oficiais atuais consultadas | PASS |
| Compatibilidade mínima Gradle/ForgeGradle | PASS estático (9.8.2 >= 9.3.0) |
| Gradle executado | NOT RUN |
| Build TX155 reproduzido | BLOCKED — este conector lê/escreve GitHub, não oferece shell/checkout local |
| JAR novo / SHA-256 | NÃO PRODUZIDO |
| Cliente/servidor Minecraft | NOT RUN |

## 5. Próximo passo concreto
Não atualizar wrapper nem mexer em build.gradle. Solicitar/usar executor gratuito externo já autorizado pelo fundador (máquina local do fundador ou ambiente de desenvolvimento com JDK 17 e checkout TX155). Executar dentro de mod/:
```bash
java -version
./gradlew --version
./gradlew clean check build --no-daemon --stacktrace --info
```
Capturar versão efetivamente resolvida de ForgeGradle e Renamer, seis suítes, código de saída, caminho/tamanho/SHA-256 do JAR. Em seguida inicializar cliente descartável; servidor dedicado e dois clientes continuam etapa separada. O conector GitHub desta execução não é executor de build.

## 6. Responsabilidades e aceite
- Engenharia / FORGE + CODEX: reproduzir baseline sem atualizar dependências.
- Infraestrutura / SANDBOX + DEVOPS: fornecer executor JDK 17 e checkout.
- Qualidade / SENTINEL: conferir seis suítes.
- Qualidade / OMEGA: regressão independente após artefato.
- Qualidade / ARGUS: auditar log, versões e SHA-256 separadamente.
Aceite: build real independente com exit code 0, seis suítes PASS, JAR e SHA-256; depois log de inicialização Forge em instância descartável. Gate 2 continua PENDENTE.

## 7. Limites
Nenhum arquivo de produto ou configuração foi alterado. Nenhum Wrapper/build foi executado nesta rodada. Sem JAR novo, sem teste in-game/servidor, sem merge, sem main, sem alteração de saves/instalação principal, sem publicação, sem monetização e sem gastos. Texturas permanecem exclusivas do fundador.
