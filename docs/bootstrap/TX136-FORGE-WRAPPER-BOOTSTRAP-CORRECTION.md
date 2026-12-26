# DBU TX136 — Correção do caminho de bootstrap Forge

Data: 2026-12-26
Frente: B — Forge 1.20.1 / Java 17
Branch: lab/tx136-forge-wrapper-path-20261226
Base: lab/tx135-temurin-supply-chain-review-20261226
Base SHA: 327ef7db7e21db30d213840a15c70757fcc74850

## Objetivo delimitado
Corrigir o plano de bootstrap com base na documentação oficial do Forge e Gradle, removendo um falso pré-requisito: instalar Gradle globalmente. O MDK oficial já inclui Gradle Wrapper (gradlew, gradlew.bat e diretório gradle/).

## Achado técnico verificável
A documentação oficial Forge 1.20.1 instrui extrair o MDK em diretório vazio e lista como arquivos reutilizáveis:
- gradle/
- build.gradle
- gradlew
- gradlew.bat
- settings.gradle

A mesma documentação orienta compilar com ./gradlew build, gerando o JAR em build/libs; para teste, disponibiliza runClient e runServer. Portanto, a ausência de uma instalação global do Gradle NÃO é, por si só, bloqueio do bootstrap. O Wrapper ainda precisa baixar a distribuição Gradle e dependências, logo requer rede funcional ou cache previamente preenchido.

Fonte oficial:
https://docs.minecraftforge.net/en/1.20.1/gettingstarted/

Forge 1.20.1 47.4.32 continua listado como Latest e Recommended, publicado em 2026-12-18. MDK SHA-1 publicado:
bddc4cafd9e0d28d504e59a77e2eb092d7516502
Fonte:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Java e segurança da distribuição
A página oficial de releases lista Eclipse Temurin JDK 17.0.21.1+2 para Linux x64, Windows x64 e macOS, com arquivos de checksum junto aos binários.
A documentação oficial Adoptium recomenda verificar SHA-256 do arquivo baixado antes da instalação:
https://adoptium.net/temurin/releases?version=17
https://adoptium.net/installation/archives

A página oficial de releases informa que, após uma interrupção preventiva, a API foi restaurada; a investigação de segurança da infraestrutura de build/release continua. Esta atualização não equivale a relatório final de encerramento:
https://adoptium.net/temurin/releases?version=17

## Plano de execução corrigido
1. Obter JDK 17 somente de página/release oficial e registrar URL final, tamanho e SHA-256.
2. Obter MDK Forge 47.4.32 de files.minecraftforge.net.
3. Conferir o SHA-1 do MDK contra o valor publicado; calcular e registrar também SHA-256 local.
4. Extrair MDK em diretório vazio e isolado.
5. Confirmar presença de gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.properties e build.gradle.
6. Executar o Wrapper com JDK 17: ./gradlew --version e ./gradlew build.
7. Preservar stdout/stderr, versão Gradle resolvida, hash do JAR e árvore de arquivos.
8. Só depois executar runClient em diretório descartável; runServer será validado em rodada separada.

## Estado desta rodada
- Pesquisa web atualizada: concluída em 2026-12-26.
- Documentação oficial Forge lida: concluída.
- Documentação oficial Adoptium lida: concluída.
- Download JDK: não realizado.
- Download MDK: não realizado.
- Verificação criptográfica local: não realizada.
- Wrapper: não executado.
- Build/JAR: não executados.
- Cliente/servidor: não iniciados.

## Bloqueio e condição para retomar
O ambiente desta execução não forneceu acesso a um terminal de laboratório com rede/arquivos para baixar e executar os artefatos. Retomar quando um executor com HTTPS/DNS funcional estiver disponível ou quando os artefatos oficiais forem fornecidos localmente para validação. Não assumir que o DNS anteriormente falho continua falhando sem novo teste.

## Responsáveis funcionais
- TOOLSMITH / JUSTICE: aquisição e procedência.
- SANDBOX: extração isolada.
- FORGE / DEVOPS: execução do Wrapper e build.
- CODEX: revisão do bootstrap autoral.
- SENTINEL: teste de build e inicialização.
- ARGUS: auditoria independente.

## Critério de aceite
JDK 17 verificado por SHA-256; MDK 47.4.32 conferido; Wrapper executado com sucesso; build limpa; JAR com SHA-256; inicialização comprovada em instância descartável com latest.log preservado.

## Guardrails
Sem alteração em main; sem merge oficial; sem acesso ou alteração de saves reais; sem publicação/monetização; sem código DMZ/DBC; sem alteração de texturas. Este registro é documentação técnica, não declara compilação ou teste de jogo.
