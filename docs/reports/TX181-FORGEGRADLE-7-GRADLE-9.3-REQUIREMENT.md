# TX181 — Requisito mínimo real do ForgeGradle 7

Data: 2026-12-28
Branch: `lab/tx176-align-wrapper-8.8-20261228`
Escopo: confirmar a incompatibilidade apontada na TX180 usando fonte oficial e arquivos atuais do repositório. Nenhum código de build foi alterado nesta rodada.

## Evidência GitHub relida nesta rodada

- `mod/build.gradle`, blob `2cbf77758e53459211b263fe91309aa34fc9ba1d`:
  - ForgeGradle declarado como intervalo dinâmico `[7.0,8)`;
  - Renamer declarado como `1.1.8+`;
  - Java Toolchain 17.
- `mod/gradle/wrapper/gradle-wrapper.properties`, blob `cba8592e333b81f57131b15407d588b80d4cfc48`:
  - Wrapper fixado em Gradle 8.8.

## Confirmação oficial da causa

Em 2026-12-28, a página oficial de downloads do ForgeGradle lista 7.0.42 como versão latest (publicada em 2026-12-10). O código-fonte oficial do ForgeGradle na branch FG_7.0 declara explicitamente MINIMUM_GRADLE = 9.3.0 e lança IllegalStateException quando a versão atual é inferior.

Logo, se o intervalo `[7.0,8)` resolver ForgeGradle 7.x (incluindo a versão latest 7.0.42), Gradle 8.8 não satisfaz o requisito mínimo. A incompatibilidade é confirmada pelo código-fonte oficial; ainda não foi reproduzida por execução do build DBU.

## Fontes públicas consultadas

- ForgeGradle downloads/latest 7.0.42: https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
- Implementação oficial do requisito mínimo (MINIMUM_GRADLE = 9.3.0): https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/runtime-environment-check/src/main/java/net/minecraftforge/gradle/internal/ForgeGradlePluginEntry.java
- Notas ForgeGradle 7: https://forums.minecraftforge.net/topic/159809-forgegradle-70/
- Gradle 9.3.0 release notes: https://docs.gradle.org/9.3.0/release-notes.html
- Matriz oficial Gradle/Java: https://docs.gradle.org/current/userguide/compatibility.html
- Forge 1.20.1 / 47.4.32: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Decisão desta rodada

Não alterar Wrapper, versão do plugin, scripts ou dependências sem execução isolada e parecer CODEX/JUSTICE. A TX180 recomendava não alterar às cegas; esta TX181 confirma que o alinhamento Gradle 8.8 não pode ser considerado apto para ForgeGradle 7.x atual.

Próxima ação:
1. CODEX + JUSTICE selecionam combinação explicitamente compatível.
2. SANDBOX disponibiliza checkout isolado com JDK 17.
3. FORGE valida o Wrapper e a resolução real do plugin.
4. Executar `./gradlew --version` e depois `./gradlew clean build` somente após revisão dos scripts.
5. SENTINEL executa as seis suítes e GameTests; OMEGA repete regressões; ARGUS audita logs e artefato.

Critério de aceite: Gradle >= 9.3.0 quando ForgeGradle 7.x for usado, JDK 17, build reproduzível, seis suítes/GameTests aprovados e JAR com SHA-256 registrado. A compatibilidade do Renamer e dos demais plugins com a combinação escolhida ainda precisa ser testada; não presumir aprovação automática.

## Separação de evidências

- GitHub: arquivos atuais recuperados e hashes de blob registrados.
- Fonte ForgeGradle: requisito mínimo 9.3.0 confirmado no código oficial.
- Execução Gradle local: NOT RUN.
- Java 17 local: NOT VERIFIED.
- Build Forge: NOT RUN.
- Suítes/GameTests: NOT RUN.
- Cliente Minecraft / servidor dedicado: NOT RUN.
- JAR: não produzido.
- CI: nenhuma execução encontrada para o commit TX180.

Sem alteração em main, sem merge, sem saves reais, sem publicação, monetização ou gastos. Gate 2 permanece NÃO APROVADO.
