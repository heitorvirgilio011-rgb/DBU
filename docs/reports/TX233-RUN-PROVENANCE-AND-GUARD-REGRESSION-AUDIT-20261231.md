# TX233 — Auditoria de proveniência da regressão e bloqueio de validação

Data: 2026-12-31 (UTC)
Repositório: heitorvirgilio011-rgb/DBU
Escopo: conferir a ligação entre o relatório TX232, o commit TX232 e a execução do GitHub Actions citada. Nenhum código de gameplay foi alterado.

## Resultado verificável

1. O relatório TX232 foi lido no branch `lab/tx232-duo-beam-guard-regression-20261231`.
2. O commit TX232 informado é `cb854ab18508118e12fa941c9848ef6aa7c9eada`.
3. A consulta de execuções GitHub Actions do tipo `push` para esse SHA retornou zero execuções.
4. O run #25 (`52909762497`) citado no TX232 pertence a outro SHA: `6dac6ef5d85687ca6b9ed4a205c0c5de769abbeb`, branch `lab/tx230-xvfb-command-chain-fix-20261231`. Portanto, não é evidência de que o commit TX232 foi executado.
5. O job `forge-build` (ID `163804112272`) confirma que Java 17, validação do Gradle Wrapper, resolução de Java e compilação/verificações preliminares passaram; o GameTest obrigatório falhou na etapa 10. As etapas de diretório cliente, servidor descartável e cliente Xvfb foram puladas.
6. O artefato `tx205-forge-build-evidence` (ID `18307686224`) foi publicado pelo workflow, com digest SHA-256 `9483677284e8793c456c04eb5e6d4946859cc5f1514b310690ab3f35f3ba0c49`. O log de coleta mostra dois JARs e registra que logs de smoke do servidor/cliente não existiam nessa execução.

## Precisão da conclusão

- **Confirmado por execução:** o cenário GameTest de defesa contra feixe falhou; o defensor permaneceu com 20.0 HP em vez dos 11.0 esperados, conforme TX232 e o run #25.
- **Não confirmado por execução do TX232:** qualquer efeito do commit TX232; não há run `push` associado ao SHA.
- **Diagnóstico de código:** o caminho descrito em TX232 (dano zero retorna antes de `CombatState.receive()`) permanece hipótese técnica plausível até que o arquivo-fonte e o diff da correção sejam inspecionados e testados. Este relatório não declara a causa corrigida nem validada.
- **Cliente Forge/Xvfb:** continua sem prova de inicialização real no run #25, pois a etapa foi pulada após falha dos GameTests.

## Próxima tarefa delimitada

**FORGE / DEVOPS:** criar uma execução de validação controlada a partir do commit TX232 ou de um commit posterior de correção, sem tocar em `main`. Confirmar SHA exato do head do run antes de atribuir resultados.

**PHOENIX / dono do módulo de combate:** inspecionar os arquivos reais `Fighting.java`, `TechniqueDefinition.java` e `CombatState.java`; acrescentar/confirmar teste focal que falha antes da mudança; corrigir em branch de laboratório somente após localizar a implementação atual.

**SENTINEL:** executar o teste focal e toda a suíte GameTests após a correção.

**OMEGA:** repetir regressões de defesa frontal, PvP desativado, custo/pulsos de Ki, colisão, cancelamento e reconexão.

**ARGUS:** verificar independentemente o diff, SHA do run, logs, JARs e ausência de alterações no esquema de saves ou contratos de rede.

## Critério de aceite

- Run associado ao SHA exato que contém a correção.
- Teste focal: 11.0 HP no cenário reproduzido.
- Demais regressões de combate aprovadas.
- GameTests obrigatórios aprovados.
- Só então prosseguir para smoke de servidor descartável e cliente Forge sob Xvfb.
- JARs, hashes e logs associados ao mesmo SHA/run.
- Nenhum merge em `main`, uso de saves reais, publicação, monetização ou edição de texturas.

## Guardrails

Trabalho restrito ao laboratório. Nenhum código de DMZ/DBC copiado. TX233 é auditoria de evidência/proveniência, não correção de gameplay e não aprovação do Gate 2.
