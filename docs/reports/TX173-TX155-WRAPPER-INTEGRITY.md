# TX173 — Integridade do Gradle Wrapper na fonte TX155

Data: 2026-12-28
Base: `a7959ad2189587ff7d22974c796dd044ecc0332f`
Branch: `lab/tx173-tx155-wrapper-integrity-20261228`

## Escopo
Corrigir somente a configuração da distribuição Gradle no laboratório TX155. Nenhum código Java, dependência ForgeGradle, save ou arquivo da branch principal foi alterado.

## Evidência de origem
A leitura direta de `mod/gradle/wrapper/gradle-wrapper.properties` na TX155 mostrou Gradle 9.8.2 com `validateDistributionUrl=true`, mas sem `distributionSha256Sum`.

A lista oficial de checksums do Gradle informa para `gradle-9.8.2-bin.zip`:
`21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`.

## Alteração
Foi adicionada a propriedade `distributionSha256Sum` com o valor acima em `mod/gradle/wrapper/gradle-wrapper.properties`.

## Limites de validação
- A alteração foi escrita no GitHub e o commit retornado pela API.
- Não foi executado Gradle nesta rodada.
- O SHA-256 do próprio `gradle-wrapper.jar` ainda não foi calculado.
- Não houve build limpo, JAR, inicialização cliente ou teste de servidor.
- O valor de checksum é para a distribuição binária 9.8.2; não é o checksum do Wrapper JAR.

## Próximo aceite
1. Calcular SHA-256 do `gradle-wrapper.jar` da TX155 e comparar com o valor oficial.
2. Executar `./gradlew --version` em executor JDK 17 sem cache.
3. Executar `./gradlew clean build` sem cache e arquivar logs.
4. Repetir seis suítes e GameTests; OMEGA e ARGUS devem validar separadamente.

## Responsáveis funcionais
AEGIS: integridade do Wrapper; DEVOPS/SANDBOX: executor; FORGE: build; SENTINEL: testes; OMEGA: regressão independente; ARGUS: auditoria.

Nenhum merge, publicação, monetização, gasto ou alteração em main.