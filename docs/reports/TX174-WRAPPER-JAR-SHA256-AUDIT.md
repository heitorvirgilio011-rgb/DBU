# TX174 — Auditoria SHA-256 do Gradle Wrapper JAR

Data: 2026-12-28
Base auditada: branch `lab/tx173-tx155-wrapper-integrity-20261228`
Arquivo: `mod/gradle/wrapper/gradle-wrapper.jar`
Git blob SHA: `e6441136f3d4ba8a0da8d277868979cfbc8ad796`

## Resultado

O arquivo foi lido pelo conector GitHub em Base64, decodificado localmente em memória e submetido a SHA-256. Tamanho decodificado: 43.453 bytes. SHA-256 calculado: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`.

A página oficial de checksums do Gradle lista para o Gradle 9.8.2 Wrapper JAR o SHA-256 `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`. Os valores não coincidem.

## Interpretação e limites

- A integridade do ZIP de distribuição Gradle 9.8.2 configurada na TX173 permanece correta; esse é um checksum diferente do Wrapper JAR.
- O Wrapper JAR presente no repositório não corresponde ao hash oficial publicado para o Wrapper JAR 9.8.2.
- Não substituí o binário, não executei o Wrapper, não fiz build e não produzi JAR do mod.
- A auditoria é reprodutível a partir do conteúdo Base64 do arquivo e do checksum oficial independente.
- O desvio pode indicar Wrapper JAR de outra versão ou arquivo alterado; não prova, por si só, intenção maliciosa.

## Ação recomendada

AEGIS/TOOLSMITH devem obter o Wrapper JAR oficial da distribuição 9.8.2, verificar o SHA-256 `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98` antes de qualquer substituição, e só então propor uma atualização na branch experimental. Não executar builds até essa validação.

## Critério de aceite

O SHA-256 do arquivo no branch deve coincidir byte a byte com o checksum oficial independente. Em seguida, testar `./gradlew --version` com JDK 17, depois build limpo. Nenhum merge em main, publicação, gasto ou acesso a saves reais.
