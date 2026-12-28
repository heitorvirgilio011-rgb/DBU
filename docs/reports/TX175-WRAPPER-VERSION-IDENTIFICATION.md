# TX175 — Identificação da versão real do Gradle Wrapper

Data: 2026-12-28
Base: `lab/tx173-tx155-wrapper-integrity-20261228`
Arquivo auditado: `mod/gradle/wrapper/gradle-wrapper.jar`

## Correção do diagnóstico TX174

O SHA-256 calculado no TX174 foi:

`cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`

A consulta atual à tabela oficial de checksums do Gradle confirma que esse hash corresponde ao **Gradle Wrapper JAR 8.8** (e também consta para 8.7), não ao Wrapper 9.8.2.

O hash oficial do Wrapper JAR 9.8.2 é:

`3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`

Portanto, a divergência não é evidência de adulteração: ela identifica uma inconsistência de versão entre o Wrapper JAR 8.8 presente no repositório e a distribuição 9.8.2 configurada em `gradle-wrapper.properties`.

Fonte primária consultada em 2026-12-28:
https://gradle.org/release-checksums/

## Decisão de segurança

- TX174 fica corrigida: não classificar o arquivo como desconhecido ou suspeito.
- Ainda não executar o Wrapper: primeiro alinhar os dois componentes em branch experimental.
- Não regenerar o Wrapper usando o próprio Wrapper não alinhado.
- A próxima alteração deve substituir o JAR por um Wrapper oficial 9.8.2 obtido de distribuição oficial verificada, ou alinhar a distribuição à versão 8.8 somente após compatibilidade do build.gradle/ForgeGradle ser demonstrada.
- Nenhuma alteração em main, nenhum merge, nenhum save real, nenhuma publicação ou gasto.

## Evidências separadas

- Hash do arquivo no Git: calculado na TX174 a partir do conteúdo Base64.
- Identificação da versão: comparação com a tabela oficial de checksums Gradle.
- Build Forge: NÃO EXECUTADO.
- Teste Minecraft/servidor: NÃO EXECUTADO.

## Próximo responsável e aceite

TOOLSMITH + AEGIS: obter Wrapper JAR 9.8.2 de origem oficial e conferir SHA-256 antes de propor substituição.
CODEX: verificar compatibilidade do Gradle 9.8.2 com plugins e build scripts atuais.
FORGE: somente depois da aprovação de integridade, executar `./gradlew --version` em JDK 17 e depois build limpo.

Aceite: hash do Wrapper JAR e distribuição configurada correspondentes à mesma versão oficial; inspeção dos scripts de build concluída; logs reais preservados.
