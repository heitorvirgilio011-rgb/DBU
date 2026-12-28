# TX170 — Fixação do checksum da distribuição Gradle

Data: 2026-12-28 (BRT)
Base: TX169 / `lab/tx169-gradle-checksum-baseline-20261227`
Branch: `lab/tx170-gradle-distribution-checksum-20261228`
Frente: B — DEVOPS / AEGIS / FORGE
Escopo: aplicar somente o checksum oficial da distribuição Gradle 9.8.2 no Wrapper experimental. Não executar Wrapper ou build.

## Alteração aplicada

Arquivo: `mod/gradle/wrapper/gradle-wrapper.properties`
Blob anterior: `d4fc8e0f901738d2b60c3bde93d1859c36636cfe`
Blob novo: `054d7e0fe441aec189eb0f2d01c5fcd839402d7f`

Propriedade adicionada:
`distributionSha256Sum=21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`

O valor foi conferido na página primária de checksums do Gradle:
https://gradle.org/release-checksums/
A documentação do Gradle recomenda essa propriedade para validar o ZIP da distribuição antes de executar o build:
https://docs.gradle.org/current/userguide/best_practices_security.html

## Verificação realizada

- Criada branch experimental a partir da TX169.
- Atualização do arquivo concluída pela API de conteúdo do GitHub.
- Leitura posterior do mesmo arquivo na branch TX170 confirmou a propriedade e o valor exatos.
- Commit da alteração: `20785393700ba521e2176de57e8de0de45936b17`.
- Consulta de GitHub Actions para o commit, evento push: zero execuções retornadas.

## Limites e pendências

- O checksum local dos bytes de `mod/gradle/wrapper/gradle-wrapper.jar` ainda não foi calculado/comparado.
- A distribuição Gradle não foi baixada pelo executor nesta rodada.
- O Wrapper não foi executado.
- JDK 17/checkout local ainda não foram demonstrados disponíveis no executor.
- Build, JAR, cliente Minecraft e servidor dedicado: NOT RUN.
- A alteração existe somente na branch experimental; nenhum merge ou alteração em `main`.

## Próxima responsabilidade e aceite

AEGIS/DEVOPS: obter uma execução isolada com JDK 17 e comparar o Wrapper JAR local com o SHA-256 oficial antes de executar qualquer Wrapper.
FORGE: somente após essa validação, executar `./gradlew --version` e depois `./gradlew clean build`, preservando logs integrais.
SENTINEL/OMEGA: validar artefato e regressões; ARGUS: auditoria independente.

Critério de aceite: checksum do Wrapper JAR confere com a fonte oficial, distribuição é validada pelo Wrapper, build reproduzível gera JAR com hash e logs identificáveis.

Nenhum save ou instalação real foi acessado. Nenhum runner hospedado foi iniciado, nenhum gasto foi realizado, nenhum código/asset de DBC ou DMZ foi usado. Texturas continuam exclusivas do fundador. Sem publicação ou monetização.
