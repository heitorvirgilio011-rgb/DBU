# TX185 — Auditoria da baseline real de compilação

Data: 2026-12-28  
Escopo: reconciliar os arquivos reais das branches TX153/TX155 com as propostas de atualização de Gradle das rodadas anteriores. Auditoria estática via GitHub; nenhum build foi executado nesta rodada.

## 1. Evidências primárias do repositório

### Bootstrap mínimo TX153
Branch: `lab/tx153-forge-bootstrap-20261227`

Arquivos lidos:
- `docs/lab/tx153/projeto/build.gradle`
- `docs/lab/tx153/projeto/gradle.properties`
- `docs/lab/tx153/projeto/gradle/wrapper/gradle-wrapper.properties`
- `docs/lab/tx153/logs/07-build-publico.log`
- `docs/reports/TX153-FORGE-BOOTSTRAP.md`

Constatações:
- Wrapper aponta para Gradle 9.8.2.
- Plugin ForgeGradle está declarado como intervalo dinâmico `[7.0,8)`.
- Renamer está declarado como intervalo dinâmico `1.1.8+`.
- Java toolchain é 17; Minecraft 1.20.1; Forge 47.4.32.
- O log público `07-build-publico.log` registra JVM Temurin 17.0.21.1+2 e `BUILD SUCCESSFUL` em 32 segundos. Isto comprova o build do projeto mínimo público, não o build do mod completo.
- O relatório TX153 separadamente registra build do mod completo, cliente local e GameTests 60/60 no computador do fundador; essas evidências são históricas e não foram reproduzidas independentemente aqui.

### Projeto experimental com fontes TX155
Branch: `lab/tx155-codigo-mod-20261227`

Arquivos lidos:
- `mod/build.gradle`
- `mod/gradle/wrapper/gradle-wrapper.properties`

Constatações:
- O projeto completo também aponta o Wrapper para Gradle 9.8.2.
- Usa a mesma faixa dinâmica ForgeGradle `[7.0,8)` e Renamer `1.1.8+`.
- Java toolchain 17, Minecraft 1.20.1 e Forge 47.4.32.
- O build.gradle registra seis suítes próprias via tarefas JavaExec conectadas a `check`.

## 2. Correção da decisão de toolchain

A TX182/TX183 propôs atualizar para Gradle 9.3.1 e depois 9.9.4 sem primeiro demonstrar uma falha na baseline 9.8.2. A TX184 corretamente determinou reproduzir a baseline antes de introduzir outra variável.

A matriz pública atual consultada nesta rodada informa:
- Gradle 9.9.4 é uma release atual.
- Gradle 9.x exige Java 17 ou superior para executar.
- Forge 1.20.1 lista Forge 47.4.32 como Recommended/Latest.
- ForgeGradle 7.0.42 é a versão latest publicada em 10/12/2026.

Fontes:
- https://docs.gradle.org/current/release-notes.html
- https://docs.gradle.org/current/userguide/compatibility.html
- https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- https://plugins.gradle.org/plugin/net.minecraftforge.gradle

**Decisão:** manter Gradle 9.8.2 como baseline de reprodução. Gradle 9.9.4 é apenas candidato a experimento comparativo posterior. Não atualizar o projeto antes de uma reprodução independente e análise de mudanças de comportamento.

## 3. Risco residual concreto

As declarações dinâmicas `[7.0,8)` e `1.1.8+` não fixam versões reproduzíveis. Antes de piná-las:
1. reproduzir a baseline 9.8.2 com JDK 17;
2. registrar as versões efetivamente resolvidas de ForgeGradle e Renamer no log;
3. repetir o build em checkout limpo sem cache;
4. só então fixar versões exatas em branch separada e comparar os resultados.

Não assumir que Gradle 9.9.4 seja automaticamente mais compatível apenas por ser mais recente.

## 4. Estado de execução desta rodada

| Evidência | Estado |
|---|---|
| Leitura dos arquivos TX153/TX155 no GitHub | PASS |
| Log público do bootstrap mínimo lido | PASS — log histórico |
| Build local nesta rodada | NOT RUN — sem shell/checkout local |
| Build limpo independente do TX155 | BLOCKED — executor JDK17 com checkout não disponível |
| Cliente Forge nesta rodada | NOT RUN |
| Servidor dedicado / dois clientes | NOT RUN |
| Novo JAR / SHA-256 | NÃO PRODUZIDO |
| OMEGA / ARGUS independentes | Aguardando artefatos reproduzidos |

## 5. Próxima tarefa e critérios de aceite

**Setor 09 — Infraestrutura:** SANDBOX/DEVOPS precisam disponibilizar executor gratuito com JDK 17 e checkout da branch `lab/tx155-codigo-mod-20261227`, ou ambiente local equivalente com acesso aos endpoints Maven/Gradle/Minecraft.

**Setor 02 — Engenharia:** FORGE executa, nesta ordem:
```bash
java -version
./gradlew --version
./gradlew clean build --no-daemon --stacktrace
```
Diretório: `mod/`.

Aceite: log integral, código de saída 0, versões efetivamente resolvidas, seis suítes registradas como PASS e SHA-256 do novo JAR. Em seguida, cliente e servidor descartáveis; não usar saves reais.

**Setor 06 — Qualidade:** OMEGA repete a regressão; ARGUS audita separadamente logs, versões e hash. Gate 2 permanece PENDENTE até evidência independente.

## 6. Limites preservados

Nenhum arquivo-fonte de produto ou configuração de build foi alterado. Nenhum Wrapper foi executado. Nenhum JAR novo foi produzido. Sem merge, sem alteração na main, saves, instalação principal ou servidor real; sem publicação, distribuição, monetização ou gastos. Código e arte continuam autorais; nenhuma textura foi criada ou modificada.
