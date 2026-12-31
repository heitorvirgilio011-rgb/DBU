# TX234 — Auditoria do caminho real de dano do Kamehameha

Data: 2026-12-31 (UTC)
Repositório: heitorvirgilio011-rgb/DBU
Base: 68c3968a1221a08c5becc75bc4a1ae3dc0581db1
Branch: lab/tx234-combat-source-audit-20261231
Escopo: inspeção dos fontes reais que participam da regressão GameTest; nenhum código de gameplay alterado nesta rodada.

## Evidência de proveniência
- O TX233 foi lido diretamente no branch anterior e seu blob SHA é `8ba3dd74c8a1baabed31f217842b4f114dd5a9ee`.
- O GameTest `DuoGameTests.java` foi lido no branch anterior; o cenário `defesaSeguraParteDoFeixe` verifica 11 HP depois de ativar a guarda durante o Kamehameha.
- `Fighting.java` blob SHA: `1b310f099d15905cc590eeab78cb9b9fafd7ab4e`.
- `TechniqueDefinition.java` blob SHA: `28d8715646060cced066eebb3f3c2bca0cc16fa6`.
- `CombatState.java` blob SHA: `1164fb6c974f1faf7b92a742255bbafce73f693c`.

## Achado técnico confirmado por leitura do código
1. `Fighting.beamPulse()` encaminha cada pulso para `Fighting.hit(...)`.
2. `Fighting.hit()` calcula `guard` quando o alvo é jogador com sessão e guarda frontal ativa.
3. O método passa esse valor a `TechniqueDefinition.damageAgainst(TargetContext)`.
4. `TechniqueDefinition.damageAgainst()` retorna zero para `DEFESA_FRONTAL` quando `guardingFront` é verdadeiro.
5. `Fighting.hit()` retorna imediatamente quando `damage <= 0`; portanto não chama `LivingEntity.hurt()`.
6. A redução parcial, fadiga e quebra de guarda estão em `CombatState.receive()`, chamada pelo evento `LivingHurtEvent` em `Fighting.onHurt()`. Como `hurt()` não é chamado, esse resolvedor não recebe o pulso.

Isso confirma a explicação do desvio de fluxo encontrada em TX232. Não confirma uma correção; a regressão permanece aberta.

## Próxima correção proposta — ainda não aplicada
- Preservar cálculo de fraquezas que não sejam defesa frontal.
- Fazer a defesa frontal de jogadores ser resolvida uma única vez pelo caminho autoritativo `LivingHurtEvent -> CombatState.receive()`.
- Evitar duplicar a redução da guarda entre `TechniqueDefinition` e `CombatState`.
- Não conceder autoridade ao cliente.
- Verificar se o contexto de fraqueza frontal é usado por outros chamadores antes de alterar sua semântica.

## Testes e critérios de aceite
Pré-correção: executar `defesaSeguraParteDoFeixe` e registrar a falha reproduzível (20 HP observados, 11 esperados).
Pós-correção:
- cenário focal termina com 11 HP;
- golpes comuns continuam respeitando defesa perfeita, dano parcial e quebra;
- PvP desativado continua sem dano;
- feixe sem defesa mantém dano, custo de Ki e seis pulsos;
- colisão, cancelamento e reconexão não regridem;
- todos os GameTests obrigatórios passam.
- executar smoke do servidor descartável e cliente Xvfb apenas após a suíte passar.

## Responsáveis funcionais
- PHOENIX: liderar correção com dono do módulo.
- CODEX: revisar a fronteira entre fraqueza da técnica e mitigação de combate.
- ATLAS/EDITH: validar comportamento de combate e custo de Ki.
- SENTINEL: teste focal antes/depois e suíte completa.
- OMEGA: repetição independente das regressões.
- ARGUS: auditoria independente do diff, run SHA, JAR e logs.
- FORGE/DEVOPS: executar o workflow no SHA exato.

## Estado
- Inspeção estática de três fontes: concluída.
- Causa do desvio de fluxo: confirmada por leitura de código.
- Teste focal em runtime nesta rodada: não executado.
- Correção: não aplicada.
- Regressão independente: aguardando.
- Gate 2: não aprovado.
- Integração em main: proibida sem parecer e aprovação do fundador.

## Guardrails
Laboratório isolado; sem merge em main, sem saves reais, sem publicação ou monetização, sem cópia de DMZ/DBC e sem edição de texturas.
