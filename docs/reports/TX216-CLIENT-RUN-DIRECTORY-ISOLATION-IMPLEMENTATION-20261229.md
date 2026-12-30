# TX216 — Isolamento explícito do diretório de execução do cliente

Data: 2026-12-29
Frente: B — cliente Forge 1.20.1 / Java 17
Branch: lab/tx202-wrapper-version-reconciliation-20261229
Estado: ALTERAÇÃO COMMITADA; VALIDAÇÃO CI PENDENTE

## Alteração
Arquivo: mod/build.gradle

O perfil Forge `client` agora utiliza `mod/build/tx216-client-run`, separado do diretório convencional `mod/run` utilizado pelo servidor. Durante a configuração, o build:
- compara os caminhos canônicos do cliente e servidor e falha se forem iguais;
- recusa inicialização se já existir `saves/` no diretório dedicado do cliente;
- cria o diretório dedicado caso ainda não exista;
- registra o caminho absoluto efetivo com o marcador `TX216_CLIENT_WORKING_DIR`.

O perfil `server` não foi alterado. Nenhum save pessoal foi acessado, copiado ou modificado.

## Evidência Git
Commit: 33372a91488cc5cd751769dbc613b6ef51c58f04
Arquivo alterado: mod/build.gradle

## Limitações desta rodada
A alteração foi gravada na branch de laboratório, mas ainda não há resultado de CI para este commit. Não declarar compilação aprovada, nem inicialização de cliente. O workflow existente compila e executa o servidor; não executa `runClient` nem valida a tela principal. A presença de um diretório dedicado também não prova por si só que o cliente iniciou.

## Próxima validação
1. Confirmar que o workflow de build conclui após a alteração.
2. Se o build falhar, PHOENIX reproduz e corrige com CODEX.
3. Preparar job separado de cliente sob display virtual, usando o diretório dedicado.
4. Exigir marcador de namespace DBU, marcador inequívoco de tela principal e encerramento limpo em duas execuções.
5. OMEGA repete regressão e ARGUS audita logs, hashes e caminhos.

## Gate
- Build/servidor: evidência anterior TX212; a regressão após TX216 está pendente.
- Cliente: NÃO EXECUTADO.
- Multiplayer, reconexão e ciclo Saiyajin: NÃO VALIDADOS.
- Gate 2 geral: ABERTO.

## Restrições
Sem merge em main, publicação, monetização, alteração da instalação principal ou acesso a saves reais. Sem código DMZ/DBC. Texturas permanecem exclusivas do fundador.
