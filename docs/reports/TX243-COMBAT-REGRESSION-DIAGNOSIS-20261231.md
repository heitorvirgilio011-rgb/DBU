# TX243 — Diagnóstico da regressão de combate após TX242

Data: 31/12/2026

## Escopo
Rodada delimitada: ler o resultado CI mais recente da branch isolada, identificar a primeira falha funcional após o probe Java 17 e registrar o próximo ponto de correção. Nenhuma alteração em `main`, saves, instalação principal, publicação ou monetização.

## Evidência CI
- Workflow: TX205 — Forge 1.20.1 Java 17 build and regression
- Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53018152709
- Run ID: 53018152709, execução #30, push de 31/12/2026.
- Commit testado: b11ccc7ac20f8961ff94131d7bc7783d63b9cfc3.
- Job: forge-build, ID 164164377642.
- TX242 toolchain probe: PASS. O log confirma Temurin 17.0.21.1 e `TX242_TOOLCHAIN_DISCOVERY_PASS`.
- Gradle alcançou `:compileJava`, `:jar`, `:compileTestJava` e `:renameJar`.
- O build falhou em `:suiteCombatSelfTest`.
- Falha exata: `FAIL [92] defesa apaga fagulha (obtido 3.0, esperado 0.0)`; `CombatSelfTest: 218/219 FAIL`.
- Suite core: 79 verificações aprovadas.
- Suite customization: 1871 verificações, 0 falhas.
- Artefatos JAR presentes no runner, com SHA-256:
  - `d376481e19cd01724c8e71295b68143686bdf708f787fcd4e20febbbd5f7bfe0  dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar`
  - `be178591769ba16fedc2123c63019b15125dae04b412a76340d95415185bbfa3  dbuexperimental-0.0.28-tx153-bootstrap.jar`
  Esses arquivos são artefatos de build de uma execução cujo `build` falhou; não são aprovados para uso/distribuição nem comprovam inicialização de jogo.
- GameTests, smoke do servidor e smoke do cliente foram ignorados após a falha da suíte.

## Diagnóstico de código
- `TechniqueCatalog.FAGULHA_ERRANTE` declara `TechniqueWeakness.DEFESA_FRONTAL`.
- `TechniqueDefinition.damageAgainst(TargetContext)` atualmente retorna dano integral para `DEFESA_FRONTAL`, com comentário de que mitigação pertence a `CombatState`/evento `LivingHurtEvent`.
- O teste unitário chama `FAGULHA_ERRANTE.damageAgainst(new TargetContext(true, false, false))` e espera dano zero.
- `Fighting.onHurt` aplica `CombatState.receive` somente quando a entidade atingida é `ServerPlayer`. A cobertura de defesa frontal em outros tipos de alvo e a coerência do contrato do teste precisam ser verificadas antes de alterar implementação ou expectativa.

Conclusão: a causa imediata do build está identificada como uma asserção de combate divergente (218/219), não falha de Java/toolchain nem evidência de erro de compilação Java. Ainda não está decidido se o contrato correto é zero dano no alvo defendendo, mitigação parcial via guarda, ou se o teste deve passar pela integração Forge. Não mascarar a falha removendo a asserção.

## Próxima tarefa
PHOENIX (correção) com CODEX (dono do módulo de combate):
1. reproduzir isoladamente o caso de defesa frontal;
2. definir o contrato autoral para alvo jogador e não jogador;
3. criar/ajustar testes que cubram ambos os caminhos;
4. corrigir a implementação no laboratório se a regra estiver quebrada;
5. repetir a suíte completa.

OMEGA deve repetir a regressão independentemente e ARGUS auditar os resultados. Até então, Gate 2 continua aberto.

## Segurança
Nenhuma escrita em `main`, nenhum uso de saves reais, nenhuma publicação ou monetização.
## Achado adicional — TX242 probe não prova exclusividade do JDK 17

A leitura do log completo do mesmo job mostra que a saída de `javaToolchains` também listou um Eclipse Temurin JDK 25 provisionado em `/home/runner/.gradle/jdks/eclipse_adoptium-25-amd64-linux.2` (Language Version: 25). Apesar disso, o passo TX242 terminou PASS porque o workflow só procura os padrões `/temurin-25-` e `Java 25`; esses padrões não cobrem a forma real da linha `Language Version: 25`. Portanto, o marcador `TX242_TOOLCHAIN_DISCOVERY_PASS` é um falso positivo para a afirmação de que somente Java 17 está visível.

O build Gradle e o javac executados no run reportam Java 17.0.21.1, então a compilação foi executada sob Java 17; porém a exclusividade da descoberta de toolchains não foi comprovada. Próximo passo DEVOPS/CODEX: endurecer a asserção para validar estruturalmente a saída completa do `javaToolchains` (versão, vendor e caminho) e testar um caso negativo contendo JDK 25 provisionado. Não bloquear a investigação da falha de combate por esse ponto; são dois defeitos distintos.
