# TX229 — Correção do orçamento do smoke gráfico Forge

**Data:** 2026-12-31  
**Frente:** B — laboratório Forge 1.20.1 / Java 17  
**Setores funcionais:** Engenharia (FORGE), Infraestrutura (DEVOPS), Qualidade (SENTINEL/ARGUS/OMEGA)  
**Branch:** `lab/tx229-client-smoke-budget-fix-20261231`  
**Base:** TX224, `2f889e34635aa6e5f8a8165706d69f6348b27ff8`

## Objetivo delimitado

Corrigir a janela de observação do cliente gráfico no workflow TX205 sem alterar código de gameplay, saves, texturas ou a branch oficial.

## Evidência primária revalidada

Run #23: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52865412222  
Job `forge-build`: `163657265799`  
Head SHA executado: `2f889e34635aa6e5f8a8165706d69f6348b27ff8`.

O log bruto do job foi consultado diretamente nesta rodada. A etapa TX206 executa:

```bash
timeout --signal=TERM --kill-after=10s 90s ./gradlew --no-daemon runClient ...
```

O mesmo log registra `Slime Launcher has finished setting up, took 78500ms`, seguido de ModLauncher, Java 17.0.21.1 e OpenGL 4.6/llvmpipe. O marcador `Reloading ResourceManager:` não aparece e a etapa termina como falha.

Isso confirma que a janela anterior era inadequada para runner frio: o setup do launcher consome aproximadamente 78,5 dos 90 segundos disponíveis. Não prova, por si só, que o cliente concluiria o boot com mais tempo; não há evidência de crash fatal no trecho examinado.

## Alteração aplicada

Arquivo: `.github/workflows/tx205-forge-build.yml`.

- Timeout interno do cliente ampliado de 90 para 300 segundos.
- Margem de encerramento forçado ampliada de 10 para 15 segundos.
- Timeout máximo do step permanece em 6 minutos, mantendo limite externo.
- Branch TX229 adicionada explicitamente aos gatilhos de push do workflow.

Os critérios de aprovação foram preservados: o smoke continua exigindo `Reloading ResourceManager:` e `Sound engine started`, e falha se detectar assinaturas fatais. A ampliação de tempo não transforma automaticamente timeout em PASS.

## Validação desta rodada

- Releitura do YAML antes da edição: PASS.
- Verificação do trecho-alvo antes de substituir: PASS.
- Criação de branch isolada: PASS.
- Atualização do workflow e habilitação do gatilho da branch: PASS.
- Execução do novo workflow: **aguardando evidência do GitHub Actions** nesta gravação.
- Inicialização gráfica real: **não comprovada ainda**.
- GameTests, build e servidor: devem ser repetidos pelo novo run; os 61 testes do run anterior pertencem ao SHA TX224, não a TX229.

## Próximo responsável e critério de aceite

- FORGE/DEVOPS: inspecionar a execução disparada pela branch TX229.
- SENTINEL: conferir os marcadores de ResourceManager e áudio.
- OMEGA: comparar regressão e GameTests do novo SHA.
- ARGUS: verificar SHA, job, logs e artefato de forma independente.
- PHOENIX: atuar apenas se surgir falha reproduzível, não presumir bug de gameplay a partir de timeout.

**Aceite:** run no SHA TX229 com build, GameTests e servidor aprovados; cliente alcança ResourceManager e áudio; artefato e hashes disponíveis. Se falhar, classificar pelo log e não aumentar timeout indefinidamente.

## Governança

Somente laboratório isolado. Nenhum merge em `main`, release, publicação, monetização, custo, uso de save real ou alteração da instalação principal. Nenhum código DMZ/DBC. Texturas permanecem exclusivas do fundador.
