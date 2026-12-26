# DBU TX129 — Revisão estática do contrato de ProfileFileLock

Data: 2026-12-26 (America/Sao_Paulo)
Base: TX128, commit f38f6b0ef770ec4bc8e13dc1fda42e4f8472ff71.
Branch: lab/tx129-lock-api-review-20261226
Setores: Engenharia (CODEX/VAULT), Qualidade (PHOENIX/SENTINEL), Desempenho (TITAN), Administração (MINERVA).

## Escopo
Leitura do código real de `lab/tx127/src/main/java/org/dbu/persistence/ProfileFileLock.java` recuperado da branch TX127. Esta rodada é revisão estática; não afirma que os novos cenários foram executados.

## Achados

### TX129-F1 — Liberação exige a mesma thread que adquiriu o lock (alta)
`ReentrantLock` só pode ser desbloqueado pela thread proprietária. `close()` executa `jvmLock.unlock()`; se o objeto for fechado por outra thread, ocorre `IllegalMonitorStateException`. Como `closed` já foi definido como true e os recursos OS já podem ter sido liberados, o lock JVM pode permanecer retido sem caminho de recuperação. O contrato precisa declarar e impor ownership por thread, ou substituir a camada JVM por mecanismo cujo ciclo de vida não dependa do thread chamador.

Aceite: teste com aquisição em T1 e tentativa de close em T2; comportamento deve ser determinístico, sem vazamento de lock ou canal.

### TX129-F2 — Mapa estático sem política de remoção (média)
`JVM_LOCKS` mantém uma entrada por caminho normalizado e nunca remove chaves. Em servidor de longa duração com perfis criados/excluídos, o mapa pode crescer indefinidamente. Não remover ingenuamente após unlock: duas referências concorrentes podem acabar usando locks diferentes para o mesmo perfil.

Aceite: política segura de referência/remoção ou lock striping limitado, com teste de concorrência e medição de cardinalidade.

### TX129-F3 — Contrato de caminho ainda incompleto (média)
`toAbsolutePath().normalize()` não resolve aliases de symlink nem garante canonicalização física. A mesma localização pode ser endereçada por caminhos distintos. O sidecar pode acabar sendo alcançado por aliases e a camada JVM pode manter locks diferentes. Definir política explícita: rejeitar symlinks, resolver real path quando aplicável, ou provar a segurança do esquema de sidecar sob aliases e criação concorrente.

Aceite: teste com dois caminhos equivalentes por symlink, em filesystem que suporte symlink.

### TX129-F4 — Timeout interprocesso ainda sem teste (média)
A implementação usa `FileChannel.tryLock()` e polling de 10 ms, mas TX128 testa apenas contenção same-JVM. O timeout total também inclui a espera pela camada JVM. Falta validar dois processos independentes, expiração, interrupção e liberação após término do processo.

Aceite: harness com dois processos filhos e relógio monotônico; provar timeout e nova aquisição após liberar.

## Pontos positivos observados
- O sidecar é estável e não é removido a cada operação.
- O timeout usa `System.nanoTime()`.
- A falha durante aquisição fecha o canal e libera o lock JVM.
- O lock do SO é liberado antes de fechar o canal; a camada JVM é liberada em finally.

## Plano de correção
1. CODEX/VAULT: definir contrato de ownership e ciclo de vida.
2. PHOENIX: criar testes RED F1/F2/F3.
3. SENTINEL: criar harness de dois processos para F4.
4. OMEGA: executar regressão completa em checkout limpo.
5. ARGUS: auditar separadamente o diff, comandos e logs.

## Limites e decisão
- Nenhum código foi alterado nesta rodada; este documento é uma revisão estática.
- Nenhum teste novo foi executado.
- Não houve integração com ProfileStore, Forge, jogo, servidor ou saves.
- TX124 continua aberto; Gate 2 não aprovado.
- Nenhuma alteração em main ou no repositório DBUltimate legado.

## Próxima tarefa
Corrigir e testar F1 (ownership de thread) antes de integrar o lock ao fluxo de gravação. A Frente B permanece bloqueada pela obtenção do MDK e do ambiente Java 17 efetivo; o MDK foi localizado nas fontes oficiais, mas os downloads diretos e pelo espelho falharam nesta execução.
