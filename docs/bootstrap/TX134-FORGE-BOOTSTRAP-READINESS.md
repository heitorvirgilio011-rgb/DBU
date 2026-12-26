# DBU TX134 — Prontidão do bootstrap Forge 1.20.1 / Java 17

Data: 2026-12-26
Frente: B — primeiro JAR experimental
Branch: lab/tx134-forge-bootstrap-readiness-20261226
Base documental: TX133

## Objetivo delimitado
Atualizar a matriz de pré-requisitos com fontes oficiais atuais e deixar um procedimento reproduzível para retomar o bootstrap assim que o ambiente de execução tiver rede e JDK adequados. Esta rodada não afirma download, instalação, compilação ou execução do jogo.

## Fontes públicas verificadas nesta rodada
1. Forge oficial, Minecraft 1.20.1:
   https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
   A página lista 1.20.1-47.4.32 como Latest e Recommended, com data 2026-12-18.
   SHA-1 publicado para o MDK: bddc4cafd9e0d28d504e59a77e2eb092d7516502.
2. Eclipse Adoptium Temurin 17:
   https://adoptium.net/temurin/releases?version=17
   A página lista Temurin JDK 17.0.21.1+2. Para Linux x64, TAR.GZ de 193 MB, data 2026-11-18; para Windows x64, ZIP de 191 MB e MSI de 168 MB, data 2026-11-20.
   Selecionar sistema/arquitetura corretos antes de baixar; conferir o checksum publicado pela Adoptium para o artefato específico.
3. Gradle — matriz de compatibilidade:
   https://docs.gradle.org/current/userguide/compatibility.html
   Gradle 7.3+ suporta executar com Java 17. A versão atual da documentação requer JVM 17–27 para executar Gradle.
4. Gradle — toolchains:
   https://docs.gradle.org/current/userguide/toolchains.html
   Toolchain pode fixar JavaLanguageVersion.of(17). A opção javac --release 17 restringe APIs/bytecode, mas não substitui executar a build com o JDK apropriado.

## Estado herdado do diagnóstico TX133
O último teste local registrado em TX133 encontrou:
- OpenJDK/Javac 21.0.12.1;
- JDK 17 ausente no PATH;
- Gradle ausente no PATH;
- falha de resolução DNS para mirror.lzu.edu.cn;
- nenhuma cópia local do MDK;
- nenhum build, JAR, cliente ou servidor executado.

Esses são resultados da execução TX133, não novos testes locais desta rodada. O acesso às páginas públicas nesta rodada foi feito via pesquisa web; isso não comprova conectividade do ambiente de compilação.

## Procedimento de retomada
1. Baixar o MDK somente da página oficial Forge (ou espelho, tratando-o como não confiável até verificação).
2. Calcular SHA-1 do ZIP recebido e comparar com bddc4cafd9e0d28d504e59a77e2eb092d7516502.
3. Se divergir, descartar o arquivo e não extrair.
4. Obter Temurin JDK 17 para o sistema/arquitetura corretos na página oficial Adoptium; conferir checksum publicado.
5. Extrair/instalar em ambiente de laboratório, sem alterar a instalação principal; confirmar java -version e javac -version apontando para 17.
6. Extrair MDK em diretório isolado. Inspecionar gradle-wrapper.properties antes de executar o wrapper.
7. Executar o wrapper com log completo e sem atualizar dependências/versões arbitrariamente.
8. Compilar o template sem alterações. Guardar comando, código de saída, log e JAR.
9. Calcular SHA-256 do JAR.
10. Somente após build bem-sucedido, preparar instância Minecraft descartável com Forge 1.20.1 e registrar latest.log. Não usar mundos/saves reais.

## Critérios de aceite
- Artefatos MDK e JDK com hashes verificados.
- Java e Javac efetivamente na versão 17.
- Gradle Wrapper executado com sucesso.
- Build limpa do template produzindo JAR.
- SHA-256 do JAR registrado.
- Inicialização confirmada em instância descartável, com latest.log preservado.

## Bloqueio e próximo responsável
Bloqueio: o laboratório descrito em TX133 não tinha JDK 17, Gradle ou conectividade DNS funcional. A pesquisa pública desta rodada confirmou caminhos oficiais para obter os pré-requisitos, mas não instalou nem baixou os artefatos.

Próximo responsável funcional: FORGE + TOOLSMITH + SANDBOX.
Condição para retomar: ambiente com HTTPS/DNS funcional e permissão de instalar/usar JDK 17, ou recebimento do MDK oficial pelo fundador.

## Separação de evidências
- Pesquisa web: páginas oficiais Forge, Adoptium e Gradle verificadas em 2026-12-26.
- Laboratório: resultados TX133 referenciados, sem novo teste local nesta rodada.
- Forge/build: não executado.
- Jogo/cliente: não iniciado.
- Servidor: não iniciado.

## Guardrails
Nenhuma alteração na main; nenhuma integração oficial; nenhum acesso ou alteração a saves reais; sem publicação, monetização, código DMZ/DBC ou alteração de texturas.