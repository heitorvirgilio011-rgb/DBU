# DBU TX135 — Revisão de cadeia de suprimentos do JDK 17

Data: 2026-12-26
Frente: B — bootstrap Forge 1.20.1 / Java 17
Branch: lab/tx135-temurin-supply-chain-review-20261226
Base: lab/tx134-forge-bootstrap-readiness-20261226

## Objetivo delimitado
Reavaliar a fonte de JDK 17 antes de baixar ou instalar ferramentas no laboratório, devido ao incidente público recente na infraestrutura de build/distribuição Eclipse Adoptium. Esta rodada é pesquisa e atualização de controles; não baixou nem instalou JDK/MDK, não executou Gradle e não compilou JAR.

## Achado novo
Em 24/12/2026, Eclipse Adoptium informou incidente de segurança envolvendo sua infraestrutura de build e release, rotação de segredos afetados e indisponibilidade preventiva temporária da API. Em 25/12/2026, a atualização atribuída oficialmente ao projeto informou que a API foi restaurada e que as verificações de integridade realizadas até então não encontraram evidência de adulteração dos binários Eclipse Temurin; a investigação continuava.

Fontes consultadas em 26/12/2026:
1. Adoptium — página oficial de releases Temurin 17: https://adoptium.net/temurin/releases?version=17
   Lista Temurin 17.0.21.1+2; Linux x64 TAR.GZ (193 MB, 18/11/2026), Windows x64 ZIP (191 MB) e MSI (168 MB, 20/11/2026).
2. Adoptium Status: https://status.adoptium.net/
   API e Marketplace API aparecem como operacionais nesta consulta.
3. Cobertura técnica do incidente e atualização de 25/12: https://forethreat.com/news/eclipse-adoptium-temurin-ci-compromise-dec-2026/
4. Análise do incidente: https://thehackernews.com/2026/12/leaked-key-used-to-sign-temurin-download.html
   A reportagem descreve uma listagem marketplace Linux x64 Temurin 17 que apontou temporariamente para host externo; não estabelece que o binário oficial tenha sido modificado ou que um arquivo malicioso tenha sido entregue.
5. Forge oficial 1.20.1: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
   Forge 47.4.32 segue listado como Latest e Recommended; SHA-1 MDK publicado: bddc4cafd9e0d28d504e59a77e2eb092d7516502.

## Impacto para o DBU
O incidente não altera a escolha técnica de Java 17 para Minecraft/Forge 1.20.1, mas exige verificação de procedência reforçada antes de confiar em qualquer artefato JDK. Não tratar uma listagem marketplace assinada como única prova de integridade. A evidência pública disponível até esta data não confirma adulteração dos binários Temurin; também não equivale a um relatório final de encerramento do incidente.

## Controles obrigatórios antes de instalar
1. Baixar somente a partir de domínio oficial do projeto/vendor, evitando links de terceiros ou espelhos não validados.
2. Registrar URL final de download, nome, tamanho, data e versão exata do artefato.
3. Validar SHA-256 do arquivo contra valor publicado pelo projeto por canal confiável.
4. Quando a distribuição fornecer assinatura GPG do artefato, validar a assinatura e a chave oficial por canal independente; não substituir assinatura por checksum.
5. Para Temurin Linux x64 17.0.21.1+2, conferir especificamente o arquivo e seus metadados oficiais; se não for possível verificar checksum e assinatura do arquivo baixado, não instalar.
6. Para o MDK Forge, comparar o SHA-1 do ZIP com o valor publicado pela página oficial Forge e guardar também SHA-256 local para rastreabilidade.
7. Guardar checksums, URLs, logs e versões no checkpoint do laboratório; não incluir binários JDK/MDK no repositório DBU.
8. Não alterar Java global, launcher principal, instância principal ou saves.

## Estado de execução
- Pesquisa pública: concluída nesta rodada.
- Estado público da API Adoptium: operacional na consulta de 26/12/2026.
- Download do JDK: não realizado.
- Verificação criptográfica de artefato local: não realizada.
- Download do MDK: não realizado nesta rodada.
- Gradle/build/JAR: não executados.
- Cliente/jogo/servidor: não iniciados.

## Próximo responsável e aceite
Responsáveis funcionais: JUSTICE (procedência/licenças), TOOLSMITH (aquisição/verificação), FORGE (bootstrap), SANDBOX (isolamento), SENTINEL (teste), ARGUS (auditoria).

Condição para retomar: ambiente de execução com rede HTTPS/DNS funcional ou artefatos oficiais fornecidos localmente; JDK 17 e MDK com checksums/assinaturas validados.

Aceite: JDK 17 verificável, MDK Forge 47.4.32 verificado, Gradle Wrapper executado, build limpa do template e JAR com SHA-256; depois inicialização em instância descartável com latest.log preservado.

## Guardrails
Nenhuma alteração em main; nenhuma integração oficial; nenhum save real acessado ou alterado; sem publicação/monetização; sem código DMZ/DBC; sem alteração de texturas. Esta rodada não declara build nem teste de jogo.
