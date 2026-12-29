# TX212 — Smoke test Forge aprovado: startup, mod load e shutdown gracioso

Data: 2026-12-29
Frente: B — laboratório Forge 1.20.1 / Java 17
Branch: lab/tx202-wrapper-version-reconciliation-20261229

## Escopo
Validar a correção TX211 do encerramento do servidor descartável. Nenhuma alteração em main, nenhum merge, nenhuma publicação e nenhum acesso a mundos/saves reais.

## Resultado verificável
- Workflow run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52607856861
- Job ID: 162790136058 (forge-build)
- Commit testado: e52487b4b0a252957c366dc105e5ae72840c8b86
- Job status/conclusion: completed / success.
- Todos os 10 passos principais concluídos com sucesso.
- Build: BUILD SUCCESSFUL in 3m 38s.
- Java: Temurin OpenJDK 17.0.21.1.
- Gradle: 9.8.2.
- Forge/Minecraft: 1.20.1-47.4.32 (configuração do projeto).

## Smoke test do servidor dedicado
Log tx205-server-smoke.log:
- 20:36:44Z: Done (24.961s)!
- 20:36:44Z: Enabled Gametest Namespaces: [dbuexperimental]
- 20:36:44Z: Stopping the server e Stopping server.
- O servidor salvou players/worlds/chunks; overworld, End e Nether registrados como salvos.
- 20:36:48Z: All dimensions are saved e BUILD SUCCESSFUL in 52s.
- Não foram encontradas assinaturas server crashed, crash report saved ou fatal exception.
- O job encerrou com sucesso, sem timeout.

Linha final: SERVER_SMOKE_PASS: startup, mod load, console stop, and graceful shutdown confirmed.

## Suítes automatizadas no mesmo build
- CombatSelfTest: 219/219 PASS.
- Núcleo Java 17: 79 verificações PASS (simulação sem Forge).
- FormSelfTest: 59/59 PASS.
- ProgressionSelfTest: 287/287 PASS.
- Story: 17 PASS, 0 FAIL; inclui validação de recompensa única e recusas de save corrompido/futuro.
- Customization: 1.871 verificações, 0 falhas.
- Build global: BUILD SUCCESSFUL.

Observação: suítes automatizadas não equivalem a teste de cliente Minecraft nem a multiplayer real.

## JARs preservados no artefato
- Artefato: tx205-forge-build-evidence.
- ID: 18180479079; tamanho: 1,129,466 bytes.
- Digest ZIP SHA-256: 6a81b3d0dd3d92ce4998fe4cf901e830c0ae8f494f616aee9f2d33bccc115152.
- Expira em: 2027-01-05 20:36:49Z.
- dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar: f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2.
- dbuexperimental-0.0.28-tx153-bootstrap.jar: f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd.
- Inspeção do ZIP confirmou os dois JARs, META-INF/MANIFEST.MF e META-INF/mods.toml em ambos.

## Estado do Gate 2
- Build/compilação: PASS.
- Inicialização de servidor Forge dedicado descartável: PASS.
- Carregamento do namespace DBU/GameTest: PASS.
- Encerramento gracioso e salvamento de dimensões: PASS.
- Teste de cliente Minecraft: NOT RUN.
- Login de cliente: NOT RUN.
- Multiplayer e reconexão: NOT RUN.
- Persistência real do ciclo Saiyajin em servidor: NOT RUN.

Gate 2 não está integralmente aprovado. Foi aprovado somente o subgate de build + servidor dedicado (smoke test).

## Próximas responsabilidades
- OMEGA: regressão independente/repetida em execução distinta; aguardando.
- ARGUS: auditoria separada de logs, hashes e artefato; aguardando.
- SENTINEL: revisar log do cliente quando o teste existir.
- CODEX: revisar contrato de inicialização e prontidão antes da expansão.
- NEXUS/ORACLE/SAGA/VAULT: preparar teste vertical Saiyajin após cliente disponível.

Critério seguinte: instância cliente Forge 1.20.1 isolada inicia com o JAR e confirma carregamento do mod; depois executar login em servidor descartável. Não fazer merge oficial sem parecer técnico e aprovação estratégica explícita do fundador.