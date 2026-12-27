# TX161 — pipeline manual para validação Forge isolada (27/12/2026)

## Objetivo
Criar um caminho reproduzível de validação para o código experimental TX158 sem iniciar execuções automaticamente nem consumir minutos/recursos sem ação deliberada do fundador.

## Base e isolamento
- Base: TX160, commit `bb82137edb05b09a5c64d229ae4b53ef0179c3b4`.
- Branch: `lab/tx161-manual-forge-ci-validation-20261227`.
- O workflow só aceita `workflow_dispatch`; não dispara em push, pull request ou agenda.
- Permissões: `contents: read`.
- Não publica artefatos, não faz deploy, não envia JAR para release e não altera `main`.

## Arquivo adicionado
- `.github/workflows/dbu-experimental-forge-validation.yml`

## O que a execução manual fará
1. Checkout da branch selecionada.
2. Configurar Temurin JDK 17.
3. Registrar versões Java/Javac e Gradle Wrapper.
4. Executar `./gradlew --no-daemon --stacktrace clean build`, que também aciona as seis suítes Java ligadas ao `check`.
5. Executar `./gradlew --no-daemon --stacktrace runGameTestServer` para a suíte Forge/GameTests.

## Evidência e limites
- Arquivo workflow e documentação: registrados no GitHub.
- Workflow não foi disparado nesta rodada, para respeitar a restrição de zero gastos/consumo não solicitado e porque não há aprovação explícita para iniciar uma execução hospedada.
- Build, GameTests, cliente Minecraft e servidor dedicado: NOT RUN nesta rodada.
- A existência do workflow não é evidência de build aprovado.

## Próximo responsável e critério de aceite
- Fundador: pode iniciar manualmente o workflow na aba Actions da branch experimental.
- FORGE/DEVOPS: acompanhar a execução e preservar logs.
- SENTINEL/OMEGA: conferir explicitamente o resultado do GameTest TX158 e regressões.
- ARGUS: auditar o run ID, commit testado e logs.
- Aceite: workflow concluído com sucesso no commit correto, build PASS, novo GameTest TX158 explicitamente descoberto e PASS, e seis suítes Java PASS.

## Segurança
Branch laboratorial apenas. Sem merge, publicação, release, monetização, alteração de instalação principal ou save real. Texturas e demais assets permanecem fora do escopo.
