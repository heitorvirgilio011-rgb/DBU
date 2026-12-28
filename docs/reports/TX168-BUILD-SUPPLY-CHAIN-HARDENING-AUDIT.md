# TX168 — Auditoria de integridade da cadeia de build

Data: 2026-12-27 (BRT)
Base: TX167 / branch lab/tx167-forge-bootstrap-static-compatibility-audit-20261227
Frente: B — DEVOPS / SANDBOX / FORGE / AEGIS
Escopo: leitura de configuração, consulta a fontes oficiais e diagnóstico do executor atual. Nenhuma execução Gradle ou alteração de build.gradle.

## Achados reproduzíveis

1. `mod/gradle/wrapper/gradle-wrapper.properties` fixa a URL em Gradle 9.8.2-bin.zip, mas não contém `distributionSha256Sum`. O arquivo foi recuperado do GitHub nesta rodada (blob SHA `d4fc8e0f901738d2b60c3bde93d1859c36636cfe`).
2. `mod/build.gradle` declara ForgeGradle `[7.0,8)`, faixa dinâmica que pode resolver patches diferentes em builds futuros. A página oficial de downloads ForgeGradle lista 7.0.42 como Latest, publicado em 2026-12-10. Isso sustenta uma proposta para avaliar pin exato em 7.0.42, mas não prova compatibilidade funcional com este projeto: o build ainda não foi executado.
3. O mesmo build declara ForgeAutoRenamingTool `1.1.8+`, outra faixa dinâmica que deve ser tratada separadamente. Não alterei essa dependência nem presumi a versão resolvida.
4. `mod/settings.gradle` fixa Foojay resolver em 1.0.0.
5. `mod/gradle.properties` fixa Minecraft 1.20.1 e Forge 47.4.32.

## Fontes oficiais consultadas em 2026-12-27

- ForgeGradle Latest 7.0.42, publicado 2026-12-10: https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
- Gradle Wrapper: `distributionSha256Sum` valida o ZIP baixado: https://docs.gradle.org/current/userguide/gradle_wrapper.html
- Gradle security guidance: recomenda pin exato do URL e checksum SHA-256 da distribuição: https://docs.gradle.org/current/userguide/securing_build_tool.html
- Forge 1.20.1 Recommended 47.4.32, publicado 2026-12-18: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Diagnóstico real do executor desta rodada

Comandos executados no ambiente isolado:
- `java -version` → OpenJDK 21.0.12.1 (Debian, 64-bit).
- `javac -version` → javac 21.0.12.1.
- `gradle --version` → `gradle: command not found`.
- `df -h .` → overlay 32G, aproximadamente 30G livres.
- Diretório de trabalho não contém checkout do DBU nem JDK 17. O Gradle Wrapper existe no repositório, mas não foi executado.

Conclusão operacional: este executor não atende ao alvo de toolchain JDK 17 e não tem checkout/ambiente pronto. Não executei wrapper, resolução de plugins, build, GameTests, cliente ou servidor. Não existe JAR novo nem hash para reportar.

## Recomendações para CODEX / FORGE / AEGIS

A. Antes de executar qualquer wrapper:
- obter o SHA-256 oficial da distribuição Gradle 9.8.2-bin.zip diretamente da página oficial de checksums;
- comparar o SHA-256 do `gradle-wrapper.jar` do repositório com o checksum oficial da mesma versão;
- registrar os valores e a fonte no relatório.

B. Em branch de hardening separada, avaliar fixar ForgeGradle em 7.0.42 (em vez de `[7.0,8)`) e fixar também a versão exata do Renamer depois de identificar a resolução atual. Não aplicar sem build de confirmação e revisão do CODEX.

C. Repetir a validação com JDK 17 (64-bit), executar `./gradlew --version` e `./gradlew clean build`, guardar log completo e verificar se o checksum configurado é aceito.

## Critérios de aceite

- JDK 17 e Gradle Wrapper 9.8.2 efetivamente executados.
- SHA-256 oficial da distribuição e do Wrapper JAR conferidos.
- Plugins dinâmicos substituídos por versões deliberadamente fixadas após validação.
- Build concluído, JAR com tamanho e SHA-256 registrados.
- GameTests, inicialização em instância descartável e servidor dedicados testados separadamente.

## Estado

- Inspeção de configuração e documentação: PASS.
- Diagnóstico do executor: BLOCKED para build (JDK 17 ausente; Gradle global ausente; sem checkout).
- Resolução de dependências/build/JAR/cliente/servidor: NOT RUN.
- Gate 2: PENDING; não elegível enquanto Gate 1/bootstrap não for aceito.
- Nenhuma alteração em main, nenhum merge, runner hospedado, gasto, save real, instalação principal, publicação ou monetização.
- Nenhum código, asset, textura, modelo ou animação de DBC/DMZ utilizado.
- Texturas continuam exclusivas do fundador.
