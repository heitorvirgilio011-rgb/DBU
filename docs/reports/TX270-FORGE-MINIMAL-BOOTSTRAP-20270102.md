# TX270 — Forge project bootstrap

Data: 2027-01-02
Branch: `lab/tx270-forge-minimal-project-20270102`
Base: `lab/tx269-forge-workspace-preflight-20270102`

## Setores e funções
- Engenharia / CODEX + NEXUS: entrypoint mínimo do mod.
- Infraestrutura / FORGE + DEVOPS + SANDBOX: workflow de build isolado.
- Qualidade / SENTINEL: build como gate verificável; ARGUS ainda não auditou.

## Descoberta importante na leitura do último registro
A inspeção direta da branch-base TX269 encontrou arquivos Gradle que o relatório TX269 descrevia como ausentes:
- `build.gradle` (blob SHA `c914194e62f7924e98cf864a4897281091223d8d`);
- `settings.gradle` (blob SHA `94909fd17a5ded1fbd7fcbf9b25716ad9a14dbfe`);
- `gradle.properties` (blob SHA `bdfb5c5515e712f33fb56a7e41cf0eb019568403`);
- `src/main/resources/META-INF/mods.toml` (blob SHA `6a38bc1ae19522bca56e6f803861023ddb7928fb`).

Os quatro blobs são idênticos entre TX269 e TX270; portanto, não foram criados nesta rodada. O relatório anterior precisa ser corrigido: existia configuração Gradle Forge e metadados, embora ainda não houvesse entrypoint Java e evidência de build.

## Alterações efetivamente feitas nesta rodada
1. Criada a branch isolada `lab/tx270-forge-minimal-project-20270102` a partir de TX269.
2. Adicionado `src/main/java/br/com/envisiongames/dbu/DBU.java`, entrypoint mínimo com `@Mod("dbu")`.
3. Adicionado `.github/workflows/tx270-forge-build.yml`, com Java 17, Gradle 8.1.1, `gradle --no-daemon clean build` e upload de JAR por 7 dias.
4. Mantida a configuração Gradle e os metadados herdados sem alteração.

Commits relevantes:
- Entry point: `92b4cf8bd46e523067c5a6a67aa8428ee2355620`
- Workflow: `a52634cbd11d41d9241f1a5bc83514d787212f03`

## Validação
- Branch e arquivos foram consultados novamente pela integração GitHub.
- O entrypoint e o workflow existem na branch.
- A consulta de workflow runs para o commit do workflow retornou lista vazia neste momento.
- Não há evidência de build executado, JAR, hash SHA-256 de artefato ou inicialização de servidor.
- A existência do workflow não é prova de compilação.

## Bloqueios e próximos passos
- Verificar se GitHub Actions está habilitado e se o workflow aparece na aba Actions.
- Se não houver execução automática, disparar manualmente o workflow `TX270 Forge 1.20.1 Build`.
- O Gradle Wrapper não foi confirmado nesta rodada; o workflow usa Gradle 8.1.1 instalado no runner. Para build reproduzível local, adicionar wrapper gerado por distribuição oficial e conferir os checksums.
- Após build verde, obter artefato, registrar SHA-256 e então executar servidor Forge descartável separado.

## Critério de aceite
Build Forge verde em Java 17, JAR experimental com SHA-256 e inicialização do servidor descartável comprovada por log. Nenhum merge em main.

## Segurança e governança
Nenhum save real foi acessado; nenhuma instalação principal alterada; nenhum código DMZ/DBC copiado; nenhuma publicação ou monetização; texturas continuam exclusivas do fundador.

Status: **bootstrap mínimo e workflow registrados; build Forge ainda NOT RUN / sem evidência de execução. Gate 2 parcial.**
