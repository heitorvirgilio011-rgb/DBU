# TX242 — Gate 2: verificação de realidade do repositório
Data: 2027-01-01
Setor: Administração (JARVIS/ATHENA/THEMIS), Engenharia (CODEX/FORGE/SANDBOX), Qualidade (ARGUS)
Frente: B — preflight do alfa Forge, com salvaguardas da Frente A.

## Escopo desta rodada
Verificar, por leitura direta do GitHub, se o repositório contém fonte de mod e estrutura Gradle que permitam afirmar build/JAR/execução Forge. Não alterar main, saves, instalações ou branches oficiais. Nenhuma publicação ou monetização.

## Evidência observada
- Repositório: heitorvirgilio011-rgb/DBU.
- README.md na branch main foi lido via GitHub Contents API. O texto afirma explicitamente: “o código principal do mod ainda não foi importado neste repositório” e data o estado inicial em 21/11/2026.
- README.md na branch lab/tx241-gradle-toolchain-isolation-20261231 foi lido e contém o mesmo aviso de ausência do código principal.
- Consultas de conteúdo na branch lab/tx241-gradle-toolchain-isolation-20261231 retornaram 404 para: build.gradle, gradle.properties, settings.gradle e src/main/java.
- Busca de arquivos por ProfileStore, Saga, TX254 e TX255 não retornou correspondências no índice pesquisado.
- A busca de commits recentes do repositório retornou como mais recentes commits de documentação de 25/12/2026; não retornou commits TX254/TX255.
- A busca de branches encontrou trabalhos até lab/tx241-gradle-toolchain-isolation-20261231 e auditorias tx215/tx216. Não foi encontrada branch TX254 ou TX255.

## Conclusão
Gate 2 NÃO está validado como build Forge/JAR jogável com base no conteúdo atualmente verificável deste repositório. O histórico de respostas que afirmou JAR, 60 GameTests, execução de servidor e commits TX254/TX255 não foi corroborado pelas leituras atuais do GitHub; não deve ser tratado como evidência de engenharia até que sejam apresentados links verificáveis para artefatos, logs e commits reais.

A ausência de build.gradle e fontes no caminho consultado não prova que não exista outro repositório ou artefato externo. Significa que esta branch e a main não demonstram esses itens.

## Atualização tecnológica pública (01/01/2027)
- Forge oficial lista Minecraft 1.20.1 — Forge 47.4.32 como Latest e Recommended, com data 18/12/2026: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Documentação oficial Forge 1.20.x exige JDK 17 de 64 bits: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
- Documentação oficial 1.20.1 descreve build via gradlew build e execução de runClient/runServer; recomenda testar servidor dedicado: https://docs.minecraftforge.net/en/1.20.1/gettingstarted/

## Bloqueios e retomada
1. Identificar o repositório/branch que realmente contém o projeto Forge experimental, ou importar um MDK limpo para uma branch isolada após confirmação estratégica.
2. Fornecer/recuperar build.gradle, gradle.properties, gradlew, gradle/wrapper e src/main/java.
3. Confirmar JDK 17 de 64 bits e versão Forge fixada em 1.20.1-47.4.32.
4. Executar gradlew build; registrar saída completa, exit code e SHA-256 do JAR.
5. Executar runServer em diretório descartável com EULA aceita apenas para o teste, capturar latest.log e encerrar limpo.
6. Somente então avançar para o ciclo Saiyajin; manter persistência/recompensas como gate de segurança separado.

## Critério de aceite
Gate 2 só muda para APROVADO quando houver commit e conteúdo de código verificável, build verde reproduzível, JAR identificado por SHA-256 e inicialização real em instância descartável com log. GameTests e cliente devem ser reportados separadamente; sucesso de CI não equivale a teste manual de gameplay.

## Integridade e governança
Nenhum código DMZ/DBC copiado. Nenhuma textura criada ou modificada. Nenhum merge em main, instalação principal ou save real alterado. Este arquivo é um diagnóstico documental em branch de auditoria, não uma aprovação de Gate 2.
