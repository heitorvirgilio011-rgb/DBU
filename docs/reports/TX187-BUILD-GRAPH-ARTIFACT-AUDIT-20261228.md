# TX187 — Auditoria estática do grafo de build e dos artefatos
Data: 2026-12-28
Escopo: Frente B; leitura direta de `mod/build.gradle`, `mod/settings.gradle`, `mod/gradle.properties` e `mod/gradle/wrapper/gradle-wrapper.properties` na branch TX155. Sem execução Gradle nesta rodada.

## 1. Evidências GitHub consultadas
- Branch base: `lab/tx155-codigo-mod-20261227`.
- `mod/build.gradle` blob: `2cbf77758e53459211b263fe91309aa34fc9ba1d`.
- `mod/settings.gradle` blob: `d9f631154470a1a1df1662dd58236cc926def0ee`.
- `mod/gradle.properties` blob: `ec0aebabc7b62b0265fc409e459ffd00c2cee209`.
- `mod/gradle/wrapper/gradle-wrapper.properties` blob: `d4fc8e0f901738d2b60c3bde93d1859c36636cfe`.
- Wrapper JAR blob: `e6441136f3d4ba8a0da8d277868979cfbc8ad796`.
- TX186 foi lida e issue #38 permanece aberta. Nenhuma execução de Actions/build foi presumida.

## 2. Grafo de verificação confirmado estaticamente
O `build.gradle` registra seis tarefas JavaExec e conecta cada uma a `check`:
1. CoreSelfTest
2. CombatSelfTest
3. CustomizationSelfTest
4. FormSelfTest
5. StorySelfTest
6. ProgressionSelfTest

A tarefa `build` do ciclo padrão Gradle depende de `check`; portanto o comando de aceite deve ser `./gradlew clean check build --no-daemon --stacktrace --info`. O resultado de cada suíte precisa ser capturado no log, não inferido apenas pelo sucesso de configuração.

O bloco `test` define `failOnNoDiscoveredTests = false`; isso não substitui as seis suítes JavaExec e não deve ser interpretado como teste aprovado.

## 3. Configuração e riscos encontrados
- `settings.gradle` aplica Foojay resolver convention `1.0.0`.
- `gradle.properties` habilita build cache, execução paralela, configure-on-demand e configuration cache com problemas em modo warn.
- Plugins no `build.gradle` permanecem em intervalos dinâmicos: ForgeGradle `[7.0,8)` e Renamer `1.1.8+`. A versão efetivamente resolvida só pode ser confirmada com resolução de dependências/build real.
- `mod_version` permanece `0.0.28-tx153-bootstrap` na branch TX155. Isso parece metadado herdado do bootstrap; antes de nomear/entregar artefato do alfa, CODEX/STRATEGOS devem aprovar uma versão experimental própria. Não alterar automaticamente nesta rodada.
- A tarefa `jar` atribui classifier `unobfuscated` e exclui classes GameTest; o Renamer registra o artefato remapeado sem classifier. O aceite deve identificar explicitamente qual JAR é destinado ao teste Forge e registrar nome, tamanho e SHA-256 para evitar confundir o JAR unobfuscated com o remapeado.
- A publicação Maven local está declarada no build script, mas não foi executada. Não publicar nem executar tarefas publish.

## 4. Resultado desta rodada
| Item | Estado |
|---|---|
| Leitura de quatro arquivos reais TX155 | PASS |
| Baseline Wrapper 9.8.2 | Confirmada estaticamente |
| Java toolchain 17 | Confirmada estaticamente |
| Seis suítes ligadas a check | Confirmadas estaticamente |
| Resolução efetiva de plugins | NOT RUN |
| Gradle / clean check / build | NOT RUN |
| Testes/GameTests | NOT RUN |
| JAR novo e SHA-256 | NÃO PRODUZIDO |
| Cliente Forge / servidor dedicado | NOT RUN |

## 5. Próxima ação concreta e critério de aceite
SANDBOX/DEVOPS devem fornecer executor isolado gratuito com checkout da branch TX155 e JDK 17. FORGE executa em `mod/`:
```bash
java -version
javac -version
./gradlew --version
./gradlew clean check build --no-daemon --stacktrace --info
```
Capturar versões efetivamente resolvidas de ForgeGradle/Renamer, resultado nominal das seis suítes, exit code, arquivos gerados, tamanho e SHA-256 do JAR remapeado. Depois iniciar cliente em instância descartável; servidor dedicado é evidência separada. OMEGA repete regressões e ARGUS audita logs/artefatos independentemente.

## 6. Responsáveis e limites
- Engenharia: CODEX decide versão experimental do mod e baseline; FORGE executa build.
- Infraestrutura: SANDBOX/DEVOPS fornece executor.
- Qualidade: SENTINEL valida seis suítes; OMEGA repete; ARGUS audita.
- Administração: ATHENA atualiza cobertura e riscos.
- Licenciamento: JUSTICE revisa plugins/dependências antes de distribuir artefatos, sem publicar.

Nenhum código/configuração de produto foi alterado. Nenhuma tarefa Gradle, teste, inicialização cliente/servidor ou save/relog foi executada nesta rodada. Sem merge, main, alteração de saves/instalação principal, publicação, monetização, gastos ou alteração de texturas. Gate 2 permanece PENDENTE.
