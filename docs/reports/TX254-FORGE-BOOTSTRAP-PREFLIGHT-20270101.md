# TX254 — Forge bootstrap preflight (2027-01-01)

## Escopo
Inspecionar somente a configuração experimental Forge 1.20.1 / Java 17 presente na branch `lab/tx253-durable-reward-store-20270101`. Nenhum arquivo de `main`, instalação do usuário ou save foi alterado.

## Evidências consultadas no GitHub
- `build.gradle` existe (blob SHA: `c914194e62f7924e98cf864a4897281091223d8d`). Configura ForgeGradle `[6.0,6.2)`, Minecraft `1.20.1`, Forge `1.20.1-47.4.32`, Java toolchain 17 e `options.release = 17`.
- `settings.gradle` existe (blob SHA: `94909fd17a5ded1fbd7fcbf9b25716ad9a14dbfe`) e inclui Gradle Plugin Portal e Maven Forge.
- `gradle.properties` existe (blob SHA: `bdfb5c5515e712f33fb56a7e41cf0eb019568403`).
- `src/main/resources/META-INF/mods.toml` existe (blob SHA: `6a38bc1ae19522bca56e6f803861023ddb7928fb`), modId `dbu`, loader `[47,)`.
- `src/main/java/com/envisiongames/dbu/DragonBallUltimate.java` existe (blob SHA: `724463826e3f5e2047ed8ab407ff5c582c60df0a`) e contém apenas bootstrap anotado com `@Mod`; não há gameplay implementado nesse arquivo.
- Não foram encontrados `gradlew`, `gradle/wrapper/gradle-wrapper.properties` nem `lab/forge/build.gradle` nessa branch. Não foi encontrado workflow `.github/workflows/forge-build.yml` nem `.github/workflows/build.yml`.

## Resultado
- PASS — configuração declarativa aponta para Minecraft 1.20.1, Forge 47.4.32 e Java 17.
- PASS — classe mínima de bootstrap e metadados do mod estão presentes.
- BLOCKED — build Forge reproduzível ainda não foi executado: falta Gradle Wrapper no repositório e não há workflow Forge dedicado.
- NOT RUN — inicialização do cliente, servidor dedicado, JAR e teste in-game.
- Separado: TX253 backend standalone teve GitHub Actions run 53210283149, job 164777306662, conclusão SUCCESS; log reporta `TX253 TESTS PASSED: restart, duplicate-after-restart, corruption`. Isso não é build Forge nem prova de inicialização Minecraft.

## Próximo passo e aceite
FORGE/DEVOPS devem adicionar o Gradle Wrapper oficial compatível com o ForgeGradle já declarado, fixar a distribuição Gradle e criar workflow isolado que execute `./gradlew --no-daemon build`. Aceite: CI verde, JAR em `build/libs` identificado como artefato experimental e inicialização posterior em diretório descartável, sem tocar em saves reais. Não integrar à branch oficial sem parecer CODEX e aprovação estratégica do fundador.

## Referência técnica
A documentação Forge 1.20.1 exige JDK 17, descreve o MDK/Gradle e orienta `gradlew build` para compilar; também recomenda testar em servidor dedicado: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/

A documentação de SavedData informa que alterações precisam chamar `setDirty()` e que dados globais entre dimensões devem ser associados ao Overworld: https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/

## Governança
Somente inspeção e documentação na branch de laboratório. Sem merge, publicação, monetização, cópia de código DMZ/DBC ou alteração de saves/instalação principal.
