# TX260 — Validação do smoke test de servidor dedicado

Data: 2027-01-02
Escopo: laboratório isolado; validação da correção TX258. Nenhuma alteração em main.

## Evidência GitHub Actions

- Repositório: https://github.com/heitorvirgilio011-rgb/DBU
- Branch: lab/tx258-smoke-shutdown-fix-20270102
- Commit da correção executada: ecfed7bd3235f88cf32955ef53811a40162d0608
- Workflow run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53248451942
- Run ID: 53248451942
- Job ID: 164899922824
- Resultado: completed / success.

## Testes observados nos logs

- Java Temurin 17.0.21.
- Artefato JAR TX255 baixado e colocado em smoke-server/mods/dbu.jar.
- Forge 1.20.1-47.4.32 inicializado.
- Servidor dedicado Minecraft 1.20.1 alcançou READY: Done (21.478s).
- Comando stop enviado.
- Logs confirmam Stopping server, Saving players, Saving worlds e All dimensions are saved.
- Processo recolhido; job terminou success.
- Artefato tx258-server-smoke-logs.zip preservado por 7 dias.
- SHA256 do ZIP: 003d7ce263fb243208f867fb8455564c96cc17e177eb17c47e07f8113496d8fb.

## Limites e alertas

- O JAR DBU foi staged no diretório mods, mas os logs examinados não apresentam marcador inequívoco de inicialização da classe principal DBU.
- Forge registrou Missing metadata in pack mod:dbu e Missing data pack mod:dbu. Isso deve ser investigado; não é, isoladamente, prova de que a classe principal não foi descoberta.
- Portanto, aprovação limitada ao smoke test do ambiente Forge/servidor e encerramento limpo com o JAR presente. Não declarar ainda carregamento funcional do mod, cliente gráfico ou gameplay.
- O servidor foi descartável; nenhum save real utilizado.

## Próxima tarefa

NEXUS/CODEX devem inspecionar o JAR TX255 (mods.toml, classe principal e conteúdo) e definir um marcador de inicialização autoral. FORGE/SENTINEL devem validar que o marcador aparece em nova execução. PHOENIX corrige qualquer falha reproduzível; OMEGA repete; ARGUS audita separadamente.

Critério de aceite seguinte: classe principal DBU confirmada nos logs, sem erro de descoberta, mantendo inicialização e encerramento limpo.

Nenhum merge oficial, publicação ou monetização.