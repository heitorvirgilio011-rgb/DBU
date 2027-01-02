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

Status no momento do commit: implementação e testes adicionados; execução CI aguardando confirmação.
