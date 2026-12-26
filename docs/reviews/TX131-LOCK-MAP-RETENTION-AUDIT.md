# DBU TX131 — Auditoria reproduzível de retenção de locks

Data: 2026-12-26 (America/Sao_Paulo)
Base: lab/tx130-lock-thread-ownership-20261226
Escopo: validar o comportamento TX130 em checkout isolado e reproduzir o risco F2 (crescimento permanente do mapa JVM_LOCKS).

## Setores e funções
- Engenharia: CODEX (contrato), VAULT (persistência).
- Correção: PHOENIX (reprodução).
- Qualidade: SENTINEL (teste), OMEGA (regressão pendente), ARGUS (auditoria independente pendente).
- Infraestrutura: SANDBOX (laboratório local).

## Evidência 1 — repetição TX130
Fontes recuperadas do GitHub: ProfileFileLock.java e Tx130OwnershipTest.java na branch TX130.
Ambiente: OpenJDK 21.0.12.1; javac 21.0.12.1.
Comando:
```sh
javac --release 17 -d out src/org/dbu/persistence/*.java
java -cp out org.dbu.persistence.Tx130OwnershipTest
```
Saída observada:
```text
PASS cross-thread close rejected: IllegalStateException
PASS owner close releases lock and permits reacquisition
```
Verificação do bytecode: major version 61 (Java 17).
Limite: runtime foi Java 21; --release 17 não equivale a executar em JDK 17.

## Evidência 2 — reprodução F2
Foi criado teste temporário por reflexão para observar o mapa privado JVM_LOCKS. O teste adquiriu e fechou locks para 100 caminhos distintos, em seguida mediu o tamanho do mapa.
Comando:
```sh
javac --release 17 -cp out -d out Tx131MapRetentionTest.java
java -cp out org.dbu.persistence.Tx131MapRetentionTest
```
Saída observada:
```text
LOCK_MAP_BEFORE=0
LOCK_MAP_AFTER=100
RETAINED_ENTRIES=100
```
Conclusão: a implementação atual retém uma entrada por caminho distinto mesmo após close(). É um crescimento permanente demonstrado no processo de teste, não uma estimativa.

## Revisão estática adicional
1. JVM_LOCKS.computeIfAbsent() não possui política de remoção; F2 reproduzido.
2. A chave usa toAbsolutePath().normalize(), mas não resolve aliases/symlinks; caminhos diferentes para o mesmo arquivo podem criar locks JVM distintos. O lock OS pode evitar acesso simultâneo, mas causar espera/timeout local por OverlappingFileLockException. Ainda não reproduzido.
3. timeout.toNanos() pode lançar ArithmeticException para Duration excessivamente grande; não testado.
4. O código cria sidecar no sibling do profile; diretório pai precisa existir e o path deve ter fileName não nulo. Não testado.

## Decisão
Não integrar ao ProfileStore ainda. Remover mapa global sem estratégia de lifecycle pode introduzir corrida: uma entrada não pode ser removida enquanto houver thread adquirindo ou aguardando o lock. Avaliar striped locks fixos ou estrutura de referência com remoção segura e teste de estresse.

## Próximos responsáveis
- CODEX/VAULT: propor estratégia de lifecycle sem corrida.
- PHOENIX: criar teste que falha antes e passa depois para retenção/remoção.
- SENTINEL: stress test com muitas chaves e threads.
- OMEGA: repetir em checkout limpo.
- ARGUS: auditoria separada do diff e logs.

## Critérios de aceite
- Repetição TX130 aprovada.
- F2 reproduzido com 100 chaves e saída registrada.
- Correção F2 ainda não implementada.
- F3, F4, integração ProfileStore, execução em JDK 17 e auditoria independente continuam pendentes.

## Separação de evidências
- Laboratório Java local: testes acima.
- Forge: nenhum build executado.
- Minecraft/jogo: nenhum teste executado.
- Servidor dedicado: nenhum teste executado.

## Segurança
Nenhuma alteração em main, DBUltimate legado, saves reais, instalação principal, publicação ou monetização.