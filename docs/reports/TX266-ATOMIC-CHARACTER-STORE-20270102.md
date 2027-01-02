# TX266 — Persistência atômica experimental do personagem

Data: 2027-01-02
Branch: `lab/tx266-atomic-character-store-20270102`
Base: TX265 pure Java character core

## Entrega
- `CharacterStateFileStore.java`: snapshot binário versionado, checksum SHA-256, escrita em arquivo temporário, force(true) e substituição exigindo ATOMIC_MOVE.
- Controle compare-and-set da revisão persistida: criação exige expected=-1 e revisão 0; atualização exige revisão atual e próxima revisão estritamente sequencial.
- Falha fechada se checksum, tamanho, magic, payload, schema ou rename atômico forem inválidos.
- `CharacterStateFileStoreTest.java`: round-trip, atualização, escrita obsoleta, corrupção de checksum, recuperação do snapshot válido após teste e revisão inicial incorreta.
- Workflow Java 17 isolado TX266.

## Limites e riscos conhecidos
- Implementação experimental de arquivo local, single-process; synchronized não é lock entre processos/servidores.
- Não é integração Forge, SavedData, capability, NBT, rede ou multiplayer.
- Não migra nem abre saves legados; não tocar em saves reais.
- ATOMIC_MOVE não suportado resulta em erro sem fallback não atômico.
- O formato binário é interno e ainda não é contrato de migração estável.
- Não há backup automático ou recuperação de arquivo anterior se o dispositivo falhar após rename; durabilidade do diretório varia por sistema operacional.
- Não usar como persistência de produção até revisão CODEX/VAULT e auditoria OMEGA/ARGUS.

## Critério de aceite
CI TX266 verde; round-trip integral; corrupção rejeitada; stale write rejeitada; teste independente OMEGA; revisão de segurança/isolamento ARGUS.

## Evidência de execução CI
- Run: 53298348021 — concluído com sucesso em 2027-01-02.
- Job: 165058262781 (`store-tests`) — success.
- Etapas `Compile isolated module` e `Run state and persistence tests`: concluídas.
- O workflow executou ambos os programas de teste em Java 17; os comandos retornaram código zero.
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53298348021

Status: **CI TX266 aprovado**. Revisões independentes OMEGA/ARGUS e revisão arquitetural CODEX/VAULT continuam pendentes.
