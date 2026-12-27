# TX156 — Auditoria estática dos artefatos do bootstrap Forge

Data: 27/12/2026 (BRT)
Base: `lab/tx153-forge-bootstrap-20261227` @ `aed42c4aa347db74b4c618e8164faccbea8bc1b7`
Branch desta auditoria: `lab/tx156-bootstrap-artifact-audit-20261227`
Escopo: inspeção somente leitura de árvore, arquivos e logs publicados; diagnóstico do executor atual. Sem alteração de código funcional.

## Resultado executivo

**Evidência reportada de Forge no computador do fundador é consistente com os logs publicados, mas não foi reproduzida neste executor.** O branch público contém um projeto Forge mínimo vazio, útil para testar o wrapper/ambiente. Ele não contém o código completo do mod que aparece nos logs de build, cliente e GameTests. Portanto não é possível reconstruir o JAR completo a partir do conteúdo público deste branch.

Gate 1: evidência parcial/reportada disponível; reprodução independente neste executor BLOCKED. Gate 2: PENDING / NOT ELIGIBLE, conforme matriz TX153; nenhum Gate aprovado nesta auditoria.

## Inventário e evidências verificadas no GitHub

Árvore do commit `aed42c4aa347db74b4c618e8164faccbea8bc1b7` consultada via GitHub API:
- Projeto mínimo: `docs/lab/tx153/projeto/`, incluindo `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties`, `build.gradle`, `gradle.properties`, `settings.gradle` e um único mod Java.
- Classe `DbuBootstrap.java`: classe vazia anotada com `@Mod("dbubootstrap")`; apenas registra mensagem de carregamento.
- Configuração: Minecraft 1.20.1, Forge 47.4.32, toolchain Java 17, Gradle Wrapper 9.8.2, ForgeGradle 7.
- Log `07-build-publico.log`: declara Java 17 e termina em `BUILD SUCCESSFUL in 32s` para o projeto mínimo público.
- Log `02-build.log`: declara Java 17 e termina em `BUILD SUCCESSFUL in 11m 20s`; contudo, suas mensagens de compilação referenciam classes `br/com/dbu/experimental/forge/...` que não existem na árvore pública. O relatório TX153 esclarece que o código do mod completo não foi incluído por decisão do fundador.
- Log `05-gametest.log`: contém “60 GAME TESTS COMPLETE”, “All 60 required tests passed :)” e `BUILD SUCCESSFUL in 53s`. É evidência publicada de execução no ambiente do fundador, não repetição independente aqui.
- Log `04-jar-latest.log`: registra Forge 47.4.32, conexão ao servidor integrado local, jogador entrando, saída do cliente e salvamento de chunks. `04-jar-mod-encontrado.log` identifica `dbuexperimental-0.0.28-tx153-bootstrap.jar`.
- O relatório TX153 declara JAR de 599261 bytes e SHA-256 `f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd`. O binário JAR não está na árvore pública; hash/tamanho permanecem valores reportados, não recalculados nesta auditoria.

## Diagnóstico repetido neste executor

Comandos executados em 27/12/2026:
- `java -version` → OpenJDK 21.0.12.1 (Debian, 64-bit).
- `javac -version` → 21.0.12.1.
- `gradle --version` → `command not found`.
- Checkout `/tmp/DBU-tx153` → ausente.
- `getent hosts github.com` → sem resposta/resolução DNS.
- Filesystem → aproximadamente 30 GB livres.

Resultado: `./gradlew build` **NOT RUN**. Não é falha de compilação do projeto; a execução não chegou ao wrapper. O GitHub Connector permitiu ler os arquivos textuais e logs, mas não transferir o checkout completo/binary wrapper para o ambiente de execução. Não foi produzido JAR local.

## Distinção obrigatória dos níveis de teste

| Nível | Estado após esta auditoria |
|---|---|
| Inspeção estática da árvore e arquivos | PASS — somente leitura |
| Build do projeto mínimo público no computador do fundador | PASS reportado em `07-build-publico.log`; não reproduzido aqui |
| Build do mod completo no computador do fundador | PASS reportado em `02-build.log`; fonte completa não está publicada |
| GameTests do mod completo | 60/60 PASS reportado em `05-gametest.log`; não reproduzido aqui |
| Cliente local Forge / mundo descartável | evidência de log reportada; não reproduzida aqui |
| Servidor dedicado | NOT RUN |
| Dois clientes reais em servidor dedicado | NOT RUN |
| Save/relog do ciclo Saiyajin integrado | NOT RUN / não demonstrado pelos logs inspecionados |
| Reprodução independente por este executor | BLOCKED |

## Setores, responsáveis e aceite

- **Engenharia — FORGE/CODEX:** repetir build do projeto mínimo em executor Linux com JDK 17 real e rede liberada; depois integrar apenas em branch experimental privada o código autoral do mod, se o fundador autorizar compartilhamento.
- **Infraestrutura — SANDBOX/DEVOPS/TOOLSMITH:** fornecer checkout/ZIP acessível, wrapper e JDK 17, com hashes; ou corrigir DNS/HTTPS deste executor.
- **Qualidade — OMEGA/ARGUS:** repetir build e testes em ambiente limpo, sem tratar os logs do mesmo computador como validação independente.
- **Administração — ATHENA/JARVIS:** manter contagem do organograma em 12 setores/58 funções; meta declarada 14/60 permanece pendente de reconciliação. Não inventar setores/funções.
- **Fundador:** decidir se e como o código completo poderá ser compartilhado em repositório privado; nenhuma mudança de visibilidade, repositório ou publicação foi feita nesta rodada.

Critério de aceite para fechar a reprodução: checkout completo disponibilizado com autorização, JDK 17 confirmado, comando `./gradlew build` executado neste executor, log integral, JAR com tamanho e SHA-256 recalculados e inicialização em instância descartável. Para Gate 2 ainda serão necessários perfil Saiyajin, HUD/atributos, persistência/relog, sincronização cliente-servidor e auditoria/regressão independentes.

## Segurança e governança

Nenhuma alteração em `main`, merge, instalação principal ou saves reais. Sem publicação, monetização, gastos, código/asset copiado ou alteração/criação de texturas. Esta auditoria não autoriza implementação oficial e não aprova Gate 1 ou Gate 2.
