# DBU TX143 — Aquisição segura do JDK 17 e desbloqueio da Frente B

Data: 2026-12-26
Frente: B — primeiro alfa Forge 1.20.1
Setores/funções: Infraestrutura (TOOLSMITH, SANDBOX, DEVOPS), Engenharia (FORGE, CODEX), Licenciamento (JUSTICE), Administração (JARVIS, ATHENA).

## Escopo desta rodada
Retomar TX142, repetir a inspeção do ambiente e tentar obter um JDK 17 de forma verificável, sem tocar no PC do fundador, instalação principal, saves reais ou projeto oficial.

## Leitura do último registro
TX142 está na branch `lab/tx142-forge-environment-diagnostic-20261226`, commit `dfb5a3ff7827d1e5447bb0bcddde241a7f14044b`. O relatório foi relido pelo conector GitHub antes desta rodada.

## Evidência local repetida
Comandos executados neste container:
- `java -version`: OpenJDK 21.0.12.1, 64-bit.
- `javac -version`: 21.0.12.1.
- `gradle --version`: `command not found`.
- Diretório de trabalho: raiz do container; nenhum workspace Forge/MDK montado.
- Disco: overlay 32 GiB, aproximadamente 30 GiB livres.

## Tentativas de desbloqueio
1. Download do JDK 17 pelo endpoint oficial Adoptium API: falhou na ferramenta de transferência.
2. Download do arquivo Temurin diretamente do GitHub Releases: não foi possível concluir. A ferramenta recusou a URL porque o arquivo não estava acessível/visualizado previamente; a tentativa de abrir o asset binário no navegador também retornou erro interno.
3. Nenhum arquivo parcial foi tratado como JDK válido; nenhum checksum local pôde ser calculado; JDK 17 não foi instalado.
4. Não foi tentado instalar Gradle global: o MDK contém Gradle Wrapper e a ausência de Gradle global não é o bloqueio principal.

## Pesquisa pública atualizada em 2026-12-26
- Forge oficial lista 1.20.1-47.4.32 como Latest e Recommended, publicado em 2026-12-18. MDK SHA-1 publicado: `bddc4cafd9e0d28d504e59a77e2eb092d7516502`; MD5: `e2374a80e9ecc5c964083f7eddb183f6`.
  Fonte: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Documentação Forge 1.20.x exige JDK 17 de 64 bits para a configuração indicada.
  Fonte: https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
- Adoptium informa que a API foi restaurada após incidente de segurança, mas a investigação de sua infraestrutura de build/release ainda continua; segredos afetados foram rotacionados. A release listada para Linux x64 JDK 17 é Temurin 17.0.21.1+2, de 2026-11-18.
  Fonte: https://adoptium.net/en-GB/temurin/releases?package=jdk&version=17
- Um índice de terceiros apresenta o SHA-256 `0b0ac5eab6db6abaec68c9913bcddb31321e5da411c45073d520d9c125e6f7b4` para o arquivo Linux x64. Este valor é apenas uma referência cruzada; não foi usado para validar um arquivo baixado nesta rodada.
  Fonte: https://fossies.org/linux/buildroot/package/openjdk-bin/17.0.21.1_2/openjdk-bin.hash

## Decisão de segurança
Não baixar nem executar um binário Temurin sem obter o checksum do próprio release asset oficial e confirmar o SHA-256 localmente. A investigação pública ainda em andamento torna inadequado contornar a falha de download com um espelho desconhecido. Nenhum binário foi executado.

## Diagnóstico
Frente B continua bloqueada por ausência de JDK 17 e de MDK no container. A causa não é apenas ausência de Gradle global. Nenhum JAR foi produzido e nenhum teste de inicialização Forge/Minecraft foi realizado nesta rodada.

## Retomada exata
1. Obter o asset Temurin 17 Linux x64 de release oficial ou um JDK 17 de distribuição confiável com checksum verificável; comparar SHA-256 antes de extrair/executar.
2. Confirmar `java -version` e `javac -version` como 17.x e arquitetura 64-bit.
3. Baixar MDK Forge 1.20.1-47.4.32 da página oficial e verificar o hash publicado.
4. Extrair MDK em diretório novo e isolado; usar o Gradle Wrapper incluído.
5. Executar `./gradlew --version` e `./gradlew build`; arquivar logs e hash SHA-256 do JAR.
6. Só então testar inicialização numa instância Minecraft descartável com Forge correspondente.

## Responsáveis e critério de aceite
- TOOLSMITH/SANDBOX: obter e verificar JDK 17 + MDK isolado.
- FORGE/DEVOPS: executar build pelo Wrapper e arquivar logs.
- SENTINEL: validar artefato e inicialização em instância descartável.
- ARGUS: auditar independentemente a cadeia de evidências.
Aceite: JDK 17 verificado, MDK com hash conferido, build bem-sucedido, JAR identificado por SHA-256 e inicialização confirmada em instância descartável.

## Limites
Diagnóstico restrito ao container desta sessão. Não infere a configuração do PC do fundador. Nenhum código foi integrado ao projeto oficial, nenhuma instalação ou save foi alterado e nada foi publicado ou monetizado.
