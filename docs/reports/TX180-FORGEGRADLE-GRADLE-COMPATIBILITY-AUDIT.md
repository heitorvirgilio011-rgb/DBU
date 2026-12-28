# TX180 — Auditoria de compatibilidade do Gradle com ForgeGradle

Data: 2026-12-28
Branch: `lab/tx176-align-wrapper-8.8-20261228`
Escopo: auditoria estática da configuração de build; nenhuma execução Gradle nesta rodada.

## Evidência do repositório

Arquivos recuperados diretamente da branch pelo GitHub:

- `mod/build.gradle` (blob SHA `2cbf77758e53459211b263fe91309aa34fc9ba1d`):
  - plugin `net.minecraftforge.gradle` declarado como intervalo dinâmico `[7.0,8)`;
  - plugin `net.minecraftforge.renamer` declarado como `1.1.8+`;
  - Java toolchain configurada para 17;
  - o task `check` depende de seis tarefas JavaExec: CoreSelfTest, CombatSelfTest, CustomizationSelfTest, FormSelfTest, StorySelfTest e ProgressionSelfTest.
- `mod/gradle/wrapper/gradle-wrapper.properties` (blob SHA `cba8592e333b81f57131b15407d588b80d4cfc48`):
  - distribuição fixada em Gradle 8.8 bin;
  - checksum da distribuição binária configurado.
- `mod/gradle.properties` (blob SHA `ec0aebabc7b62b0265fc409e459ffd00c2cee209`):
  - Minecraft 1.20.1;
  - Forge 47.4.32;
  - mappings oficiais 1.20.1;
  - mod id dbuexperimental e versão 0.0.28-tx153-bootstrap.

## Achado prioritário

O Wrapper está fixado em Gradle 8.8, mas o build não fixa uma versão pontual do ForgeGradle: o intervalo `[7.0,8)` permite resolver a versão 7.x mais recente disponível. A página pública do Plugin Portal lista ForgeGradle 7.0.42 como latest, criada em 2026-12-10. As notas públicas do ForgeGradle 7 mencionam requisito Gradle 9.3.0. Portanto, existe risco concreto de incompatibilidade entre o Wrapper 8.8 e a versão 7.x que o intervalo pode resolver.

Este é um diagnóstico de configuração e risco, não uma falha de build reproduzida. Não alterar a versão do Wrapper nem restringir ForgeGradle sem uma execução controlada e decisão de arquitetura.

## Fontes públicas consultadas em 2026-12-28

- ForgeGradle 7.0.42 / latest: https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
- Plugin Portal, versão 7.0.42 criada em 2026-12-10: https://plugins.gradle.org/plugin/net.minecraftforge.gradle
- Notas ForgeGradle 7 (requisito Gradle 9.3.0): https://forums.minecraftforge.net/topic/159809-forgegradle-70/
- Documentação ForgeGradle 7: https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/docs/Overview.md
- Compatibilidade Java/Gradle: https://docs.gradle.org/current/userguide/compatibility.html
- Forge 1.20.1 / 47.4.32: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Separação de evidências

- GitHub: arquivos e blobs acima foram recuperados e inspecionados.
- Gradle local: NOT RUN.
- Java 17 local: NOT VERIFIED nesta rodada.
- Compilação Forge: NOT RUN.
- Seis suítes / GameTests: NOT RUN.
- Cliente Minecraft: NOT RUN.
- Servidor dedicado: NOT RUN.
- JAR experimental: não produzido.

Nenhuma CI foi iniciada. Não foram consumidos minutos de Actions nem acionados gastos.

## Próxima tarefa e aceite

Responsáveis funcionais: CODEX + FORGE + JUSTICE.

1. Confirmar no metadata oficial do plugin qual versão ForgeGradle será resolvida pelo intervalo atual.
2. Escolher uma combinação explícita e compatível de Gradle/ForgeGradle para Minecraft 1.20.1, mantendo Java 17.
3. Somente após inspeção dos scripts e ambiente isolado, executar `./gradlew --version` e `./gradlew clean build`.
4. SENTINEL executa as seis suítes e GameTests; OMEGA repete regressões; ARGUS audita logs e artefatos.

Critério de aceite: versão ForgeGradle efetivamente resolvida identificada, combinação suportada, build reproduzível e artefato JAR com SHA-256 registrado.

Sem alteração em main, sem merge, sem alteração de saves ou instalação principal, sem publicação, monetização ou gastos.

Gate 2 permanece NÃO APROVADO.
