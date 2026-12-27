# TX158 — correção de validação estrita do perfil NBT (27/12/2026)

## Escopo
Correção isolada no branch `lab/tx158-profilestore-required-field-fix-20261227`, baseada no código experimental TX155. Nenhuma alteração em `main`, nenhum merge e nenhum acesso a saves reais.

## Defeito reproduzido por inspeção
`ProfileStore.read` chamava `getBoolean("mentalSkipped")`, mas não exigia que a chave existisse como TAG_BYTE. Em NBT, uma chave ausente retorna `false`. Assim, um perfil incompleto podia ser classificado como VALID e regravado com um valor padrão silencioso, em vez de entrar no estado PROTECTED.

## Correção
- Incluído `mentalSkipped` na lista de campos obrigatórios TAG_BYTE em `ProfileStore.read`.
- Adicionado GameTest `campoObrigatorioAusenteProtegePerfil`: cria perfil válido, remove a chave, exige PROTECTED, exige que `ProfileStore.write` recuse sobrescrever e confirma que o campo ausente não foi recriado pela recusa.

## Arquivos alterados
- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStore.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStoreGuardGameTests.java` (novo)
- `docs/reports/TX158-PROFILESTORE-STRICT-NBT-FIX.md` (este relatório)

## Evidência e limites
- Revisão estática dos arquivos TX155: concluída.
- Patch e teste de regressão: registrados nesta branch.
- Compilação Gradle, GameTests Forge e inicialização do Minecraft nesta execução: NOT RUN. O executor anterior não possui JDK 17 e não consegue resolver GitHub por DNS; a alteração não é declarada compilada.
- Nenhum teste de jogo ou servidor foi executado nesta rodada.

## Próximos responsáveis e aceite
- FORGE/SANDBOX: executar `cd mod && ./gradlew build` com JDK 17.
- SENTINEL/OMEGA: executar `./gradlew runGameTestServer` e confirmar o novo teste, além da regressão existente.
- ARGUS: revisar separadamente o diff e a evidência.
- Critério de aceite: build PASS, novo GameTest PASS, conjunto de GameTests sem regressões e log anexado.

## Segurança
A mudança é restritiva: perfil com campo obrigatório ausente passa a ser protegido contra leitura/escrita destrutiva. Não modifica formato/versão de saves válidos nem migra dados. A branch permanece experimental; integração depende de parecer e aprovação do fundador.
