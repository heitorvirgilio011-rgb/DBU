# TX211 — Diagnóstico do timeout após readiness e correção do encerramento via console

Data: 2026-12-29
Frente: B — laboratório Forge 1.20.1 / Java 17
Branch: lab/tx202-wrapper-version-reconciliation-20261229

## Escopo
Investigar o Run 10 após a correção do marcador de readiness. Corrigir somente o encerramento do servidor descartável, mantendo isolamento, sem tocar em main, mundos reais, saves ou publicar artefatos fora do laboratório.

## Evidência do Run 10
- Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52597290971
- Job: forge-build; Job ID: 162753818368
- Commit executado: 859a9eb6566466a61338241dc321ce2821641aff
- Resultado global: FAILURE no passo 8; compilação e suítes concluíram com sucesso.
- O passo 8 registrou SERVER_SMOKE_READY às 19:35:59Z: servidor Forge chegou a Done e registrou o namespace dbuexperimental.
- O passo expirou após 5 minutos às 19:40:22Z. O processo Gradle/servidor não terminou após o SIGINT enviado ao grupo; o runner precisou limpar processos Java órfãos.
- Artefato: tx205-forge-build-evidence, ID 18176208798, 1,129,134 bytes, digest ZIP sha256:b9e8191b688f6f1798699b47e26746218e4afea3296cebce1b2c1d988bb134db.
- JARs produzidos:
  - dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar — sha256 f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2
  - dbuexperimental-0.0.28-tx153-bootstrap.jar — sha256 f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd

## Verificações do build no Run 10
- Java Temurin 17.0.21.1.
- Gradle 9.8.2.
- Forge/Minecraft 1.20.1-47.4.32.
- BUILD SUCCESSFUL.
- CombatSelfTest: 219/219 PASS.
- Core Java 17 self-test: 79 verificações PASS.
- FormSelfTest: 59/59 PASS.
- ProgressionSelfTest: 287/287 PASS.
- Customization self-test: 1,871 verificações, 0 falhas.
- Story self-test: 17 PASS, 0 FAIL.

## Diagnóstico
A correção anterior resolveu a detecção de readiness. O novo defeito está no encerramento: interromper o grupo Gradle não encerrou o processo forkado do runServer. Portanto, não declarar ainda shutdown gracioso validado.

## Correção TX211
Commit: e52487b4b0a252957c366dc105e5ae72840c8b86
Arquivo: .github/workflows/tx205-forge-build.yml

A etapa agora conecta a entrada padrão do runServer a um FIFO nomeado e envia o comando de console `stop` após confirmar os marcadores de readiness e namespace. Aguarda a saída normal do processo e exige o marcador `Stopping server`; mantém a detecção de crash e o upload de evidências.

Commit URL: https://github.com/heitorvirgilio011-rgb/DBU/commit/e52487b4b0a252957c366dc105e5ae72840c8b86

## Estado e critérios
- Build e suítes automatizadas: PASS no Run 10.
- Startup e carregamento do namespace: evidência positiva no Run 10.
- Shutdown gracioso: PENDENTE, aguardando Run após TX211.
- Cliente Minecraft: NOT RUN.
- Multiplayer/reconexão: NOT RUN.
- OMEGA e ARGUS: aguardando repetição/auditoria independentes.

Aceite da próxima execução: job verde; readiness + namespace confirmados; comando stop processado; processo runServer/Gradle termina sem timeout nem exit 137; log contém "Stopping server"; nenhuma assinatura de crash; JARs e logs preservados no artefato.

Próximo responsável: FORGE/SANDBOX na execução disparada por TX211; SENTINEL examina o log; OMEGA repete a regressão em execução distinta; ARGUS audita artefato e hashes. Gate 2 continua PENDENTE até validação de runtime, cliente e reconexão. Nenhuma integração oficial autorizada.
