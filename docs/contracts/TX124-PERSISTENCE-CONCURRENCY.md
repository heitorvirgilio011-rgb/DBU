# DBU TX124 — Contrato de concorrência da persistência

Data: 2026-12-26 (America/Sao_Paulo)
Base: TX123 / 69f88720e42a9b4a048005c91fbf7f3ced20381b
Setores: Engenharia (CODEX, VAULT), Correção (PHOENIX), Qualidade (SENTINEL, OMEGA, ARGUS), Infraestrutura (SANDBOX).

## Escopo desta rodada
Inspecionar o ProfileStore.java versionado em TX123 e fechar o contrato técnico para gravações concorrentes, sem alterar main, integrar Forge ou tocar saves reais.

## Achado confirmado por inspeção do código
ProfileStore.save() executa leitura do perfil, validação de UUID, criação de temporário, atualização do backup e substituição atômica sem lock por perfil. ATOMIC_MOVE protege a troca de um arquivo individual, mas não torna atômica a sequência composta de leitura -> backup -> substituição. Duas instâncias/processos podem intercalar essa sequência. Isto é uma lacuna estática confirmada; ainda não foi reproduzida por teste concorrente.

## Contrato proposto para VAULT/CODEX
1. Definir chave canônica do perfil a partir de caminho absoluto normalizado (e, quando disponível, real path do diretório pai).
2. Serializar operações por perfil dentro da JVM com lock compartilhado entre todas as instâncias ProfileStore.
3. Adquirir também lock interprocesso em arquivo sidecar estável (por exemplo, <perfil>.lock) usando FileChannel.lock().
4. Manter a região crítica desde a leitura/validação do perfil existente até backup, substituição e sincronização do diretório.
5. Não apagar nem substituir o sidecar enquanto houver processos que possam utilizá-lo.
6. Tratar OverlappingFileLockException como contenção local e aguardar/repetir de forma limitada; nunca ignorar a exceção.
7. Em falha de aquisição, timeout ou erro de filesystem, abortar sem tocar no perfil principal nem no backup.
8. Leitores devem observar apenas arquivo primário completo; considerar lock compartilhado ou manter leitura atômica com política explícita de backup.
9. Definir política de stale lock: não remover lock file por idade; o lock do sistema operacional é liberado no fechamento do canal/processo.
10. Registrar versão, UUID e resultado da operação sem incluir dados sensíveis do jogador nos logs.

## Plano mínimo de testes de aceitação
- T1: duas instâncias ProfileStore na mesma JVM tentam salvar o mesmo UUID simultaneamente; nenhuma exceção de lock não tratada, arquivo final válido.
- T2: dois processos independentes disputam o mesmo perfil; operações serializadas.
- T3: UUID A e UUID B disputam o mesmo caminho; B é rejeitado e A permanece íntegro.
- T4: injetar falha antes de criar backup; primário permanece íntegro.
- T5: injetar falha após backup temporário sincronizado e antes do move; primário permanece íntegro e temporário é limpo.
- T6: injetar falha após backup atualizado e antes do move do primário; recuperação é explícita e não sobrescreve automaticamente.
- T7: processo termina enquanto mantém lock; após encerramento, outro processo adquire lock sem apagar sidecar.
- T8: timeout/erro de lock; operação falha fechada e hashes do primário/backup permanecem iguais.
- T9: executar regressões TX120 (8 casos) e TX123 (identidade) sem alteração.
- T10: executar em filesystem alvo; se ATOMIC_MOVE ou fsync de diretório não forem suportados, comportamento deve ser documentado e seguro.

## Critérios de aceite
- Testes T1-T10 automatizados, com pelo menos T2/T7 em processos separados.
- Cada teste de falha compara SHA-256 do primário/backup antes e depois.
- Regressão TX120 e TX123 verde.
- OMEGA reproduz a suíte a partir de checkout limpo; ARGUS revisa evidências separadamente.
- Ainda não autoriza uso com saves reais nem integração Forge.

## Bloqueios / próximos responsáveis
- VAULT: implementar lock por perfil e sidecar; aceite T1-T8.
- CODEX: aprovar semântica e tratamento de contenção; aceite: revisão do contrato.
- PHOENIX: criar primeiro T3 e T4 em RED antes da correção; aceite: falhas reproduzíveis.
- SENTINEL: automatizar T1-T10; aceite: logs e hashes.
- OMEGA: checkout remoto limpo e regressão; aguardando implementação.
- ARGUS: auditoria independente; aguardando pacote de evidências.
- DEVOPS/FORGE: obter JDK 17 + MDK Forge 47.4.32 validado; separado deste bloqueio.

## Limites e decisão
Esta rodada realizou inspeção estática do fonte e especificação do contrato. Não houve implementação do lock, execução de teste concorrente, build Forge, jogo, servidor ou teste multiplayer. TX124 é especificação, não correção concluída. Gate 2 permanece PENDING.
