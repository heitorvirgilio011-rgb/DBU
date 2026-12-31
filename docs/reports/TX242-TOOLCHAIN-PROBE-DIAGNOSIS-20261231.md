# TX242 — Diagnóstico do probe de toolchain

Data: 31/12/2026

## Evidência consultada
- Workflow run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53000708096
- Run ID: 53000708096, tentativa 1, resultado `failure`.
- Commit testado: `9a231da7fe4fe895d54eb63101c36f49c1064828`.
- Job: `forge-build`, ID `164105894159`.
- Passos 1–8 concluíram; passo 9, “TX241 constrain Gradle toolchain discovery to runner JDK 17”, falhou. Build, GameTests, smoke de servidor e cliente foram ignorados.

## Achado estático no workflow
A leitura do arquivo `.github/workflows/tx205-forge-build.yml` na branch TX241 mostra sequências de três barras invertidas antes das quebras de linha nos comandos Gradle do passo TX241 e do build. Em Bash, essa forma pode deixar uma barra literal como argumento e continuar a linha; portanto, o teste de toolchain não isolou de forma confiável a hipótese que pretendia testar.

Isso é uma hipótese de causa do passo 9, não uma confirmação do log interno do comando. O endpoint de logs do job não foi disponibilizado pelo conector nesta rodada; por isso não atribuo a falha ao Gradle, Java ou Forge sem o trecho de stderr.

## Entrega desta rodada
Foi adicionado `mod/scripts/tx242-toolchain-probe.sh`, com continuação de linha Bash simples e argumentos Gradle separados. O script ainda não foi executado pela CI: é uma correção preparada para substituir o bloco frágil no workflow.

## Próximo passo e aceite
DEVOPS/FORGE devem integrar o probe ao workflow TX205 na branch isolada e executar novamente. Aceite: log do `javaToolchains` mostrando somente o JDK 17 esperado, passo TX242 aprovado e, em seguida, build alcançando compilação. Só depois avaliar GameTests e smoke do servidor/cliente.

## Segurança e escopo
Nenhuma alteração em `main`, saves reais, instalação principal, publicação ou monetização. Nenhum JAR foi comprovado nesta rodada.


## Atualização operacional — 31/12/2026, 18:36 UTC

- O probe foi integrado ao workflow TX205 no commit `273e10f5ba654488947bdba9c22a5b5cacf1897d`.
- O bloco de compilação teve suas continuações Bash normalizadas no commit `b11ccc7ac20f8961ff94131d7bc7783d63b9cfc3`, removendo barras duplicadas que poderiam virar argumentos literais.
- A rotina de coleta foi preparada para incluir `tx242-java17-toolchain.log` nos artefatos.
- Consulta de runs associadas ao commit final, evento `push`: nenhum run retornado pelo conector nesta verificação. Portanto, não há execução CI TX242 comprovada, nem resultado de compilação, JAR, GameTests ou smoke de jogo.
- O repositório e os commits foram confirmados; a execução permanece aguardando disparo/visibilidade do GitHub Actions.

### Critério de retomada
Disparar o workflow TX205 por `workflow_dispatch` na branch isolada `lab/tx241-gradle-toolchain-isolation-20261231` (o workflow já declara esse gatilho), ou confirmar a execução de push correspondente. Depois inspecionar o job e os logs; só marcar TX242 PASS se o probe terminar e o build produzir resultado verificável.
