# DBU TX127 — Protótipo isolado de lock por perfil

Data: 2026-12-26 (America/Sao_Paulo)
Base lida: TX126, blob 74ca8abc231bcb624ed87805011bed072b150e3d.
Branch: lab/tx127-profile-lock-prototype-20261226
Escopo: avançar a Frente A sem depender do MDK Forge; protótipo Java puro, isolado, sem integração ao ProfileStore oficial ou a saves.

## Entrega

- lab/tx127/src/main/java/org/dbu/persistence/ProfileFileLock.java
- lab/tx127/src/test/java/org/dbu/persistence/ProfileFileLockSmokeTest.java

O protótipo combina ReentrantLock compartilhado por caminho absoluto normalizado dentro da JVM e FileChannel.tryLock() em sidecar estável <perfil>.lock. A espera por contenção é limitada por timeout; OverlappingFileLockException é tratada como contenção local. O sidecar não é apagado.

## Execução real nesta rodada

Ambiente observado:
- OpenJDK runtime: 21.0.12.1 (2026-08-18)
- javac: 21.0.12.1
- Compilação: javac --release 17
- Execução: java -ea -cp out org.dbu.persistence.ProfileFileLockSmokeTest

Resultado:
- PASS: same-JVM serialization
- PASS: cross-process serialization (dois processos Java filhos independentes)
- PASS: stable sidecar retained

A compilação com --release 17 valida a compatibilidade de linguagem/API alvo do código; NÃO prova execução sob JDK 17. O runtime efetivo do teste foi Java 21.

## Hashes SHA-256 dos fontes testados

- ProfileFileLock.java: 481b484001009b01a55d17adff6b8bc91be8ae50145d225121e5be0fb39f830c
- ProfileFileLockSmokeTest.java: 70510a139246d2d88262462053ead3cd2137a2f3104953ca0cd8fd8dffe5fe24

## Limites conhecidos — não promover

Este é um protótipo de primitiva de exclusão, não uma correção completa de persistência:
1. Não está conectado ao ProfileStore nem controla leitura, backup, escrita temporária, fsync ou atomic move.
2. Não valida UUID/perfil, não implementa T3-T10 do TX124.
3. Não injeta falhas e não compara hashes de primário/backup.
4. A normalização lexical do caminho não resolve aliases/symlinks; CODEX deve decidir canonicalização e identidade de caminho.
5. Semáforos de filesystem/NFS e garantias de FileLock variam; validar no filesystem-alvo.
6. A tabela estática de locks JVM retém entradas por caminho; avaliar estratégia de ciclo de vida sem criar condição de corrida.
7. A interrupção durante espera é propagada; política de cancelamento deve ser revisada.
8. O fechamento concorrente/uso por thread diferente precisa de contrato explícito.
9. Não há teste com servidor Forge, jogo ou saves reais.

## Responsáveis e próximo aceite

- CODEX/VAULT: revisar API, canonicalização, ciclo de vida do lock e inserir a região crítica na sequência completa do ProfileStore; não copiar/mesclar antes da revisão.
- PHOENIX: criar RED para UUID divergente e falha antes do backup, conforme TX124.
- SENTINEL: ampliar T1-T10, incluindo timeout e falhas injetadas com hashes.
- OMEGA: repetir a suíte em checkout limpo e validar testes de processo.
- ARGUS: auditoria independente dos fontes, logs e limites.
- SANDBOX: manter este protótipo separado do projeto Forge e de dados de jogadores.

## Decisão

Entrega de laboratório concluída: primitiva isolada compilada com alvo Java 17 e dois cenários de contenção executados com sucesso no runtime Java 21. Não declarar TX124 resolvido, não integrar no projeto oficial, não alterar saves e não considerar Gate 2 aprovado.
