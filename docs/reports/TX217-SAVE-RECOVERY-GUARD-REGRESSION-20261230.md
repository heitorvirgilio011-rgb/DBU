# TX217 — Correção da guarda de recuperação DBU

**Data:** 2026-12-30  
**Branch:** `lab/tx217-save-recovery-guard-test-20261230`  
**Base:** `0e54540735455c1ae604679e45459decbd8da6c8`  
**Escopo:** corrigir o bloqueio indevido da recuperação quando ForgeData contém somente dados externos e adicionar teste de regressão.

## Trabalho realizado

1. Adicionado `SaveRecoverySelfTest` com cinco asserções:
   - ForgeData somente com chave de terceiro permite avaliar recuperação DBU;
   - perfil DBU já presente bloqueia restauração antiga;
   - chave DBU malformada permanece protegida;
   - entidade que não é servidor não inicia recuperação;
   - compound persistente vazio permite avaliar recuperação.
2. Adicionado helper package-private `SaveRecovery.shouldAttemptRecovery(boolean, CompoundTag)`.
3. Substituída a guarda anterior, que retornava sempre que `Player.PERSISTED_NBT_TAG` existia.
4. Incluída a suíte `forge.SaveRecoverySelfTest` na tarefa Gradle `check`.

## Evidência Git

- Teste inicial: commit `3de6170f108e93abc04ec3e298749c59502bcb73`.
- Correção do runtime: commit `36ae6a29c7970d7b46395b042ff9cc9b91bc2bb7`.
- Registro da suíte Gradle: commit `f2f8c3342a03835892532e4b4239bee454b561eb`.
- Arquivo de teste: `mod/src/test/java/br/com/dbu/experimental/forge/SaveRecoverySelfTest.java`.
- Arquivo alterado: `mod/src/main/java/br/com/dbu/experimental/forge/SaveRecovery.java`.
- Configuração: `mod/build.gradle`.

## Resultado e limites

A correção e o teste foram gravados na branch experimental. A consulta de execuções GitHub Actions para o commit `f2f8c3342a03835892532e4b4239bee454b561eb` com evento `push` retornou lista vazia. Portanto, **não há build nem teste executado confirmado nesta rodada**.

A suíte deve ser executada com `./gradlew :mod:check` (ou o comando equivalente do workflow existente). O teste cobre a decisão da guarda, mas ainda não simula leitura de `.dat_old`, cópia de backup, recuperação de relíquias ou reconexão em servidor Forge.

## Próxima validação

- DEVOPS: confirmar por que o push não produziu workflow run e disparar o workflow permitido na branch.
- SENTINEL: executar `SaveRecoverySelfTest` e as regressões existentes.
- PHOENIX/VAULT: só avançar para tornar `keep()` verificável após teste de falha de cópia.
- OMEGA: repetir a suíte em execução separada.
- ARGUS: verificar preservação de dados não-DBU e ausência de mutação em saves reais.

**Aceite:** build verde; cinco asserções aprovadas; teste de integração Forge demonstrando que dados de terceiros permanecem intactos e que o perfil DBU é recuperado apenas quando ausente; backup com falha impede fluxo destrutivo.

Nenhuma alteração em `main`, nenhum merge, publicação ou monetização, nenhum acesso ou alteração a saves reais. Nenhum código DMZ/DBC utilizado.
