# TX162 — auditoria de acionabilidade do workflow Forge (27/12/2026)

## Escopo
Auditoria do workflow adicionado na TX161, sem iniciar runner hospedado e sem alterar a branch padrão.

## Evidência GitHub
- Branch TX161: `lab/tx161-manual-forge-ci-validation-20261227`
- Commit TX161: `8f672781097e6362d22326b901189cf695da8131`
- Workflow: `.github/workflows/dbu-experimental-forge-validation.yml`
- API Actions runs consultada nesta rodada: `total_count = 0`, `workflow_runs = []`.
- Branch TX161 consultada: HEAD confirma o commit acima.
- Nenhuma execução, job, log ou artefato de CI existe para este pipeline até a consulta.

## Defeito operacional identificado
O workflow declara somente `workflow_dispatch`, mas o arquivo foi adicionado apenas à branch experimental TX161. A documentação oficial do GitHub informa que o evento `workflow_dispatch` só recebe eventos quando o arquivo do workflow existe na branch padrão. Assim, o botão "Run workflow" não estará disponível para esse workflow enquanto ele não existir na branch padrão (ou até que uma execução prévia habilite dispatch por API/CLI para outras refs).

Fontes oficiais consultadas em 27/12/2026:
- https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows
- https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/trigger-a-workflow

## Decisão segura
Não copiar o workflow para `main` e não fazer merge: isso violaria o limite de integração sem parecer e aprovação estratégica do fundador. Não tentar contornar a limitação com execução hospedada, pois a política operacional atual é sem gastos/consumo não aprovado.

## Resultado
- Auditoria de branch/commit: PASS.
- Consulta de execuções: PASS — zero execuções encontradas.
- Acionabilidade manual da TX161 a partir da branch isolada: BLOQUEADA pela regra do GitHub enquanto o arquivo não existir na branch padrão.
- Build Forge / GameTests / jogo / servidor: NOT RUN.
- Nenhuma evidência de compilação foi produzida.

## Próximo responsável e critério de aceite
- Fundador: decidir se autoriza colocar somente o workflow de CI (sem código do mod) na branch padrão, após revisar o diff, ou se prefere rodar localmente.
- FORGE/DEVOPS: após autorização e disparo controlado, guardar run ID, commit testado, logs de `clean build` e `runGameTestServer`.
- SENTINEL/OMEGA: confirmar explicitamente o GameTest TX158 e todas as regressões.
- ARGUS: auditar o run e os logs independentemente.
- Aceite do Gate de validação: build PASS, GameTest TX158 PASS, seis suítes Java PASS, run associado ao commit correto.

## Segurança e limites
Nenhuma alteração em `main`, merge, release, publicação, monetização, instalação principal ou save real. Sem consumo de runner hospedado. TX161 permanece experimental.
