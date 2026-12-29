# TX210 — Diagnóstico do primeiro smoke test Forge e correção do gate

Data: 2026-12-29
Setores: 09 Infraestrutura (SANDBOX/DEVOPS/TOOLSMITH), 02 Engenharia (FORGE/CODEX), 06 Qualidade (SENTINEL/OMEGA/ARGUS)
Frente: B — runtime Forge 1.20.1 / Java 17
Branch: lab/tx202-wrapper-version-reconciliation-20261229

## Escopo executado
Analisar a execução TX205 Run 9, baixar e inspecionar seu artefato, localizar a causa do resultado FAIL e corrigir o gate de smoke test na branch isolada. Nenhuma alteração em main, nenhum merge, nenhuma publicação, nenhum acesso a saves reais.

## Evidências da execução
- Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52586710835
- Commit testado: e609696f5e7b372922d9d2141b26e9f3928812c3
- Job ID: 162717363294
- Job forge-build: failure no passo 8 (smoke test); compilação/testes, captura de evidências e upload concluíram.
- Artefato: tx205-forge-build-evidence
- Artifact ID: 18173536334
- Tamanho: 1,129,169 bytes
- Digest ZIP: sha256:ebc8b27cfd2c903f5ae2b118c51ec1ddb9bdb397c63400c009a0f4d461d37982
- Arquivo baixado e inspecionado localmente: tx205-forge-build-evidence-run9.zip
- Conteúdo inclui dois JARs, hashes, logs Java, Gradle, build e servidor.

## Diagnóstico técnico do FAIL
O log de runtime prova que o servidor dedicado Forge 1.20.1 / Forge 47.4.32 efetivamente iniciou:
- "Starting minecraft server version 1.20.1"
- "Starting Minecraft server on *:25565"
- "Done (21.302s)! For help, type \"help\""
- "Enabled Gametest Namespaces: [dbuexperimental]"

Portanto, o mod foi descoberto e o servidor atingiu o marcador normal de prontidão. Porém, o job marcou FAIL por dois defeitos no teste automatizado:
1. A expressão regular do marcador Done estava duplamente escapada, não correspondendo à linha real.
2. O servidor permaneceu em execução até o limite de 180 segundos; o script não o encerrou após confirmar prontidão. O runner terminou o processo com exit 137.

Também houve uma mensagem inicial de ausência de server.properties no primeiro boot e avisos de normalização de configuração. O servidor prosseguiu e atingiu Done. Não tratar esses avisos isolados como crash.

## Correção registrada
- Commit: 859a9eb6566466a61338241dc321ce2821641aff
- Arquivo: .github/workflows/tx205-forge-build.yml
- Alterações: substituir regex frágil por busca literal de "Done ("; exigir namespace GameTest exato "[dbuexperimental]"; iniciar o processo em grupo isolado; aguardar readiness com limite; enviar SIGINT ao grupo após sucesso; verificar assinatura de crash; manter log e binários em artifact mesmo em falha.
- Commit URL: https://github.com/heitorvirgilio011-rgb/DBU/commit/859a9eb6566466a61338241dc321ce2821641aff

## Estado de validação
- Build Java 17 / Gradle 9.8.2 / Forge 47.4.32: PASS nas etapas anteriores do Run 9.
- Inicialização dedicada: evidência positiva de readiness no log, mas o job global ficou FAIL devido ao gate e ao timeout.
- Desligamento gracioso: NÃO VALIDADO ainda; depende da execução disparada pela correção.
- Cliente Minecraft: NOT RUN.
- Multiplayer/reconexão: NOT RUN.
- OMEGA e ARGUS: aguardando validação independente; esta análise não substitui auditoria independente.

## Próximo responsável e aceite
FORGE + SANDBOX: confirmar a próxima execução na mesma branch.
SENTINEL: verificar startup markers, shutdown e ausência de crash.
OMEGA: repetir regressão em execução separada.
ARGUS: auditar logs e hashes sem depender desta conclusão.

Aceite do smoke test: nova execução deve terminar com sucesso, conter os dois marcadores, encerrar processo sem timeout/exit 137 e preservar log de runtime no artefato.

Gate 2 continua PENDENTE até a repetição passar e o cliente também ser validado. Nenhuma integração oficial autorizada.
