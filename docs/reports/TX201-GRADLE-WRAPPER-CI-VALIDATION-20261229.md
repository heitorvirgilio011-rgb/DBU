# TX201 — Validação oficial do Gradle Wrapper via CI (29/12/2026)

## Objetivo
Criar uma verificação independente da integridade de todos os arquivos `gradle-wrapper.jar` sem executar Gradle, Forge ou scripts do projeto.

## Base e isolamento
- Branch: `lab/tx201-wrapper-validation-ci-20261229`
- Base TX200: `0dfe8a00501667d8d9707fe9d50532fec3f4e102`
- Commit do workflow: `01784e2d5373894ae27a5f98c9e7e53353abe086`
- Arquivo: `.github/workflows/gradle-wrapper-validation.yml`
- Repositório confirmado como público; a ação usa runner GitHub-hosted sem configurar serviço pago externo.

## Implementação
Workflow usa:
- `actions/checkout@v6`
- `gradle/actions/wrapper-validation@v6`

Gatilhos: push apenas nesta branch experimental e execução manual (`workflow_dispatch`). Permissão mínima: `contents: read`.

A ação oficial verifica checksums de todos os Wrapper JARs no repositório e falha para binários não reconhecidos. Ela não executa `./gradlew`, não compila o mod e não inicia Minecraft.

## Fontes oficiais consultadas em 29/12/2026
- Gradle Wrapper validation: https://github.com/gradle/actions/blob/main/docs/wrapper-validation.md
- Gradle actions: https://github.com/gradle/actions
- Gradle release checksums: https://gradle.org/release-checksums/
- Forge 1.20.1 downloads: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

A tabela oficial lista Gradle 9.8.2 Wrapper JAR SHA-256:
`3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.
Gradle recomenda verificar o Wrapper antes de executar build scripts. A versão Recommended/Latest do Forge 1.20.1 consultada permanece 47.4.32, publicada em 18/12/2026.

## Resultado e limites
- Branch e workflow gravados no GitHub: CONFIRMADO.
- Execução do workflow: ainda não apareceu na consulta de runs associadas ao commit; portanto NOT CONFIRMED / aguardando CI.
- Build Gradle: NOT RUN.
- Testes Java: NOT RUN.
- Inicialização Forge/cliente/servidor: NOT RUN.
- JAR: NÃO PRODUZIDO.

O bloqueio anterior permanece até a ação oficial confirmar que o Wrapper JAR é reconhecido. Não se deve executar o Wrapper atual antes dessa validação. A action de wrapper-validation é uma etapa de segurança, não substitui build/testes nem prova a compatibilidade do ForgeGradle.

## Próximo responsável funcional
AEGIS/SANDBOX: acompanhar resultado do workflow.
Se PASS: inspecionar build scripts e resolver validação local do JDK17; só então autorizar build isolado.
Se FAIL: manter bloqueio, registrar o hash rejeitado e substituir o binário somente por artefato oficial verificado.
FORGE/SENTINEL/OMEGA/ARGUS: build, seis suites, regressão e auditoria apenas após liberação.

## Critério de aceite
A execução do workflow deve concluir SUCCESS com wrapper-validation PASS; depois, um executor JDK17 precisa produzir log completo de build, seis suites, JAR e SHA-256, seguido de inicialização real em instância descartável.

Sem merge, sem PR, sem alteração de main, sem saves reais, sem publicação/monetização e sem gastos.
