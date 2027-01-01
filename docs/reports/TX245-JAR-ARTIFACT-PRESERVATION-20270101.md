# TX245 — Preservação do JAR e checksum do build Forge

Data: 2027-01-01
Branch: lab/tx243-forge-bootstrap-20270101
Commit da alteração: e754588bdb958a707820db1a8c78552e1a24a900

## Contexto verificado
A execução TX243 (run 53125738344) terminou com sucesso na etapa Gradle, mas a listagem de artefatos retornou vazia. O relatório TX244 confirma que o workflow copiava apenas `build/reports` e `build/test-results`, sem copiar `build/libs/*.jar`.

## Alteração aplicada
Arquivo atualizado: `.github/workflows/tx243-forge-bootstrap.yml`.

A etapa de coleta agora:
- copia os JARs de `build/libs/*.jar` para `build-evidence/`;
- preserva relatórios e resultados de teste quando existirem;
- falha explicitamente se nenhum JAR for encontrado;
- calcula SHA-256 dos JARs e grava `SHA256SUMS.txt`;
- faz upload de `build-evidence/` com `if-no-files-found: error`.

## Readback
O arquivo atualizado foi relido via GitHub e o blob SHA confirmado: `6b18b0a7d9c3cb4fa64703fbebd2c5f6ed13dc5b`.

## Estado da validação
- Alteração do workflow: aplicada e readback confirmado.
- Nova execução Actions para o commit: ainda não retornada pela consulta imediata de runs.
- JAR preservado: aguardando execução.
- SHA-256 calculado em runner: aguardando execução.
- Inicialização real de servidor/cliente: não executada nesta rodada.
- Testes de gameplay: não executados.

## Próximo responsável funcional e aceite
DEVOPS/TOOLSMITH: confirmar a nova execução e artefato. Aceite: run concluída, ZIP de artefatos presente, JAR no ZIP e SHA-256 verificável. FORGE/SANDBOX: depois, validar inicialização em instância descartável. SENTINEL/PHOENIX: adicionar teste automatizado mínimo. OMEGA e ARGUS aguardam evidência independente.

## Governança
Somente branch experimental. Sem merge em main, sem alteração de saves, sem publicação/monetização e sem integração ao projeto oficial.
