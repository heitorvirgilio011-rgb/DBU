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

Comando equivalente:
```sh
javac --release 17 -d out src/org/dbu/persistence/*.java
java -cp out org.dbu.persistence.Tx130OwnershipTest
```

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
O teste deve falhar contra a versão TX127 e passar com a alteração TX130; o proprietário ainda consegue fechar e um novo lock pode ser adquirido. O teste foi executado apenas contra a versão corrigida nesta rodada; reprodução RED contra TX127 fica pendente.

## Próximo responsável
PHOENIX deve executar o teste contra TX127 e confirmar RED; OMEGA deve repetir o teste em checkout limpo; ARGUS deve auditar o diff e logs. Depois, abordar F2 sem remover locks de forma insegura.

## Segurança
Nenhuma alteração em main, DBUltimate legado, saves reais, publicação ou integração oficial.
