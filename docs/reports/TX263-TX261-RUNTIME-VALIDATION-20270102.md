# TX263 — Validação de runtime do artefato TX261

Data: 2027-01-02
Escopo: laboratório isolado, branch `lab/tx262-tx261-server-smoke-20270102`. Nenhuma alteração em `main`.

## Resultado

**PASS — servidor dedicado Forge iniciou com o JAR TX261 e carregou a classe principal DBU.**

- Workflow run: [53273254107](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53273254107)
- Job: `tx261-dedicated-server-smoke`, ID `164978633940`
- Job status/conclusion: `completed / success`
- Commit testado no workflow: `709905e3a187de768e1e08025432345a856f79dc`
- Artefato de build de origem: `dbu-forge-1.20.1-tx261`, ID `18450956471`
- Digest do ZIP de origem confirmado no download: `sha256:13d604ccd1675e2dc40507039a1a32f60cef55b8036963f778d152393e8d4bf3`
- Ambiente: Ubuntu 26.04.1, Temurin Java `17.0.21+2`, Forge `1.20.1-47.4.32`.

## Evidências extraídas dos logs do job

- Download do artefato exato TX261 concluído e digest conferido.
- JAR inspecionado: `META-INF/mods.toml`, `com/envisiongames/dbu/DragonBallUltimate.class` e `pack.mcmeta` encontrados.
- Forge: `MinecraftForge v47.4.32 Initialized`.
- Classe principal: `DBU_BOOTSTRAP_LOADED modId=dbu version=0.1.0-alpha`.
- Servidor READY: `Done (30.379s)! For help, type "help"`.
- Encerramento: `Stopping server`, `Saving players`, `Saving worlds` e `All dimensions are saved`.
- Marcador final: `TX262_TX261_ENTRYPOINT_SMOKE=PASS`.

O log prova o carregamento do bootstrap do mod em servidor dedicado. Não prova ainda cliente gráfico, gameplay, persistência específica do DBU, networking de jogadores, missão ou recompensa.

## Artefato de diagnóstico

- Nome: `tx262-tx261-server-smoke-logs`
- ID: `18455487310`
- Digest ZIP: `sha256:b557518ab705fded60def7adf9ba47af6a058a13e05c9d88758655a1ba1a62cc`
- Retenção informada pelo GitHub: até 2027-01-09 08:39:01 UTC.
- [Abrir artefato](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53273254107/artifacts/18455487310)

## Parecer e próximos critérios

- **Frente B / bootstrap Forge:** smoke de servidor dedicado aprovado para TX261.
- **SENTINEL:** evidência automatizada de inicialização, READY e encerramento disponível.
- **OMEGA:** repetição independente ainda não executada; regressão aguardando.
- **ARGUS:** auditoria independente separada ainda não executada; aguardando.
- **Gate 2:** avanço parcial importante, mas não declarar gate completo. Cliente, gameplay, save/reconexão do DBU e ciclo missão/recompensa única continuam pendentes.

Próxima tarefa útil: implementar e testar o primeiro contrato autoral de estado do personagem Saiyajin em laboratório, mantendo autoridade do servidor e sem tocar saves legados; antes disso, realizar repetição OMEGA e auditoria ARGUS deste smoke.

## Governança

Nenhum merge, publicação, monetização ou alteração em `main`. Nenhum save real usado. Nenhum código DMZ/DBC copiado. Texturas permanecem sob responsabilidade exclusiva do fundador.
