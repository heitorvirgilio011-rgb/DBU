# TX255 — Forge build preflight (2027-01-01)

## Escopo
Criar uma verificação automatizada e isolada para a configuração Forge 1.20.1 / Java 17, sem tocar em `main`, instalação do fundador ou saves reais.

## Leitura do estado anterior
A TX254 registrou que o projeto declara ForgeGradle 6.x, Minecraft 1.20.1, Forge 47.4.32 e toolchain Java 17, mas não contém Gradle Wrapper. A documentação oficial Forge recomenda JDK 17, MDK e compilação com `gradlew build`: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/

## Entrega
Adicionado `.github/workflows/tx255-forge-build.yml` na branch `lab/tx255-forge-ci-preflight-20270101`.
- checkout somente da branch experimental;
- Eclipse Temurin 17;
- Gradle 8.1.1 fixado no workflow;
- execução `gradle --no-daemon build`;
- upload do JAR gerado como artefato temporário com retenção de 7 dias;
- permissões somente de leitura do conteúdo do repositório;
- sem publicação ou release.

## Limitação deliberada
Como o Wrapper e seu JAR binário não existem no repositório, esta rodada usa Gradle 8.1.1 provisionado pela action para obter diagnóstico de build. Isso NÃO resolve a ausência do Wrapper e não substitui a futura padronização com `./gradlew`. A versão fixada deve ser avaliada pela execução real do workflow, não presumida compatível.

## Evidência
Commit do workflow: 6d8bd6c7eeab09dd17326c946e84c6f40ad5316c
Workflow: https://github.com/heitorvirgilio011-rgb/DBU/blob/lab/tx255-forge-ci-preflight-20270101/.github/workflows/tx255-forge-build.yml
Execução: aguardando o evento push/CI; nenhum JAR ou inicialização Minecraft é declarado até o término.

## Próximo responsável e aceite
FORGE/DEVOPS: examinar o resultado do workflow. Aceite mínimo: job verde e JAR experimental presente nos artefatos. Depois, adicionar Wrapper oficial e executar servidor dedicado em diretório descartável. SENTINEL/OMEGA repetem regressões; ARGUS audita permissões e isolamento separadamente.

## Governança
Branch experimental; sem merge oficial, sem publicação, sem monetização, sem alteração de saves. Nenhum código DMZ/DBC utilizado.
