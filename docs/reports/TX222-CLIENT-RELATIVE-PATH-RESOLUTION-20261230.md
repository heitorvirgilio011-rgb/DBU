# TX222 — Correção da resolução de diretório relativo do cliente

**Data:** 30/12/2026  
**Setor:** Engenharia / Infraestrutura / Qualidade  
**Responsáveis funcionais:** CODEX (decisão técnica), SANDBOX (isolamento), FORGE (build), SENTINEL (teste), PHOENIX (correção).  
**Base:** TX221, commit `62b56e2503f5458551d76a4b92182140c7eee296`.

## Evidência de entrada

GitHub Actions run [52694985442](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52694985442), job `163080531435`, terminou com `failure`.

O log prova:
- Java efetivo do runner/Gradle: Temurin 17.0.21.1.
- `clean build`: **BUILD SUCCESSFUL**, 13 tarefas executadas.
- Suítes: Combat 219/219; Core 79; Form 59/59; Progression 287/287; Story 17 PASS/0 FAIL; Customization 1.871 verificações/0 falhas.
- Dois dry-runs do cliente aceitaram caminhos relativos diferentes.
- O teste negativo que deveria rejeitar `run/tx219-overlap` falhou porque esse caminho foi aceito.
- Os logs mostram o caminho resolvido sob `/home/runner/.gradle/daemon/9.8.2/build/`, e não sob a raiz do módulo. Isso demonstra que caminhos relativos estavam sendo resolvidos contra o CWD do daemon.
- O servidor foi ignorado porque a etapa TX219 falhou antes.

## Correção aplicada

Em `mod/build.gradle`, o caminho relativo informado em `dbuClientRunDir` agora é resolvido explicitamente contra `layout.projectDirectory.asFile`. Caminhos absolutos continuam absolutos. A comparação canônica contra `mod/run` permanece responsável por rejeitar igualdade e sobreposição nos dois sentidos.

Commit da correção: `f119a60896ce45d9258e7746a190810052bc42f4`.

## Correção de interpretação da TX221

A evidência disponível **não confirma Java 25 em processo filho**. A execução registra Java 17.0.21.1 no PATH, no Gradle Launcher e no Daemon JVM. Não há, nesse log, uma linha de processo filho Mavenizer identificando Java 25. A hipótese anterior deve permanecer descartada/sem comprovação até existir evidência direta.

O timeout anterior também não é a falha desta execução: nesta run, a compilação terminou com sucesso.

## Critérios para aceitar TX222

1. Build e seis suítes continuam aprovados.
2. Dois caminhos relativos de cliente são resolvidos sob `mod/build/` e permanecem distintos.
3. Um caminho relativo sob `mod/run/` é rejeitado pelo guard.
4. O teste de servidor volta a executar e confirma inicialização, carregamento do mod e encerramento gracioso.
5. Nenhuma instância ou save pessoal é usado.

## Próxima ação

FORGE/DEVOPS devem inspecionar a execução automática disparada pelo commit TX222. SENTINEL confirma os três casos de caminho. Só após a etapa TX219 passar deve ser considerada a validação do servidor. A inicialização gráfica do cliente permanece pendente; `--dry-run` não é teste de jogo.

## Segurança e escopo

Alteração somente na branch experimental `lab/tx202-wrapper-version-reconciliation-20261229`. Sem merge em `main`, sem publicação, sem monetização e sem acesso a saves reais. Nenhuma textura foi criada ou alterada.
