# DBU TX137 — Pré-requisitos Forge e gate de validação cliente/servidor

Data: 2026-12-26
Frente: B — alfa experimental Forge 1.20.1 / Java 17
Branch: lab/tx137-forge-prerequisites-and-server-gate-20261226
Base: lab/tx136-forge-wrapper-path-20261226
Base SHA: 77d1a5f8a6ec78321ebc6fa619e2af69a86e482a

## Objetivo delimitado
Transformar a documentação oficial Forge 1.20.1 em critérios objetivos de entrada e aceite para o primeiro workspace experimental. Esta rodada é documental e de verificação de fontes; não declara download, instalação, compilação ou execução de Minecraft.

## Requisitos oficiais confirmados
A documentação Forge 1.20.1 consultada em 2026-12-26 estabelece:
- JDK 17 e JVM de 64 bits; Forge recomenda e oficialmente suporta Eclipse Temurin.
- Obter o MDK no site oficial do Forge e extrair em diretório vazio.
- O MDK contém, entre outros, gradle/, build.gradle, gradlew, gradlew.bat e settings.gradle.
- O Wrapper pode ser invocado para reavaliar o projeto; não é requisito instalar Gradle globalmente se o MDK contém o Wrapper.
- Build: gradlew build; artefato padrão em build/libs.
- Cliente de desenvolvimento: gradlew runClient.
- Servidor dedicado: gradlew runServer; a primeira inicialização encerra até que eula.txt seja aceito no diretório run.
- A documentação recomenda sempre testar em ambiente de servidor dedicado, mesmo para mods client-only.

Fonte oficial lida:
https://docs.minecraftforge.net/en/1.20.1/gettingstarted/

## Artefato Forge selecionado
Minecraft Forge 1.20.1 — 47.4.32 (Latest e Recommended na página consultada).
MDK SHA-1 publicado: bddc4cafd9e0d28d504e59a77e2eb092d7516502
MDK MD5 publicado: e2374a80e9ecc5c964083f7eddb183f6
Fonte oficial:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Atualização da checagem Adoptium
Status page consultada em 2026-12-26:
- API, Marketplace API, Packages e CI aparecem Operational.
- TRSS aparece Major Outage.
- A página lista ausência de incidentes publicados em 24, 25 e 26 de dezembro.
Fonte:
https://status.adoptium.net/

A checagem de status não é uma declaração de encerramento da investigação de segurança. Relatos públicos de 25/12 descrevem incidente na infraestrutura de build/release e restauração da API, com verificações então sem evidência de adulteração dos binários. Para o DBU, a regra permanece: baixar somente de origem oficial e comparar SHA-256 calculado localmente com checksum publicado para o arquivo exato. Não reutilizar links de espelho nem confiar apenas na assinatura de metadados.
Relato contemporâneo:
https://thehackernews.com/2026/12/leaked-adoptium-key-used-to-sign.html

## Procedimento operacional de TX138
1. Registrar sistema operacional e arquitetura do executor (x64 obrigatório para este gate).
2. Confirmar java -version e javac -version; ambos devem apontar para JDK 17 x64.
3. Baixar o MDK Forge 47.4.32 do domínio oficial.
4. Calcular SHA-1 e comparar exatamente com bddc4cafd9e0d28d504e59a77e2eb092d7516502; calcular e guardar também SHA-256 local.
5. Extrair em workspace vazio, fora do repositório oficial e fora de qualquer pasta de saves.
6. Confirmar a presença de gradlew, gradlew.bat, gradle/wrapper/gradle-wrapper.properties, build.gradle, settings.gradle e src/.
7. Executar gradlew --version e gradlew build, preservando logs completos e código de saída.
8. Calcular SHA-256 do JAR produzido em build/libs.
9. Executar gradlew runClient com diretório de execução descartável; preservar latest.log e código de saída.
10. Executar gradlew runServer em diretório separado; aceitar EULA somente no laboratório descartável, e registrar log de inicialização e encerramento limpo.
11. Só classificar como "primeiro alfa inicializado" após cliente e servidor iniciarem sem crash atribuível ao mod. Um build verde, isoladamente, não prova inicialização.

## Separação das evidências
- Pesquisa/documentação: concluída nesta rodada.
- GitHub: arquivo e branch de laboratório registrados.
- Ambiente local: não inspecionado nesta rodada.
- Download/verificação de arquivos: não executados.
- Build/JAR: não executados.
- Cliente Minecraft: não executado.
- Servidor dedicado: não executado.
- Saves: nenhum acesso ou alteração.

## Bloqueio atual e condição de retomada
Falta executor de laboratório com terminal, filesystem e rede HTTPS/DNS ou fornecimento dos artefatos oficiais para validação offline. Assim que disponível, executar TX138 na ordem acima. Não inferir que o problema DNS anterior persiste sem um novo teste.

## Responsáveis funcionais e aceite
- TOOLSMITH + JUSTICE: JDK/MDK e procedência; aceite: hashes comparados.
- SANDBOX: workspace vazio e descartável; aceite: isolamento demonstrado.
- FORGE + DEVOPS: Wrapper/build; aceite: saída BUILD SUCCESSFUL e logs.
- CODEX: revisão da estrutura; aceite: modid, package e metadados coerentes, sem código de terceiros.
- SENTINEL: cliente e servidor; aceite: ambos inicializam e encerram de forma controlada.
- OMEGA: repetir regressão de build/execução após qualquer correção.
- ARGUS: auditoria independente das evidências; sem evidência independente, status fica "aguardando validação".

## Guardrails
Sem alteração em main, sem merge, sem publicação ou monetização, sem saves reais, sem código DMZ/DBC e sem criação/edição de texturas. A autorização de laboratório não substitui aprovação estratégica do fundador para integração oficial.
