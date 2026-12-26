# DBU TX128 — Regressão de timeout do lock por perfil

Data: 2026-12-26 (America/Sao_Paulo)
Base: TX127, commit 32227139b7eff95da7868446aa2676494181766e.
Branch: lab/tx127-profile-lock-prototype-20261226
Setores: Engenharia (VAULT/CODEX), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX).

## Objetivo delimitado

Validar que a contenção dentro da mesma JVM respeita o timeout informado e que uma tentativa expirada não deixa o lock preso, impedindo aquisições posteriores.

## Alteração

Adicionado:
- lab/tx127/src/test/java/org/dbu/persistence/ProfileFileLockTimeoutTest.java

O teste abre o lock numa thread, tenta adquiri-lo numa segunda thread com timeout de 150 ms, verifica a expiração dentro de uma tolerância de 100–1500 ms, libera o primeiro dono e confirma que o perfil pode ser bloqueado novamente.

## Execução real

Comandos:
```sh
javac --release 17 -d out src/org/dbu/persistence/*.java
java -ea -cp out org.dbu.persistence.ProfileFileLockTimeoutTest
```

Ambiente: OpenJDK/Javac 21.0.12.1; compilação direcionada à API/bytecode Java 17; execução em runtime Java 21.

Saída observada:
```
PASS: same-JVM contention times out within bound (150ms)
PASS: lock remains acquirable after holder releases
```

Resultado: 2 verificações PASS neste cenário. Não é validação em JDK 17.

## Limites

- Não testa timeout de lock interprocesso (FileChannel.tryLock).
- Não injeta falhas no backup/escrita/atomic move.
- Não integra ProfileStore nem toca em saves.
- Não substitui a suíte TX124 T1–T10 nem auditoria independente.
- A tabela estática JVM_LOCKS ainda precisa de decisão de ciclo de vida/canonicalização pelo CODEX.

## Próximos responsáveis e aceite

- CODEX/VAULT: decidir canonicalização de caminho e contrato de thread que adquire/libera.
- PHOENIX: produzir casos RED de identidade UUID e falha antes do backup.
- SENTINEL: acrescentar timeout interprocesso e injeção de falha com hash antes/depois.
- OMEGA: repetir a suíte num checkout limpo.
- ARGUS: auditoria independente de fonte e logs.
- SANDBOX: preservar branch e dados temporários isolados.

## Decisão

TX128 acrescenta evidência de timeout local e liberação posterior. Não declarar persistência corrigida, TX124 fechado ou Gate 2 aprovado. Nenhuma alteração em main, legado, Forge, jogo ou saves reais.
