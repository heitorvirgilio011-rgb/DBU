# TX195 — Reconciliação do checksum do Gradle Wrapper

Data: 2026-12-29 (BRT)
Base: TX194 / `8e5ea48e93aa39976786aefe3279fd3c922011d0`
Branch: `lab/tx195-gradle-wrapper-checksum-reconcile-20261229`
Setores: Engenharia / Infraestrutura / Segurança de build
Escopo: reconciliar a configuração do Wrapper no ramo TX194 com a evidência prévia TX170; sem executar Wrapper ou build.

## 1. Achado verificável

A TX194 foi criada a partir da linha TX193/TX155. A leitura direta de `mod/gradle/wrapper/gradle-wrapper.properties` nessa linhagem mostrou Gradle 9.8.2-bin.zip sem `distributionSha256Sum`.

Entretanto, a TX170 já havia adicionado o checksum oficial na branch separada `lab/tx170-gradle-distribution-checksum-20261228`. A proteção existia no repositório, mas não foi carregada para a linhagem TX193/TX194.

Isto é uma divergência entre branches, não uma falha do checksum nem uma prova de build quebrado.

## 2. Correção experimental aplicada

Foi criada esta branch a partir do commit TX194:
`8e5ea48e93aa39976786aefe3279fd3c922011d0`

Arquivo alterado:
`mod/gradle/wrapper/gradle-wrapper.properties`

Propriedade adicionada:
`distributionSha256Sum=21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`

Fonte primária consultada nesta rodada:
https://gradle.org/release-checksums/

A página oficial lista esse valor para `gradle-9.8.2-bin.zip`. A documentação oficial informa que `distributionSha256Sum` faz o Wrapper abortar se os bytes baixados não corresponderem ao SHA-256 esperado:
https://docs.gradle.org/current/userguide/securing_build_tool.html

## 3. Evidência GitHub

- Branch criada: `lab/tx195-gradle-wrapper-checksum-reconcile-20261229`.
- Commit da atualização: `a1469bd3606ee2fdb164ddeba8d9a38ccc621cc1`.
- Blob novo do arquivo: `054d7e0fe441aec189eb0f2d01c5fcd839402d7f`.
- Leitura posterior do arquivo na própria branch TX195 confirmou a propriedade e o valor exatos.
- A alteração ficou restrita ao arquivo de configuração do Wrapper nesta branch experimental.

## 4. O que esta rodada NÃO comprovou

- O SHA-256 dos bytes locais de `gradle-wrapper.jar` não foi calculado nem comparado.
- A distribuição ZIP não foi baixada nesta sessão.
- O Wrapper não foi executado.
- `clean build`, seis suítes, GameTests, cliente e servidor: NOT RUN.
- Nenhum JAR ou hash de JAR foi produzido.

O checksum adicionado protege a distribuição ZIP quando o Wrapper a baixar. Ele não substitui a verificação independente do próprio Wrapper JAR.

## 5. Próximos responsáveis e aceite

- AEGIS/DEVOPS: comparar o SHA-256 real de `mod/gradle/wrapper/gradle-wrapper.jar` com o valor oficial Gradle 9.8.2: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.
- SANDBOX: prover checkout e executor isolado; não usar runner pago.
- FORGE: após validação do Wrapper JAR, executar `./gradlew --version` e `./gradlew clean build --no-daemon`, guardando logs integrais.
- SENTINEL/OMEGA: confirmar as seis suítes.
- ARGUS: auditar os hashes e resultados independentemente.
- CODEX: revisar pinagem dos plugins dinâmicos apenas após build real.

Aceite: Wrapper JAR validado, distribuição verificada pelo Wrapper, seis suítes PASS, build PASS, JAR e SHA-256 registrados e repetição em checkout limpo.

## 6. Proteções

Nenhuma alteração em `main`, nenhum merge/PR, nenhum workflow ou runner iniciado, nenhum gasto, save real, instalação principal ou servidor real acessado. Sem código ou assets de DBC/DMZ. Sem publicação ou monetização. Texturas permanecem exclusivas do fundador.

## Estado

**TX195: reconciliação do checksum da distribuição aplicada e relida no GitHub.**
**Build e testes: NOT RUN.**
**Gate 2: PENDENTE.**
