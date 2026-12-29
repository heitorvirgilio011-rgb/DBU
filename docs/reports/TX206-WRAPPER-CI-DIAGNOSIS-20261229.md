# TX206 — Diagnóstico e correção do gate de Wrapper (29/12/2026)

## Escopo
Frente B / Infraestrutura e Qualidade. Inspecionar a execução TX205, identificar a causa do bloqueio e corrigir somente a pipeline na branch experimental. Nenhuma alteração em `main`, nenhum merge, nenhum save real, nenhuma publicação.

## Evidência da execução TX205
- Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52532367332
- Job: `forge-build`, ID `162528840348`
- Resultado: `failure`
- JDK configurado: Temurin 17.0.21+2 (setup-java concluído).
- Gradle Wrapper Validation: sucesso; o validador oficial reconheceu o Wrapper JAR como conhecido.
- Etapa que falhou: comparação SHA-256 do Wrapper JAR contra o checksum do Wrapper JAR Gradle 9.8.2.
- SHA-256 observado no log: `cb0da6751c2b753a16ac168bb354870ebb1e162e9083f116729cec9c781156b8`.
- SHA-256 exigido erroneamente pela etapa: `3b8a25775a69158b5ad2b1d17a80a88dc7b40a352a73eb27d06c612a7ce68e98`.
- Consequência: Gradle `--version`, build e seis suítes foram ignorados; nenhum JAR foi produzido.

## Interpretação corrigida
O validador oficial reconheceu o Wrapper atual como um artefato Gradle conhecido. O erro foi a pipeline exigir que o Wrapper JAR correspondesse byte a byte ao JAR da versão 9.8.2, embora a distribuição selecionada seja verificada separadamente por `distributionSha256Sum`. A documentação do Gradle distingue a validação do Wrapper JAR e a validação do ZIP de distribuição. Não há evidência de adulteração.

A documentação oficial do ForgeGradle 7.0 informa requisito mínimo Gradle 9.3.0; portanto Gradle 9.8.2 satisfaz esse mínimo. Fonte: https://forums.minecraftforge.net/topic/159809-forgegradle-70/ e https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/runtime-environment-check/src/main/java/net/minecraftforge/gradle/internal/ForgeGradlePluginEntry.java

## Correção aplicada na pipeline
Arquivo: `.github/workflows/tx205-forge-build.yml`
- Removida a comparação indevida do Wrapper JAR com o checksum específico de 9.8.2.
- Mantida a ação oficial `gradle/actions/wrapper-validation@v4`, que passou no run TX205.
- Adicionada verificação literal de `distributionUrl` e `distributionSha256Sum` em `mod/gradle/wrapper/gradle-wrapper.properties`.
- A compilação e os testes só poderão ser avaliados após a nova execução.

## Estado e aceite
- TX205: falha reproduzida e diagnosticada.
- Correção da pipeline: commitada na branch experimental.
- Nova execução: aguardando/necessita confirmação via Actions.
- Build Forge: ainda não executado com sucesso.
- Seis suítes: não executadas.
- JAR: não produzido.
- Inicialização no Minecraft: não testada.

Critério de aceite: nova execução confirma Wrapper válido, checksum da distribuição fixada, `./gradlew --version` mostra 9.8.2, `clean build` termina com sucesso, seis suites passam, JAR(s) e SHA-256 são preservados como artefato. Inicialização do cliente em instância descartável permanece uma etapa separada.

## Responsáveis funcionais
- JARVIS: integração e decisão de sequência.
- FORGE / DEVOPS: build e pipeline.
- AEGIS: segurança de Wrapper e distribuição.
- CODEX: compatibilidade Gradle/ForgeGradle.
- SENTINEL: suítes.
- PHOENIX: correção de falhas reproduzíveis.
- OMEGA: regressão independente após build.
- ARGUS: auditoria das evidências.

## Próxima rodada
Observar a nova execução da pipeline corrigida. Se o Gradle iniciar, avaliar a compatibilidade real de ForgeGradle e compilar. Se falhar, registrar o primeiro erro de build concreto e corrigir somente a causa reproduzida.
