# TX165 — Lacuna na identidade de recompensas por instância de missão

Data: 2026-12-27 (BRT)
Base: TX148 (commit 062ece41ff082f1cb12246cb0ceafe8daed0e66d)
Frente: A — persistência/idempotência, sem dependência de Forge.

## Escopo delimitado
Comparar a chave de idempotência definida no contrato TX140 com o esquema SQLite usado pela simulação concorrente TX148. Reexecutar o teste concorrente publicado e criar um probe reproduzível para a lacuna de identidade por instância/recompensa.

## Evidência executada nesta rodada
- Reexecução independente da lógica TX148: 25 bancos temporários isolados, 12 threads sincronizadas por barreira em cada banco (300 tentativas).
- Resultado: 25/25 casos passaram; cada banco terminou com 1 reivindicação, saldo 150 TP (100 inicial + 50) e 1 linha de ledger.
- Probe de capacidade de esquema: reproduzido o esquema TX148 e consultadas as colunas por PRAGMA. Resultado: ausentes mission_instance_id e reward_id.
- Saída observada: GAP_REPRODUCED — o esquema TX148 não possui coluna mission_instance_id.

## Achado
TX148 demonstra atomicidade/idempotência para uma única reivindicação por par (player_id, mission_id). Porém, TX140 define completion_key com identidade por jogador + instância da missão + recompensa, quando a missão pode ser repetida em ciclos/temporadas ou conter recompensas distintas.

O esquema TX148 usa PRIMARY KEY (player_id, mission_id) e não possui mission_instance_id nem reward_id. Portanto, não consegue representar duas instâncias legítimas da mesma missão nem múltiplas recompensas distintas sob a chave contratual TX140. Isso pode bloquear recompensas legítimas se a regra de design permitir repetição; não é evidência de duplicação de TP no cenário testado.

## Artefato
- docs/lab/tx165/probe_reward_instance_schema.py
- Probe: resultado GAP_REPRODUCED no esquema TX148 atual.
- Testes Minecraft/Forge/servidor: NOT RUN.

## Próximo responsável e critério de aceite
- SAGA + STRATEGOS: confirmar se mission_id é única para sempre ou se haverá mission_instance_id/recompensas múltiplas. Aceite: política de repetição explícita.
- CODEX + VAULT: propor migração versionada e chave única compatível com TX140, preservando ledger existente. Aceite: migração testada em cópia temporária e rollback demonstrado.
- PHOENIX: criar teste que falha para instâncias/recompensas legítimas duplicadas pela chave antiga; corrigir no laboratório após aprovação do contrato.
- SENTINEL/OMEGA: repetir concorrência e recuperação após migração.
- ARGUS: auditoria independente da migração e da semântica da chave.

## Limites e governança
O resultado de concorrência é simulação SQLite/Python, não Java/Forge nem multiplayer Minecraft. Nenhum código de produção foi alterado. Nenhum save real foi aberto. Sem merge em main, publicação, monetização, gastos ou cópia de DBC/DMZ. Gate 2 permanece pendente.