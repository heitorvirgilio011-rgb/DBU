# TX192 — Auditoria do gatilho de recuperação seletiva de saves

Data: 2026-12-28
Base: `lab/tx191-nbt-mental-skipped-regression-20261228`
Commit-base: `c0da1aed2ecd2b6ed5f21bc2c6b06544d9574def`
Branch: `lab/tx192-selective-save-recovery-audit-20261228`
Escopo: inspeção estática delimitada de `SaveRecovery.onLoad()`; nenhuma alteração no código de produto e nenhum acesso a saves reais.

## Achado principal

Em `mod/src/main/java/br/com/dbu/experimental/forge/SaveRecovery.java`, o início de `onLoad(PlayerEvent.LoadFromFile e)` contém a condição:

```java
if (!(e.getEntity() instanceof ServerPlayer p)
        || p.getPersistentData().contains(Player.PERSISTED_NBT_TAG)) return;
```

A condição encerra a recuperação sempre que o compound persistente do jogador já existe, mesmo que esse compound não contenha a chave DBU `dbu2_experimental_v1`, ou contenha dados DBU inválidos. Isso pode impedir a tentativa de recuperar a chave DBU da cópia `.dat_old` em um cenário no qual outros dados persistentes do jogador foram carregados.

Este é um risco identificado por leitura estática; ainda não foi reproduzido em GameTest/servidor. Antes de corrigir, é necessário confirmar o formato real de `Player.PERSISTED_NBT_TAG` no evento Forge e definir a política para preservar dados de outros mods.

## Achados adicionais mantidos da TX190

1. `keep()` não retorna sucesso/falha; o fluxo pode prosseguir após falha de cópia.
2. A recuperação atualmente é orientada a arquivo principal ausente/ilegível como NBT, não ao caso de NBT estruturalmente válido com payload DBU inválido.
3. A extração de `ForgeData/Player.PERSISTED_NBT_TAG` deve validar a presença e o tipo do compound antes de assumir que há dados recuperáveis.
4. O código faz cópia de relíquias de `Inventory` e `EnderItems`; a prevenção de duplicação dessas relíquias deve ser testada explicitamente antes de ampliar a recuperação.

## Próxima ação técnica

- PHOENIX/SENTINEL: criar fixtures NBT descartáveis para quatro estados: persistente ausente; persistente presente sem chave DBU; chave DBU válida; chave DBU malformada.
- VAULT: definir recuperação seletiva da chave DBU sem substituir dados de outros mods.
- SYNAPSE: verificar se a operação ocorre somente no servidor e em que fase do ciclo de carregamento.
- OMEGA: repetir os cenários com fixtures independentes.
- ARGUS: conferir que os arquivos originais e backups não são sobrescritos.
- CODEX: aprovar o contrato técnico antes de qualquer alteração de implementação.

## Critérios de aceite

- Caso com compound persistente presente, sem chave DBU, e `.dat_old` com chave DBU válida recupera apenas a chave DBU.
- Compound persistente de outros mods permanece byte/logicamente preservado.
- Payload DBU inválido é protegido contra sobrescrita e só é substituído após política explícita de recuperação.
- Falha ao criar backup interrompe a recuperação de forma segura e fica registrada.
- Relíquias não são duplicadas em repetição/relogin.
- Testes automatizados executados em fixtures descartáveis; posteriormente GameTest/servidor isolado.
- Logs, versões e hashes registrados. Sem PASS baseado apenas em inspeção estática.

## Evidência e limites

- TX191 `ProfileStore.java`, `ProfileStoreSelfTest.java` e `mod/build.gradle` foram lidos diretamente no GitHub.
- TX190 `SaveRecovery.java` foi lido diretamente no GitHub.
- A suíte `ProfileStoreSelfTest` contém quatro verificações declaradas, mas o relatório TX191 marca execução como NOT RUN.
- GitHub Actions para o commit TX191 (evento push): zero workflow runs retornados.
- Nenhum Gradle, Forge, cliente Minecraft ou servidor foi executado nesta rodada.
- Nenhum JAR ou SHA-256 de artefato foi produzido.

## Estado

- Risco de gatilho de recuperação: IDENTIFICADO POR INSPEÇÃO ESTÁTICA.
- Reprodução: AGUARDANDO FIXTURES/EXECUTOR.
- Correção: NÃO APLICADA.
- Gate 2: PENDENTE.

## Proteções

Branch experimental isolada. Sem merge, sem alteração em `main`, sem saves reais, sem instalação principal, sem publicação, monetização ou gastos. Nenhum código/ativo de DMZ/DBC utilizado. Texturas permanecem exclusivas do fundador.
