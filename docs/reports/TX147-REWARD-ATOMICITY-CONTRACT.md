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
Resultado: 6 testes PASS, 0 FAIL, duração observada 0.231 s no executor desta rodada.
Casos:
1. primeira reivindicação credita uma vez;
2. duplicata não credita novamente;
3. interrupção antes do commit reverte ledger e carteira;
4. reabertura após commit preserva claim e saldo;
5. missões diferentes são independentes;
6. jogador inexistente é rejeitado por FK.

SHA-256 do script executado: `b6bbaf6ba47faf1fd5506d9bd6341848b869777322d15fbb5cf451d4add796ed`.
SHA-256 da saída de teste capturada localmente: `9b22430a22898e8452caa77a9ad18c9792a48c6362d739bacae0d04fcfaa8f58`.

## Limites da evidência
Este é um contrato/probe SQLite isolado em Python, NÃO é backend Java/Forge, não testa concorrência com múltiplos processos, falha abrupta do SO/energia, cliente-servidor Minecraft, nem prova de integração no jogo. A saída local foi capturada e seu hash calculado; não é log Forge.

## Estado da Frente B nesta rodada
Foi repetido o diagnóstico do executor: Debian 13 x86_64, OpenJDK/Javac 21.0.12.1, Gradle ausente; resolução DNS para aka.ms, learn.microsoft.com, files.minecraftforge.net e maven.minecraftforge.net não retornou endereços. Não houve download de JDK 17/MDK, build, JAR ou inicialização. Forge oficial lista 1.20.1-47.4.32 como Latest e Recommended, com MDK SHA-1 bddc4cafd9e0d28d504e59a77e2eb092d7516502 (consulta pública de 2026-12-27).

## Próximo responsável e critério de aceite
- VAULT/CODEX: traduzir o contrato para desenho de persistência Java após definição/aprovação do repositório técnico.
- PHOENIX: criar teste negativo que demonstre a falha de uma implementação sem chave única/atomicidade.
- OMEGA: repetir os seis testes em checkout limpo e comparar hashes.
- ARGUS: auditoria independente ainda pendente.
- TOOLSMITH: desbloquear DNS/rede do executor; JUSTICE autentica JDK 17; FORGE/DEVOPS compilam MDK verificado; SENTINEL valida JAR e inicialização cliente/servidor.

## Governança
Base de planejamento: issue #30. Laboratório TX147 não toca main, saves reais ou projeto legado. Nenhum código DMZ/DBC foi copiado. Sem publicação, monetização, merge ou alteração do projeto oficial. TX147 é prova de contrato isolada e não fecha Gate 2.
