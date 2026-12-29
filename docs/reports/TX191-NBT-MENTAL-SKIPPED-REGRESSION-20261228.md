# TX191 — Regressão de validação NBT: mentalSkipped

Data: 2026-12-28
Base: `lab/tx155-codigo-mod-20261227`
Branch: `lab/tx191-nbt-mental-skipped-regression-20261228`
Escopo: corrigir a validação de esquema NBT do perfil experimental e adicionar teste executável à tarefa `check`.

## Achado reproduzível por inspeção

Em `ProfileStore.read()`, `mentalSkipped` era lido com `getBoolean`, mas não constava na lista de campos byte validados. No NBT, leitura de tipo ausente/incompatível pode produzir valor default; isso permitia aceitar um perfil incompleto sem classificá-lo como PROTECTED.

## Alteração

- Extraída a validação de tipos para `ProfileStore.hasExpectedTypes(CompoundTag)`.
- Incluído `mentalSkipped` na lista de campos obrigatórios TAG_BYTE.
- `read()` agora retorna PROTECTED se qualquer campo obrigatório estiver ausente ou com tipo incorreto.
- Criada `ProfileStoreSelfTest` com quatro verificações: perfil completo aceito; campo ausente rejeitado; tipo incorreto rejeitado; outro campo com tipo incorreto rejeitado.
- Registrada a suíte na lista de JavaExec que compõe `check`.

## Arquivos alterados

- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStore.java`
- `mod/src/test/java/br/com/dbu/experimental/forge/ProfileStoreSelfTest.java`
- `mod/build.gradle`

## Evidência GitHub

Commit final: `c0da1aed2ecd2b6ed5f21bc2c6b06544d9574def`

Arquivos foram relidos após os commits e conferidos: helper inclui `mentalSkipped`; os casos de ausência e tipo incorreto existem; a suíte está conectada a `check`.

Workflow runs para o commit (evento push): zero retornados.

## Limites da validação

- Teste Java/Gradle: NOT RUN nesta rodada.
- Forge/GameTest/servidor: NOT RUN.
- Save/relog/crash recovery: NOT RUN.
- JAR/SHA-256: não produzido.
- A mudança é uma correção preventiva baseada em inspeção estática; o teste foi escrito, mas ainda não foi executado. Não declarar PASS de teste.

## Próximos responsáveis e aceite

- FORGE/DEVOPS: executar `./gradlew clean check build --no-daemon --stacktrace` com JDK 17.
- SENTINEL: confirmar a nova suíte e as seis suítes existentes.
- PHOENIX: se a suíte falhar, reproduzir a falha antes de corrigir com VAULT.
- OMEGA: repetir regressão em execução independente.
- ARGUS: conferir logs, commit e hashes.

Aceite: build concluído; `ProfileStoreSelfTest` e suítes anteriores PASS; depois GameTest/servidor descartável para validar leitura real e recuperação.

## Proteções

Branch experimental isolada. Sem merge, sem alteração em main, sem saves reais, sem instalação principal, sem publicação ou gastos. Nenhum código/ativo de DMZ/DBC utilizado. Texturas continuam exclusivas do fundador.
