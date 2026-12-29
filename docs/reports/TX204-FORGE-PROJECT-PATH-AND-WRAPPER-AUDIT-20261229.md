# TX204 — Reconciliação de caminhos do projeto Forge e auditoria do Wrapper (29/12/2026)

## Escopo
Uma rodada de inspeção somente leitura na branch `lab/tx202-wrapper-version-reconciliation-20261229`, para identificar o caminho real do projeto experimental e corrigir a interpretação das evidências TX201–TX203. Nenhum Wrapper foi executado e nenhum arquivo binário foi alterado.

## Achado principal: projeto está em `mod/`
O projeto Gradle/Forge está em `mod/`, não na raiz do repositório. Os caminhos corretos são:
- `mod/build.gradle`
- `mod/settings.gradle`
- `mod/gradle.properties`
- `mod/gradlew`
- `mod/gradle/wrapper/gradle-wrapper.properties`
- `mod/gradle/wrapper/gradle-wrapper.jar`
- código-fonte em `mod/src/main` e testes em `mod/src/test`.

A busca anterior por `gradle/wrapper/gradle-wrapper.properties`, `build.gradle` e `settings.gradle` na raiz retornou 404 porque os arquivos estão sob `mod/`. Isso não significa ausência do projeto.

## Configuração Forge confirmada em `mod/gradle.properties`
- Minecraft: `1.20.1`
- Forge: `47.4.32`
- Java toolchain: 17 (declarada em `mod/build.gradle`)
- Gradle distribution: `9.8.2-bin`
- distribution SHA-256 configurado: `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`
- mod id: `dbuexperimental`
- versão experimental declarada: `0.0.28-tx153-bootstrap`

A soma da distribuição Gradle 9.8.2 confere com a fonte oficial Gradle. A soma do Wrapper JAR é um controle separado.

## Wrapper atual: evidência ainda insuficiente
Arquivo atual: `mod/gradle/wrapper/gradle-wrapper.jar`
- Git blob SHA no DBU: `e6441136f3d4ba8a0da8d277868979cfbc8ad796`
- tamanho informado pelo GitHub: 43.453 bytes.
- SHA-256 local/independente: NOT RUN.
- SHA-256 oficial esperado para Wrapper Gradle 9.8.2: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.

TX203 registrou um candidato upstream em outro commit fixado, Git blob SHA `9fa7f288283f81eec4952784c271abd7e0938dee`, tamanho reportado de 49.563 bytes. Esse blob upstream é diferente do blob atualmente armazenado no DBU. O Git blob SHA não é SHA-256 e não prova igualdade de conteúdo. Não substituir o binário até obter o SHA-256 do arquivo e confirmar o resultado por CI.

## Reavaliação das evidências CI
- TX201 (run `52501729288`, job `162425069173`) passou na validação do conjunto de Wrapper(s) presente na revisão executada naquele branch/run.
- TX201 não é evidência suficiente, por si só, de que o arquivo aninhado `mod/gradle/wrapper/gradle-wrapper.jar` nesta branch foi validado.
- Build Gradle, tarefas Forge, seis suítes, JAR e inicialização Minecraft: NOT RUN nesta rodada.

## Inspeção estática do build
`mod/build.gradle` aplica os plugins `java`, `net.minecraftforge.gradle` e `net.minecraftforge.renamer`, define toolchain Java 17, configura client/server/gameTestServer/data e registra seis suítes JavaExec (Core, Combat, Customization, Form, Story e Progression). O script exclui classes GameTest e um NBT experimental do JAR. Isso é inspeção de configuração, não prova de compilação.

## Decisão / próxima tarefa
1. Adicionar um workflow isolado que execute validação do Wrapper explicitamente no checkout desta branch e preserve o caminho `mod/gradle/wrapper/gradle-wrapper.jar`.
2. Se falhar, obter o Wrapper oficial com SHA-256 verificável e substituir somente na branch experimental.
3. Só depois da validação do binário, inspecionar scripts/plugins/dependências e executar `mod/gradlew --version` e `build` em runner JDK 17.
4. Capturar logs, artefatos e checksums; separar build de teste de inicialização cliente/servidor.

## Governança
Sem alterações em `main`, sem merge, sem acesso a saves reais, sem publicação/monetização e sem despesas. Nenhum código de gameplay ou ativo DMZ/DBC foi copiado. Texturas continuam exclusivas do fundador.
