# DBU TX130 — Correção experimental de ownership do ProfileFileLock

Data: 2026-12-26 (America/Sao_Paulo)
Base: branch lab/tx129-lock-api-review-20261226.
Setores: Engenharia (CODEX/VAULT), Correção (PHOENIX), Qualidade (SENTINEL/OMEGA), Infraestrutura (SANDBOX).

## Escopo
Corrigir TX129-F1: impedir que uma thread diferente da proprietária feche o lock e provoque IllegalMonitorStateException depois de o estado já ter sido marcado como fechado.

## Alteração
- Capturar a thread proprietária no momento da aquisição.
- Validar a identidade da thread no início de close(), antes de alterar closed ou liberar recursos.
- Rejeitar fechamento por outra thread com IllegalStateException.
- Preservar a possibilidade de o proprietário fechar normalmente após uma tentativa inválida.

## Testes executados
Ambiente: OpenJDK 21.0.12.1; compilação javac --release 17; execução no Java 21.

Comando:
```sh
javac --release 17 -d out src/org/dbu/persistence/*.java
java -cp out org.dbu.persistence.Tx130OwnershipTest
```

### RED — implementação anterior (TX127)
O mesmo teste foi executado contra uma cópia local da implementação TX127, sem a validação de ownership. Resultado esperado: falha. Saída observada:
```text
AssertionError: cross-thread close must be rejected before releasing resources
Caused by: IllegalMonitorStateException
RED_EXIT=1
```

### GREEN — implementação TX130
Saída observada:
```text
PASS cross-thread close rejected: IllegalStateException
PASS owner close releases lock and permits reacquisition
```

## Limitações
- A execução ocorreu em laboratório local temporário, não no Forge.
- O runtime foi Java 21, não JDK 17; --release 17 limita APIs/bytecode, mas não substitui execução no Java 17.
- Não houve harness interprocesso nesta rodada.
- F2 (crescimento de JVM_LOCKS), F3 (aliases/symlinks) e F4 (timeout entre processos) continuam abertos.
- O ProfileStore não foi integrado nem alterado.
- Sem validação independente OMEGA/ARGUS, o resultado é aguardando validação externa.

## Critério de aceite
O teste falha contra a implementação TX127 com IllegalMonitorStateException e passa com TX130. O proprietário ainda consegue fechar o lock e uma nova aquisição funciona. Critério local atendido; revisão independente e execução em JDK 17 permanecem pendentes.

## Próximo responsável
OMEGA deve repetir em checkout limpo; ARGUS deve auditar o diff e logs. Depois, abordar F2 sem remover locks de forma insegura.

## Segurança
Nenhuma alteração em main, DBUltimate legado, saves reais, publicação ou integração oficial.
