# TX256 — Forge build evidence and runtime boundary (2027-01-01)

## Escopo
Consolidar o resultado real da TX255 e separar build bem-sucedido de validação de runtime. Nenhuma alteração em `main`, instalação do fundador ou saves reais.

## Evidência CI TX255
- Workflow: `.github/workflows/tx255-forge-build.yml`
- Branch: `lab/tx255-forge-ci-preflight-20270101`
- Commit executado: `80b7764eb60dafebfb4be817aa399748e75d8ca6`
- Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53223122636
- Job: `forge-build`, ID `164818319025`, conclusão `success`.
- Ambiente: Eclipse Temurin 17.0.21.1; Gradle 8.1.1.
- Log: `BUILD SUCCESSFUL in 1m 42s`; tarefas `compileJava`, `processResources`, `jar`, `reobfJar` e `build` concluídas.
- Artefato: `dbu-forge-1.20.1-tx255`, ID `18434773234`, ZIP 1,056 bytes, SHA-256 `3995f9b404f8c2e8a2d4528839557a2d14f1ab2c8b1f564498b78c7a42f5c7bf`, expira em 2027-01-09T00:31:40Z.
- Download/artefato: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53223122636/artifacts/18434773234

## Limite da evidência
O build passou, mas o log registra `test NO-SOURCE`. Portanto, este resultado NÃO comprova testes Java de gameplay, inicialização de cliente, inicialização de servidor dedicado, entrada em mundo ou funcionamento de mecânicas. O artefato é um pacote de build experimental, não um alfa jogável validado.

## Estado do projeto inspecionado
- `build.gradle` declara Minecraft 1.20.1, Forge 47.4.32, ForgeGradle [6.0,6.2) e toolchain Java 17.
- Classe de entrada: `src/main/java/com/envisiongames/dbu/DragonBallUltimate.java` (453 bytes).
- Metadados: `src/main/resources/META-INF/mods.toml`.
- Backend independente permanece em `lab/backend`; não está conectado ao mod Forge.
- O TX255 usa Gradle 8.1.1 provisionado pela action, não Gradle Wrapper. A ausência do Wrapper continua pendente de resolução.

## Próximo responsável e critério de aceite
FORGE/DEVOPS: executar smoke test de servidor dedicado em diretório descartável usando o JAR produzido e Forge 1.20.1/47.4.32; capturar log com carregamento do mod e encerramento limpo. SENTINEL verifica evidência; OMEGA repete regressão; ARGUS audita isolamento. Aceite: log de inicialização contendo o mod DBU carregado, servidor pronto e shutdown limpo. Depois disso, testar cliente gráfico separadamente.

## Governança
Branch experimental; sem merge oficial, sem publicação, sem monetização, sem alteração de saves reais. Nenhum código DMZ/DBC utilizado.
