# TX171 — DBUltimate source gate diagnosis

Data da verificação: 2026-12-28 (UTC).

## Escopo
Conferir a cadeia real de compilação do repositório privado `heitorvirgilio011-rgb/DBUltimate`, sem importar ZIPs, alterar `main`, iniciar nova execução ou tocar em saves/instalações.

## Evidências consultadas
- `DBUltimate/main` contém `.github/`, `CLAUDE.md`, `DBU-SINCRONIZACAO.md`, `GITHUB_ACTIONS_GUIA.md` e `README.md`; a listagem da raiz não apresenta `build.gradle`, `settings.gradle`, `gradlew`, `gradle/`, `src/` ou `tools/`.
- `README.md` declara que a fonte completa da versão 1.5.4 r3 ainda precisa ser enviada.
- `DBU-SINCRONIZACAO.md` distingue a fonte r3 disponível da fonte r4 ainda não recebida e registra que o JAR r4 funcional foi demonstrado, mas não há fonte completa r4 confirmada.
- Workflow `.github/workflows/compilar-mod.yml`: prepara Temurin Java 17 e Gradle; depois exige `build.gradle`, `settings.gradle`, `gradlew`, `gradle/wrapper/gradle-wrapper.jar`, `src/main/java` e `tools/GuardBalanceSmokeTest.java`.
- Execução Actions #44642696782, commit `dad6e674582992f1b288c44683b43e668d77a1a4`, evento push em 2026-11-20: checkout PASS; setup Java 17 PASS (Temurin 17.0.21+9); setup Gradle PASS; validação de arquivos essenciais FAIL; testes isolados, build Forge e upload de JAR SKIPPED; nenhum artefato produzido.
- Log do job #135977482118 mostra a primeira falha em `test -f build.gradle` (exit code 1). A execução é evidência histórica do pipeline, não prova de build atual.
- `DBU/main` workflow runs consultados em 2026-12-28: total_count=0.
- TX170 `mod/gradle/wrapper/gradle-wrapper.properties` relido: URL Gradle 9.8.2-bin e `distributionSha256Sum` coincidem com SHA-256 oficial publicado em https://gradle.org/release-checksums/. O Wrapper JAR real não foi baixado/calculado nesta rodada.

## Diagnóstico
O bloqueio primário comprovado não é falta de Java 17 no runner GitHub Actions: a execução histórica provisionou Java 17 corretamente. O bloqueio ocorre antes dos testes e do Gradle build porque a fonte de projeto requerida não está presente na raiz do repositório DBUltimate.

Há também uma decisão de procedência pendente: não presumir que o pacote r3 seja substituto da fonte r4. O JAR r4 citado no quadro de sincronização não equivale a código-fonte editável e não deve ser decompilado/transformado em fonte sem autorização e revisão de direitos.

## Próximo responsável funcional
- ARCHIVE + ATHENA: identificar e conferir o pacote-fonte original r4 na Biblioteca, com nome, hash, origem e versão.
- JUSTICE + COPYRIGHT: verificar licença/procedência e direito de uso dos componentes.
- CODEX: comparar a fonte r4 identificada com os contratos atuais.
- DEVOPS + FORGE: somente após fonte aprovada, preparar build isolado e acionar pipeline com aprovação estratégica.

## Critérios de aceite para retomar
1. Fonte editável completa identificada (preferencialmente r4), hash SHA-256 e inventário de arquivos.
2. Confirmação de procedência/licenças.
3. Branch de laboratório separada; nenhuma sobrescrita de `main`.
4. Workflow valida todos os arquivos, testes passam, Forge build produz JAR não vazio.
5. Hash do JAR, logs e teste em instância descartável registrados separadamente de testes de servidor.

## Limites
Nenhum ZIP foi enviado. Nenhum workflow foi disparado nesta rodada. Nenhum JAR foi produzido. Nenhuma alteração em `main`, saves, instalação principal ou recursos de textura foi feita. Sem publicação, monetização ou gastos.
