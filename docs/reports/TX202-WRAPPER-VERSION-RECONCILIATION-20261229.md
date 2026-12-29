# TX202 — Reconciliação da versão real do Gradle Wrapper (29/12/2026)

## Resultado decisivo
A execução oficial `gradle/actions/wrapper-validation@v6` no GitHub Actions concluiu SUCCESS e identificou explicitamente o hash:
`cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`.

A tabela oficial de checksums Gradle associa esse hash ao Wrapper JAR do Gradle 8.8 (também compartilhado por 8.7), não ao Gradle 9.8.2. Portanto, a conclusão anterior de que o arquivo seria desconhecido/adulterado estava errada: ele é um Wrapper oficial conhecido, porém está fora de versão em relação ao `distributionUrl` configurado para Gradle 9.8.2.

## Evidência de execução real
- Repositório: `heitorvirgilio011-rgb/DBU` (visibilidade pública confirmada pelo conector GitHub).
- Branch: `lab/tx201-wrapper-validation-ci-20261229`.
- Workflow commit: `01784e2d5373894ae27a5f98c9e7e53353abe086`.
- Workflow run ID: `52501729288`.
- Job ID: `162425069173`.
- Conclusão: `success`.
- Log do job: ação oficial imprimiu `✓ Found known Gradle Wrapper JAR files` e listou o hash `cb0da...` em `mod/gradle/wrapper/gradle-wrapper.jar`.
- A execução ocorreu em runner GitHub-hosted Ubuntu 26.04; apenas checkout e validação de checksum foram executados. Nenhum Gradle/Forge foi invocado.

## Referências públicas consultadas em 29/12/2026
- Checksums oficiais Gradle: https://gradle.org/release-checksums/
- Resultado oficial Gradle Actions: https://github.com/gradle/actions/blob/main/docs/wrapper-validation.md
- Log do job registrado pelo GitHub Actions: run `52501729288`, job `162425069173`.

A lista oficial mostra para Gradle 9.8.2 o Wrapper JAR SHA-256:
`3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.
O Wrapper atual não coincide com 9.8.2, mas foi aceito pela ação como Wrapper Gradle oficial conhecido. A classificação correta é **versão desalinhada, não hash desconhecido**.

## Próximo passo
Na próxima branch experimental, alinhar o Wrapper JAR à versão 9.8.2 por meio de artefato oficial Gradle e verificar novamente com a ação oficial. Não executar o Wrapper atual para regenerá-lo. Só depois da validação e inspeção estática de scripts/dependências, testar `./gradlew --version` e `build` num executor isolado com JDK 17.

## Escopo de validação
- Integridade/proveniência do Wrapper: PASS (hash reconhecido como oficial).
- Correspondência Wrapper 9.8.2: FAIL (hash do JAR corresponde a 8.8, enquanto properties solicita 9.8.2).
- Gradle build: NOT RUN.
- Seis suítes: NOT RUN.
- Forge client/server: NOT RUN.
- JAR do mod: NÃO PRODUZIDO.

Sem merge, sem PR, sem alteração em `main`, sem saves reais, sem publicação/monetização e sem gastos.
