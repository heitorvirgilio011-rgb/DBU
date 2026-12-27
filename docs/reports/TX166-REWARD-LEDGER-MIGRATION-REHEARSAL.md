# TX166 — Ensaio isolado de migração do ledger de recompensas

Data: 2026-12-27 (BRT)
Base: TX165 commit 7863ad64dcb2a96aab5306eb2c1af4e21c16f665
Frente: A — VAULT/CODEX, PHOENIX/SENTINEL; sem dependência Forge.

## Escopo
Construir um ensaio SQLite descartável para verificar se o esquema TX148 pode migrar para uma chave de conclusão compatível com TX140 sem perder reivindicações antigas, saldo ou capacidade de rollback. Não altera banco real nem código de produção.

## Hipótese de compatibilidade legada (proposta, não decisão de design)
Cada reivindicação antiga (player_id, mission_id) é preservada como:
- mission_instance_id = 'legacy:' || mission_id
- reward_id = 'legacy_default'

Isso mantém a antiga reivindicação como já concluída e evita que a migração reapresente uma recompensa antiga. Novas instâncias/recompensas exigem IDs explícitos. Esta regra precisa de validação de SAGA/STRATEGOS/CODEX antes de virar contrato normativo.

## Testes locais do protótipo
Arquivo: docs/lab/tx166/test_reward_ledger_migration.py
Casos:
1. Preservar todas as reivindicações legadas e saldo de TP sem recálculo.
2. Permitir instâncias distintas e reward_id distintos.
3. Rejeitar repetição da mesma chave (player_id, mission_instance_id, reward_id).
4. Injetar falha após DROP da tabela antiga e antes do RENAME; rollback deve restaurar esquema/linha/saldo antigos.

## Limites
SQLite em memória, Python padrão. Não é migração Java/Forge, não prova crash de processo/energia, não valida integração Minecraft/servidor. Nenhum save real, nenhum dado persistente de usuário.

## Responsáveis e aceite
- SAGA/STRATEGOS: confirmar política de repetição e significado de mission_instance_id.
- CODEX/VAULT: revisar chave e estratégia de migração/rollback.
- PHOENIX: acrescentar teste negativo de duplicação.
- SENTINEL: validar o ensaio em runtime limpo.
- OMEGA: repetir em ambiente distinto.
- ARGUS: auditoria independente.
Aceite final: sem perda de linhas/saldo; duplicata exata rejeitada; instâncias/recompensas distintas aceitas somente sob política aprovada; rollback comprovado; então portar para Java com backup/migração versionada e testes.

## Resultado
Ver resultado dos comandos e logs nesta rodada no comentário da issue #38. O arquivo de teste é protótipo isolado e permanece fora de produção.

## Governança
Branch laboratorial derivada de TX165. Sem merge em main, sem publicação/monetização, sem runner hospedado, sem saves reais, sem alteração do mod oficial. Sem código ou assets DMZ/DBC. Gate 2 permanece pendente.
