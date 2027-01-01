# TX246 — Diagnóstico da falha de resolução de dependências Forge

Data: 2027-01-01
Branch: lab/tx243-forge-bootstrap-20270101
Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53138916786
Job ID: 164551982271
Commit testado: e754588bdb958a707820db1a8c78552e1a24a900

## Resultado real

A execução terminou com FAILURE. Java 17.0.21 e Gradle 8.8 foram instalados e verificados com sucesso. A tarefa `gradle --no-daemon clean build` falhou durante a configuração/resolução de dependências, antes de compilar o código do mod.

O log completo do job registra:
- `Could not find org.spongepowered:mixin:0.8.5`
- `Could not find net.minecraftforge:fmlcore:1.20.1-47.4.32`
- `fmlloader:1.20.1-47.4.32`
- `fmlearlydisplay:1.20.1-47.4.32`
- `javafmllanguage:1.20.1-47.4.32`
- `lowcodelanguage:1.20.1-47.4.32`
- `mclanguage:1.20.1-47.4.32`
- `net.minecraftforge:srgutils:0.4.15`

O estágio de coleta também falhou corretamente porque `build/libs` não existia e nenhum JAR foi produzido. A listagem de artefatos da run retornou vazia.

## Análise delimitada

O arquivo `build.gradle` declara o plugin ForgeGradle 6.x e a dependência `net.minecraftforge:forge:1.20.1-47.4.32`, mas não contém um bloco explícito `repositories`. O `settings.gradle` contém repositórios somente em `pluginManagement`, que não substituem automaticamente os repositórios de dependências do projeto.

Hipótese principal a validar: configuração incompleta de repositórios para dependências do projeto, incluindo o repositório público do SpongePowered para Mixin. A ausência simultânea de vários módulos Forge também exige confirmar a disponibilidade exata dos artefatos 47.4.32 no Maven Forge; não assumir que adicionar repositórios resolverá tudo.

## Próxima tarefa — TX247

Responsáveis funcionais: CODEX (diagnóstico de build), FORGE/DEVOPS (reprodução), JUSTICE (origem e integridade das dependências), PHOENIX (correção após reprodução).

1. Verificar em fontes oficiais os POMs/artefatos exatos de Forge 1.20.1-47.4.32 e Mixin 0.8.5.
2. Comparar os repositórios do MDK oficial Forge 1.20.1 com o laboratório.
3. Reproduzir em branch isolada a configuração mínima de repositórios (Forge Maven, Maven Central e SpongePowered Maven quando aplicável).
4. Não alterar a versão Forge nem introduzir mirror de terceiros sem evidência e justificativa.
5. Executar build novamente; somente após sucesso verificar JAR, SHA-256 e upload.

Critério de aceite: dependências resolvidas a partir de repositórios públicos oficiais documentados, build bem-sucedido, JAR preservado e checksum verificável. Inicialização de cliente/servidor permanece etapa separada.

## Governança e segurança

Nenhum JAR foi produzido nesta execução. Nenhum teste de jogo ou servidor foi executado. Nenhuma alteração em main, saves reais ou projeto legado. Sem publicação, monetização ou integração oficial. Aguardar validação independente OMEGA/ARGUS depois de uma execução bem-sucedida.
