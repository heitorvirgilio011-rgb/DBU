# TX216 — Auditoria direcionada de recuperação parcial do perfil DBU

**Data:** 2026-12-30  
**Base:** `fb28c8c3de05b2c5b4702d7bf39d6f575669279f`  
**Branch:** `audit/tx216-save-recovery-idempotency-20261230`  
**Escopo:** análise estática delimitada de `SaveRecovery` e `ProfileStore`; sem alteração de código de runtime e sem alegar testes executados.

## Achado reproduzível por inspeção do fluxo

Em `SaveRecovery.onLoad(PlayerEvent.LoadFromFile)`, a guarda inicial é:

```java
if (!(e.getEntity() instanceof ServerPlayer p) || p.getPersistentData().contains(Player.PERSISTED_NBT_TAG)) return;
```

A condição retorna sempre que o compound genérico `ForgeData` do jogador já existe. Esse compound pode existir por dados de Forge ou de outros mods, mesmo quando a chave DBU `dbu2_experimental_v1` está ausente.

Já `ProfileStore.read()` distingue corretamente três estados: `ABSENT`, `VALID` e `PROTECTED`. Logo, a guarda de recuperação não usa a mesma granularidade do contrato de persistência: presença de ForgeData não prova presença de perfil DBU.

**Classificação:** defeito lógico confirmado por inspeção estática da condição; cenário de evento Forge ainda requer fixture/teste para provar impacto em runtime.

## Teste de regressão exigido antes da correção

Fixture de jogador com:
- `ForgeData` presente;
- chave `dbu2_experimental_v1` ausente;
- arquivo principal `.dat` inválido ou ausente;
- `.dat_old` válido contendo somente as chaves DBU que devem ser recuperadas e dados não-DBU que devem permanecer intocados.

Resultado esperado:
1. recuperação DBU não deve ser bloqueada apenas pela presença do compound ForgeData;
2. nenhuma chave não-DBU deve ser substituída;
3. inventário/posição e dados de outros mods não devem ser reconstruídos a partir de um perfil DBU;
4. arquivos originais devem permanecer preservados;
5. falha ao copiar backup deve ser reportada como falha e impedir qualquer fluxo que dependa da cópia.

## Segundo risco confirmado por inspeção

`keep(File from, File to)` captura `IOException`, registra o erro e retorna `void`. O chamador continua sem saber se a cópia de preservação foi concluída. Antes de recuperação destrutiva/automática, a operação precisa expor sucesso/falha e o fluxo deve parar quando a cópia exigida falhar.

O destino de backup usa `REPLACE_EXISTING`; a suíte deve também provar que uma cópia anterior não é silenciosamente substituída sem política explícita de retenção.

## Matriz mínima de testes

| Caso | Resultado exigido | Estado |
|---|---|---|
| ForgeData existe, chave DBU ausente | recuperação DBU ainda avaliada | aguardando fixture Forge |
| ForgeData existe e contém outras chaves | preservar chaves externas | aguardando fixture Forge |
| backup falha por IOException | recuperação dependente interrompida | aguardando teste de falha |
| backup anterior já existe | não sobrescrever sem política explícita | aguardando teste |
| DBU já válido no ForgeData | não restaurar versão antiga sobre estado atual | aguardando teste |
| recompensa após save/reload | segunda conclusão não credita TP | aguardando teste de integração |

## Responsáveis funcionais e aceite

- **VAULT:** fornecer fixtures NBT e abstração de backup testável.
- **SENTINEL:** implementar primeiro o teste que falha para o caso ForgeData presente/DBU ausente.
- **PHOENIX:** corrigir somente após reprodução, junto ao dono de SaveRecovery.
- **OMEGA:** repetir a suíte em branch/checkpoint separado.
- **ARGUS:** conferir hashes dos originais e provar que nenhum dado não-DBU foi alterado.
- **CODEX:** aprovar o contrato final de recuperação.

Aceite: testes reproduzíveis verdes; cópias verificadas; nenhuma sobrescrita de estado DBU válido; nenhuma mutação de dados não-DBU; nenhuma alteração em saves reais.

## Evidência e limites

Arquivos lidos na base TX215:
- `SaveRecovery.java` — blob `443b374b7d43ceb5214b6db0fba0423ebd047b4b`
- `ProfileStore.java` — blob `c75f656920cceda3f4ea788f6377ca159aee0aa5`
- `PlayerProfile.java` — blob `7af98d85b5c3154cd9b35eeac29d14dd3eeb35f1`

Não foram executados testes unitários, GameTests ou servidor nesta rodada. O repositório não apresentou um `PlayerProfileTest.java` no caminho convencional consultado. O resultado desta rodada é revisão estática registrada, não validação de runtime.

Nenhum código de terceiros foi copiado. Nenhum merge, publicação, monetização, alteração em `main`, instalação principal ou save real.
