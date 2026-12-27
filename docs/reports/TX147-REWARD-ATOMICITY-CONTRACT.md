# DBU TX147 — Contrato de atomicidade da recompensa de missão

Data: 2026-12-27 02:33 BRT
Frente executada: A (persistência/recuperação), selecionada porque a Frente B permanece bloqueada por DNS no executor atual.
Setores/funções: Engenharia (VAULT/NEXUS), Narrativa (SAGA), Qualidade (SENTINEL/OMEGA), Administração (JARVIS/MINERVA).

## Objetivo delimitado
Provar, em laboratório independente de Forge, o contrato mínimo de recompensa única por jogador e missão: registrar a reivindicação e creditar TP na mesma transação SQLite. Nenhuma integração ao mod foi feita.

## Implementação experimental
Arquivo: `docs/lab/tx147/test_reward_atomicity.py`
- Chave primária composta (player_id, mission_id) impede reivindicação duplicada.
- BEGIN IMMEDIATE serializa escritores concorrentes.
- Ledger e carteira são atualizados dentro da mesma transação.
- Interrupção injetada antes do COMMIT executa ROLLBACK.
- WAL e reabertura do banco são usados para o teste de reconexão/reinício.

## Evidência executada
Comando: `python3 docs/lab/tx147/test_reward_atomicity.py`
Resultado inicial: 6 testes PASS, 0 FAIL, duração observada 0.231 s.
Casos: primeira reivindicação; duplicata; rollback pré-commit; reabertura após commit; missões distintas; jogador inexistente.
SHA-256 do script: `b6bbaf6ba47faf1fd5506d9bd6341848b869777322d15fbb5cf451d4add796ed`.
SHA-256 da primeira saída: `9b22430a22898e8452caa77a9ad18c9792a48c6362d739bacae0d04fcfaa8f58`.

## Repetição OMEGA
O mesmo script foi copiado para um diretório temporário limpo e executado novamente.
Resultado: 6 PASS, 0 FAIL, 0.161 s.
SHA-256 da saída de repetição: `9ee528645968a6f753d988d4a0c781cb516cf459b158f6efd4de1ef4e57cd418`.
A repetição foi realizada pelo mesmo runtime; não equivale a auditoria humana/agente independente. ARGUS continua pendente.

## Limites da evidência
Probe SQLite em Python, NÃO backend Java/Forge. Não testa concorrência multi-processo, falha abrupta do SO/energia, cliente-servidor Minecraft, nem integração in-game. Os logs não são logs Forge.

## Frente B — bloqueio observado nesta rodada
Executor: Debian 13 x86_64; OpenJDK/Javac 21.0.12.1; Gradle ausente. DNS para aka.ms, learn.microsoft.com, files.minecraftforge.net e maven.minecraftforge.net não retornou endereços. Não houve download JDK17/MDK, build, JAR ou inicialização.
Consulta pública: Forge 1.20.1-47.4.32 está listado como Latest e Recommended; MDK SHA-1 oficial `bddc4cafd9e0d28d504e59a77e2eb092d7516502`.

## Próximos responsáveis e aceite
- VAULT/CODEX: converter o contrato em desenho de persistência Java após aprovação/definição do repositório técnico.
- PHOENIX: teste negativo para implementação sem chave única/atomicidade.
- OMEGA: repetição concluída neste runtime; aguarda ambiente distinto para validação mais forte.
- ARGUS: auditoria independente pendente.
- TOOLSMITH: corrigir DNS/rede; JUSTICE autenticar JDK17; FORGE/DEVOPS compilar MDK verificado; SENTINEL testar JAR e inicialização cliente/servidor.

## Governança
Base de planejamento: issue #30. Laboratório TX147 não toca main, saves reais ou projeto legado. Nenhum código DMZ/DBC copiado. Sem publicação, monetização, merge ou alteração do projeto oficial. TX147 não fecha Gate 2.
