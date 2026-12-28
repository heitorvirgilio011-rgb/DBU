# TX167 — Auditoria estática de compatibilidade do bootstrap Forge

Data: 2026-12-27 (BRT)  
Base: TX161 `8f672781097e6362d22326b901189cf695da8131`  
Frente: B — FORGE/DEVOPS/SANDBOX  
Escopo: inspeção somente leitura do projeto experimental `mod/` e do workflow TX161. Nenhum build foi executado.

## Resultado verificável

O bootstrap experimental está presente na branch TX161 e o caminho de trabalho do workflow corresponde à estrutura encontrada:

- `.github/workflows/dbu-experimental-forge-validation.yml` — SHA blob `cf9ab93e86fa7ecf0863a468bcc3738aeef21589`; usa `working-directory: mod`.
- `mod/gradlew` — SHA blob `aeb74cbb43e3931a2455a838345c3f6b8131aaa2`.
- `mod/gradle/wrapper/gradle-wrapper.jar` — SHA blob `e6441136f3d4ba8a0da8d277868979cfbc8ad796`; conteúdo recuperado em Base64.
- `mod/gradle/wrapper/gradle-wrapper.properties` — SHA blob `d4fc8e0f901738d2b60c3bde93d1859c36636cfe`; wrapper aponta para Gradle 9.8.2.
- `mod/settings.gradle` — SHA blob `d9f631154470a1a1df1662dd58236cc926def0ee`; Foojay resolver 1.0.0.
- `mod/build.gradle` — SHA blob `2cbf77758e53459211b263fe91309aa34fc9ba1d`; Java toolchain 17, ForgeGradle `[7.0,8)`, Renamer `1.1.8+`.
- `mod/gradle.properties` — SHA blob `ec0aebabc7b62b0265fc409e459ffd00c2cee209`; Minecraft 1.20.1, Forge 47.4.32, mappings official 1.20.1.
- `mod/src/main/resources/META-INF/mods.toml` — SHA blob `1fb6134745ad6f2aa41b8bb9ad91961de191b8db`; declara Minecraft [1.20.1,1.20.2) e Forge [47.4.0,).

## Compatibilidade estática

1. Gradle 9.8.2 é capaz de executar em Java 17; Java 17 também é selecionado como toolchain do projeto.
2. A documentação oficial do ForgeGradle 7.0 informa requisito mínimo Gradle 9.3.0. O wrapper 9.8.2 satisfaz esse mínimo.
3. A faixa dinâmica `[7.0,8)` não fixa o patch do ForgeGradle. O portal/documentação consultados listam ForgeGradle 7.0.42 como versão atual em 10/12/2026. Para builds reproduzíveis, CODEX/FORGE devem avaliar fixar a versão exata validada ou adotar dependency locking.
4. A versão de Forge está fixada em 47.4.32 no `gradle.properties`, compatível com Minecraft 1.20.1.

Fontes públicas consultadas em 27/12/2026:
- Forge 1.20.1 downloads / 47.4.32 (18/12/2026): https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- ForgeGradle 7.0 release (requisito Gradle 9.3.0): https://forums.minecraftforge.net/topic/159809-forgegradle-70/
- ForgeGradle 7.0.42 (10/12/2026): https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
- Gradle compatibility matrix: https://docs.gradle.org/current/userguide/compatibility.html
- GitHub workflow_dispatch: https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows

## Bloqueio real de execução

O workflow TX161 existe somente na branch experimental. A documentação do GitHub exige que o arquivo exista na branch padrão para o primeiro disparo `workflow_dispatch`. A issue #38 permanece aberta e o fundador ainda não autorizou colocar o workflow na branch padrão. Não foi iniciado runner hospedado, evitando consumo/custo.

## Classificação

- Estrutura e arquivos de bootstrap recuperados: PASS (inspeção GitHub).
- Compatibilidade de versões por documentação: PASS (análise estática).
- Resolução efetiva de plugins/dependências: NOT RUN.
- `./gradlew --version`: NOT RUN.
- `./gradlew clean build`: NOT RUN.
- GameTest server: NOT RUN.
- JAR, cliente Minecraft e servidor dedicado: NOT RUN.

## Próximo passo e aceite

DEVOPS/SANDBOX: obter autorização para um PR restrito contendo apenas o workflow na branch padrão, ou fornecer runner local sem custos com JDK 17 e dependências. Depois FORGE executa o wrapper e build; SENTINEL/OMEGA repetem testes; ARGUS audita logs e artefatos.

Aceite: log completo de versão, resolução ForgeGradle, build bem-sucedido, JAR com SHA-256, GameTest PASS e validação em instância descartável. Não confundir esta auditoria estática com build ou Gate 2 aprovado.

## Segurança e governança

Branch isolada derivada de TX161. Nenhuma alteração em main, nenhum merge, nenhum save real, nenhuma instalação principal, publicação, monetização ou custo. Nenhum código/assets DMZ/DBC utilizados. Texturas continuam exclusivas do fundador.
