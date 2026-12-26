# DBU TX121 — Frente B: preflight Forge e rastreabilidade do TX120
Data: 2026-12-26 (America/Sao_Paulo)

## Escopo executado
Rodada delimitada: auditar o último checkpoint TX120, verificar o ambiente de execução disponível, reproduzir os testes da referência Java e preparar a próxima tentativa de bootstrap Forge 1.20.1. Nenhuma alteração em main, instalação do Minecraft ou saves.

## Evidências verificadas nesta rodada
- Branch de origem consultada: `lab/tx120-java-profile-store-20261225`, commit `1002fbe4fb3e84ac0000590c6aa9a6b9def1ea2d`.
- O registro TX120 no GitHub documentava o experimento, mas o código-fonte não estava versionado na branch. O pacote local TX120 foi encontrado e o SHA-256 conferido: `a147c9dd009e7d505e9677d44d4b557f0de0063914bcbd967dfc9e1fc54b5a2b`.
- Para corrigir a lacuna de rastreabilidade, o código, os testes e os logs TX120 foram adicionados nesta branch em `lab/tx120-java-reference/`.
- Recompilação independente nesta rodada: `javac --release 17 -Xlint:all`; execução: `java -cp ... dbu.lab.persistence.ProfileStoreTest`; resultado **8/8 PASS**.
- `javap -verbose` confirmou bytecode major version **61** (Java 17).
- Ambiente deste executor: OpenJDK/Javac **21.0.12.1**; comando `gradle` ausente; JDK 17 ausente; MDK Forge não está presente no filesystem local.
- Nenhuma compilação Forge, geração de JAR de mod, inicialização Minecraft, teste de mundo, cliente, servidor ou multiplayer foi executado.

## Pesquisa técnica pública
- Forge 1.20.1 Latest/Recommended **47.4.32**, publicado em **2026-12-18**; MDK SHA-1 publicado: `bddc4cafd9e0d28d504e59a77e2eb092d7516502`.
  Fonte: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Matriz Gradle atual consultada: Gradle pode executar com JVM 17–27; Java 17 suportado para executar Gradle desde Gradle 7.3. A seleção explícita de toolchain é recomendada para builds reproduzíveis.
  Fonte: https://docs.gradle.org/current/userguide/compatibility.html
  Fonte: https://docs.gradle.org/current/userguide/toolchains.html
- Forge informa Java 17 para Minecraft 1.18–1.20.4.
  Fonte: https://github.com/MinecraftForge/MinecraftForge

## Bloqueio e condição para retomar
Bloqueio real: este executor só dispõe de JDK 21 e não possui Gradle instalado nem MDK Forge baixado. O build Forge solicitado não pode ser alegado nesta rodada.
Retomar quando um ambiente isolado possuir JDK 17, distribuição MDK 1.20.1-47.4.32 validada pelo hash oficial e wrapper Gradle do MDK. Executar `./gradlew --version`, `./gradlew build`, registrar log integral, hash do JAR e iniciar uma instância descartável com Forge correspondente. O primeiro JAR só será aceito após build bem-sucedido; inicialização e testes de jogo permanecem critérios separados.

## Próximos responsáveis e aceite
- DEVOPS/FORGE: obter ambiente JDK 17 + MDK validado; aceite: versões e hashes registrados e build reproduzível.
- SANDBOX: manter diretório/instância descartáveis; aceite: nenhuma referência a saves reais.
- CODEX: definir o bootstrap mínimo e contratos comuns; aceite: modid/namespace, módulos e dependências explícitos.
- SENTINEL: automatizar build e smoke test; aceite: logs de build e inicialização.
- PHOENIX: criar casos de falha para persistência TX120; OMEGA/ARGUS aguardam evidência independente.

## Decisão
Frente B priorizada, mas bloqueada por ambiente. TX120 é referência Java isolada, não integração Forge. Gate 2 permanece PENDING. Nenhum merge, publicação ou monetização.