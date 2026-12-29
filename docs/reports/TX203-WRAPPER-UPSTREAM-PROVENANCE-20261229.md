# TX203 — Verificação independente do run e proveniência upstream do Wrapper (29/12/2026)

## Escopo desta rodada
Reconciliar o estado real da validação TX201 no GitHub Actions e confirmar a origem upstream do candidato de Wrapper Gradle 9.8.2, sem executar o Wrapper ou Gradle.

## Evidências GitHub verificadas nesta rodada
- Issue #38 continua aberta: https://github.com/heitorvirgilio011-rgb/DBU/issues/38
- TX202 commit: 8cb178476ea9b30cfcbef1caedf81926e0b3a571
- TX202 report blob: 51d9e940b47d5dc515e43b70f29059266e9972c7
- TX201 run ID: 52501729288
- TX201 job ID: 162425069173
- Job status: completed
- Job conclusion: success
- Passos: checkout da branch isolada e gradle/actions/wrapper-validation@v6 concluídos com sucesso.
- Artefatos do run: nenhum.
- O evento de push no commit TX202 não retornou workflow runs; a evidência de sucesso pertence especificamente ao run TX201 acima, não ao commit TX202.

## Origem upstream do candidato Gradle 9.8.2
Foi recuperado, em base64, o arquivo gradle/wrapper/gradle-wrapper.jar do repositório gradle/gradle no commit fixado:
dcc5ee0ec88270575344e6afd490f96d96f84ab3

Git Blob SHA retornado pelo GitHub:
9fa7f288283f81eec4952784c271abd7e0938dee

URL:
https://github.com/gradle/gradle/blob/dcc5ee0ec88270575344e6afd490f96d96f84ab3/gradle/wrapper/gradle-wrapper.jar

O conteúdo base64 retornado tem 66084 caracteres, correspondendo a 49563 bytes após decodificação. O Git Blob SHA confirma a identidade do objeto armazenado no Git upstream, mas não é SHA-256 do arquivo. O SHA-256 independente do binário ainda não foi calculado nesta rodada.

Checksum oficial esperado para Gradle 9.8.2 Wrapper JAR:
3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98

## Configuração do laboratório TX202
mod/gradle/wrapper/gradle-wrapper.properties:
- distributionUrl: https://services.gradle.org/distributions/gradle-9.8.2-bin.zip
- distributionSha256Sum: 21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607

Verificador TX200:
tools/verify-gradle-wrapper.sh compara o arquivo local com o checksum acima, mas ainda não foi executado em checkout local.

## Resultado e limites
- Proveniência do Wrapper antigo: PASS, hash conhecido oficial conforme TX202 e CI.
- Workflow TX201: PASS, confirmado diretamente pelo endpoint de jobs e steps.
- Origem upstream do candidato novo: CONFIRMADA por commit fixado e Git Blob SHA.
- SHA-256 independente do candidato: NOT RUN.
- Substituição do binário no DBU: NOT DONE.
- Execução de Gradle: NOT RUN.
- Build Forge, seis suítes, JAR, inicialização cliente/servidor e gameplay: NOT RUN.

## Próximo passo delimitado
Criar uma branch experimental de reconciliação binária, inserir o candidato upstream sem tocar em main, executar gradle/actions/wrapper-validation@v6 e verificar que o hash do JAR corresponde ao checksum oficial 9.8.2. Só então inspecionar scripts de build e habilitar teste de ./gradlew --version/build em executor JDK 17 isolado.

## Segurança e governança
Sem merge, sem alteração em main, sem saves reais, sem publicação/monetização, sem gastos. Nenhum código ou asset de terceiros de gameplay foi incorporado; o único artefato investigado é o Gradle Wrapper oficial necessário à ferramenta de build.
