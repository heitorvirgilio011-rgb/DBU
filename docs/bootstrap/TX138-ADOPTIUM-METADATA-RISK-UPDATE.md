# DBU TX138 — Adoptium: atualização de risco de metadados e regra de aquisição

Data: 2026-12-26
Frente: B — bootstrap Forge 1.20.1 / Java 17
Branch: lab/tx138-adoptium-metadata-risk-update-20261226
Base: 499407621628d3613899ac91ff1160728b9fe7f0 (TX137)

## Objetivo delimitado
Corrigir e tornar mais precisa a avaliação de risco de cadeia de suprimentos antes de adquirir o JDK. Esta rodada é pesquisa documental e atualização de controle; não houve download, instalação, cálculo local de hash, compilação ou teste no Minecraft.

## Achados públicos verificados em 26/12/2026
1. A página oficial de status da Adoptium mostra API, Marketplace API, Packages e CI como Operational; TRSS aparece como Major Outage. A página lista "No incidents reported" para 24, 25 e 26/12. Isso descreve o estado operacional e os incidentes publicados na página, não prova que nenhum evento de segurança tenha ocorrido.
   Fonte primária de estado: https://status.adoptium.net/

2. A reportagem do The Hacker News, publicada em 25/12/2026, relata que uma listagem de marketplace para Temurin 17.0.21.1+2 Linux x64 teve o URL de download alterado e assinado com a chave de metadados do marketplace, por pouco mais de quatro minutos. A reportagem diz que não foi estabelecido se a listagem alterada chegou a ser servida e que os arquivos de release do JDK não foram alterados.
   Fonte: https://thehackernews.com/2026/12/leaked-adoptium-key-used-to-sign.html

3. A Adoptium informou em 25/12/2026 que a API foi restaurada e que as verificações de integridade feitas até então não encontraram evidência de adulteração nos binários Temurin; a investigação continuava.
   Relato contemporâneo que reproduz a atualização: https://forethreat.com/news/eclipse-adoptium-temurin-ci-compromise-dec-2026/

4. Relatos técnicos adicionais distinguem a chave privada usada para assinar metadados do marketplace da chave GPG de assinatura dos artefatos. Não assumir que comprometimento de metadados equivale a comprometimento dos binários, nem que um checksum publicado junto de metadados potencialmente adulterados é, sozinho, uma raiz independente de confiança.
   Referências: https://www.rescana.com/post/eclipse-adoptium-temurin-security-incident e https://hol.org/blog/eclipse-temurin-adoptium-ci-compromise

## Impacto específico para o DBU
- O incidente relatado atingiu uma listagem Linux x64 específica; não extrapolar o URL alterado para Windows, macOS ou para todos os builds Java 17.
- API operacional não significa investigação encerrada.
- O estado TRSS em Major Outage pode afetar o serviço de resultados de testes, mas não demonstra falha nos binários.
- Forge 47.4.32 permanece selecionado; o hash publicado do MDK Forge continua sendo o controle de integridade do MDK, independente da aquisição do JDK.

## Controle obrigatório de aquisição do JDK
1. Escolher explicitamente SO, arquitetura e versão exata do JDK 17 para o executor.
2. Baixar somente por página oficial Eclipse Adoptium ou release oficial GitHub do projeto, nunca por URL de marketplace copiada sem validação.
3. Obter checksum SHA-256 e assinatura/checksum por canal independente quando disponíveis; verificar a assinatura GPG do artefato usando chave de release obtida e validada por canal confiável. Não tratar assinatura de metadados do Marketplace como assinatura do binário.
4. Registrar URL final após redirecionamentos, nome do arquivo, tamanho, SHA-256 calculado localmente, resultado da verificação GPG, SO/arquitetura e data/hora.
5. Se não for possível validar a chave GPG por canal independente, interromper a instalação e marcar como bloqueado — não reduzir o controle a uma simples comparação com checksum obtido da mesma listagem.
6. Depois da aquisição validada, verificar java -version e javac -version para confirmar JDK 17 x64.

## Evidência e limites desta rodada
- Pesquisa web atual: concluída em 26/12/2026.
- GitHub: TX137 recuperada e lida; commit 499407621628d3613899ac91ff1160728b9fe7f0 confirmado; nenhuma execução de Actions associada a esse commit foi retornada pelo conector.
- Branch TX138 criada a partir do commit TX137.
- Download JDK: não executado.
- Hash/GPG local: não executados.
- MDK/build/JAR: não executados.
- Cliente/servidor Minecraft: não executados.
- Saves e instalação principal: não acessados.

## Próximo responsável funcional e aceite
- JUSTICE + TOOLSMITH: definir SO/arquitetura do executor e validar a cadeia de confiança do JDK.
- SANDBOX: preparar diretório isolado após aquisição validada.
- FORGE + DEVOPS: obter MDK Forge 47.4.32 e executar Wrapper/build.
- SENTINEL: executar cliente e servidor descartáveis.
- ARGUS: auditar logs, URLs, hashes e assinaturas de forma independente.
Critério de aceite: artefato JDK exato autenticado por assinatura de release validada independentemente, MDK Forge conferido pelo hash oficial, build com saída registrada e JAR com SHA-256.

## Guardrails
Sem merge para main, sem publicação/monetização, sem código DMZ/DBC, sem alteração de saves e sem criação/edição de texturas. Esta atualização documental não fecha o Gate 2.
