# TX190 — Auditoria do adaptador real de persistência Forge

Data: 2026-12-28
Branch: `lab/tx190-forge-persistence-adapter-audit-20261228`
Base: `lab/tx189-persistence-atomicity-contract-20261228`
Escopo: inspeção estática dos adaptadores Forge e do fluxo de recuperação na branch TX155. Sem alteração de código de produto, sem execução de Minecraft/Forge, sem acesso a saves reais.

## 1. Correção da lacuna registrada em TX189

A TX189 dizia que o caminho concreto do adaptador Forge ainda não havia sido localizado. Nesta rodada, a inspeção direta da árvore da branch `lab/tx155-codigo-mod-20261227` localizou:

- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStore.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/SaveRecovery.java`
- `mod/src/main/java/br/com/dbu/experimental/core/PropertyProfileStore.java`

Portanto, existe adaptador real no Forge. A lacuna correta não é “adaptador ausente”; é “atomicidade durável e recuperação de falhas ainda não demonstradas”.

## 2. Evidências e comportamento observado

### ProfileStore.java (Forge)

- Armazena os dados sob `Player.PERSISTED_NBT_TAG`, com chave isolada `dbu2_experimental_v1`.
- `read()` distingue `ABSENT`, `VALID` e `PROTECTED`.
- Verifica tipos NBT dos campos principais e compara `version` com `PlayerProfile.SAVE_VERSION`.
- Bloqueia escrita quando encontra dados DBU presentes mas inválidos/futuros.
- `write()` monta um CompoundTag completo e substitui apenas a chave DBU dentro do compound persistente do jogador; em seguida envia estado pela rede.

Limite: `write()` altera o NBT persistente em memória. O arquivo do jogador é efetivamente gravado pelo ciclo de salvamento do Minecraft. A inspeção não prova flush durável no momento da recompensa, atomicidade entre TP e marcador no disco, nem comportamento em queda abrupta.

### SaveRecovery.java

- Inspeciona o arquivo `.dat` e a cópia `.dat_old`.
- Se o arquivo principal não puder ser lido como NBT, preserva cópias com sufixos `.dbu_corrompido` e `.dbu_copia`.
- Recupera apenas chaves `dbu2_*` de `ForgeData/Player.PERSISTED_NBT_TAG`.
- Procura relíquias DBU em `Inventory` e `EnderItems`, sem substituir inventário/posição do jogador.
- Registra recuperação no log.

Limites observados:
1. `keep()` apenas registra erro se a cópia falhar; o chamador não recebe confirmação booleana e o fluxo continua.
2. A recuperação é acionada quando o arquivo principal está ausente ou não pode ser lido como NBT. Um arquivo NBT estruturalmente válido com payload DBU inválido/futuro não aciona a restauração de DBU a partir de `.dat_old`; `ProfileStore` o protege contra sobrescrita, mas não tenta recuperar seletivamente a versão anterior.
3. A inspeção estática não demonstra que o evento `LoadFromFile` ocorre com todos os dados e diretórios disponíveis nas condições esperadas; isso exige GameTest/servidor descartável.
4. Não foi executado teste de crash nem de reconexão nesta rodada.

### PropertyProfileStore.java

É explicitamente um simulador CLI baseado em Properties e movimento de arquivo temporário. Seu comentário declara que o adaptador Forge usa NBT. Não deve ser usado como prova da persistência Forge.

## 3. Inconsistência de validação NBT a testar

Em `ProfileStore.read()`, os campos byte são declarados como `physical`, `mental` e `rewarded`. O campo `mentalSkipped` é lido com `getBoolean`, mas não aparece na lista de validação de tipos. Um valor ausente ou de tipo incorreto pode ser interpretado como false, em vez de classificar o perfil como PROTECTED.

Não corrigido nesta rodada: PHOENIX deve primeiro reproduzir com teste vermelho e o dono do módulo deve corrigir em branch isolada.

## 4. Matriz de testes proposta para próxima rodada

1. NBT válido completo: round-trip de todos os campos, inclusive `mentalSkipped`.
2. NBT com `mentalSkipped` ausente, int/string em vez de byte: leitura deve ser PROTECTED, nunca default silencioso.
3. Arquivo .dat válido, DBU payload inválido e .dat_old com DBU válido: definir e testar política de recuperação seletiva.
4. Cópia de backup falha por permissão/disco: recuperação deve falhar fechada e não alegar sucesso.
5. Reward + TP + flag persistidos, encerrar/reabrir servidor e confirmar uma única recompensa.
6. Crash antes/depois do save do jogador; retry idempotente após login.
7. Duas conclusões concorrentes para mesmo jogador/missão.

## 5. Responsáveis e aceite

- VAULT: dono de ProfileStore/SaveRecovery; definir semântica de snapshot e recuperação seletiva.
- SENTINEL: escrever testes de tipo NBT e recuperação com fixtures descartáveis.
- PHOENIX: reproduzir a falha de `mentalSkipped` com teste vermelho antes de correção.
- SYNAPSE: revisar concorrência e autoridade server-side no commit da recompensa.
- OMEGA: repetir regressões sem reutilizar o mesmo roteiro de execução.
- ARGUS: conferir logs, hashes e arquivos antes/depois.
- CODEX: decidir contrato; fundador aprova mudanças estratégicas.

Aceite: testes automatizados executados; round-trip NBT completo; recovery testado com arquivo principal válido/inválido; reward idempotente após reinicialização e retry; logs e hashes anexados.

## 6. Estado

- Adaptador Forge localizado: CONFIRMADO POR INSPEÇÃO DE CÓDIGO.
- Execução Forge/GameTest: NOT RUN.
- Crash/relog/servidor: NOT RUN.
- JAR/SHA-256: NÃO PRODUZIDO.
- Gate 2: PENDENTE.

## 7. Proteções

Sem merge, alteração de main, publicação, monetização, gastos, instalação principal ou saves reais. Sem código/ativos copiados de DMZ/DBC. Texturas permanecem exclusivas do fundador.
