# TX212 — Recuperação da coleta de evidências da CI

Data: 2026-12-30
Repositório: heitorvirgilio011-rgb/DBU
Branch: lab/tx212-ci-evidence-recovery-20261230
Base: eca93eb98d90676e0112200a511df653996750cf

## Escopo
Corrigir a coleta de evidências após a falha da TX211. Não alterar dependências ForgeGradle, mappings, versão Java ou código de jogo nesta rodada.

## Evidências verificadas
- Run #21: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52770945116
- Run ID: 52770945116
- Job ID: 163335258978
- Job: forge-build — failure.
- A etapa de compilação falhou antes dos testes de isolamento, servidor e cliente.
- O artifact tx205-forge-build-evidence (ID 18248349240) tem 174 bytes.
- Logs do job mostram que a etapa “Record JAR checksums and runtime log” também falhou.
- O comando que causou a falha secundária era: find mod/build/libs ... | sort -z | xargs ... | tee ...
- Como o build falhou antes de produzir mod/build/libs, find retornou erro. O shell do runner usa -e -o pipefail, então a coleta de evidências falhou e o pacote ficou reduzido ao arquivo jar-sha256.txt vazio.

## Falha primária (não corrigida nesta rodada)
A configuração ForgeGradle/Mavenizer falhou durante srg2names[official-1.20.1].
O log registra HttpTimeoutException e respostas 404 para installertools-1.4.5-fatjar.jar nos URLs tentados:
- https://maven.neoforged.net/releases/net/minecraftforge/installertools/1.4.5/installertools-1.4.5-fatjar.jar
- https://libraries.minecraft.net/net/minecraftforge/installertools/1.4.5/installertools-1.4.5-fatjar.jar

O processo Mavenizer aparece executado por /usr/lib/jvm/temurin-25-jdk-amd64/bin/java, apesar de o setup do job ter instalado JDK 17. A variável GRADLE_JAVA_HOME existente no diagnóstico não prova a JVM real do subprocesso. A causa da seleção Java 25 permanece aberta.

## Alteração TX212
Atualizado .github/workflows/tx205-forge-build.yml:
1. Adicionada a branch TX212 ao filtro de push.
2. Coleta de evidências agora trata mod/build/libs ausente como estado esperado em builds que falham cedo.
3. Cada log é copiado somente se existir; arquivos ausentes e vazios são explicitamente registrados em collection-manifest.txt.
4. A coleta não deve falhar apenas porque o diretório de JARs não foi criado.
5. Mantido upload com if: always().

## Critério de aceite
- Workflow TX212 executa na branch isolada.
- Em build que falha cedo, artifact ainda contém logs de diagnóstico e collection-manifest.txt.
- Em build aprovado, hashes dos JARs são coletados.
- OOMEGA/OMEGA repete a regressão de coleta; ARGUS audita separadamente.
- Nenhuma declaração de cliente gráfico aprovado sem log TX210 correspondente.

## Próximo responsável funcional
DEVOPS: validar artifact e manifest.
FORGE/CODEX: investigar origem e resolução de installertools 1.4.5 e a JVM do Mavenizer.
PHOENIX: atuar somente após reprodução e teste falho.
OMEGA: repetir a coleta em falha controlada.
ARGUS: auditoria independente.

## Guardrails
Somente laboratório isolado. Sem merge em main, publicação, monetização, alteração de saves reais ou modificação de texturas do fundador.


## Verificação pública complementar (30/12/2026)
O índice oficial de downloads do Forge lista installertools 1.4.5 (17/03/2026) e 1.4.6 (18/09/2026). Para o artefato Fatjar da versão 1.4.5, o índice publica SHA-1:
`e31ccb8926b0dfbe9e64e36c63e91dd6ec71eecb`.
Fonte: https://files.minecraftforge.net/net/minecraftforge/installertools/index.html

Conclusão limitada: a versão 1.4.5 existe no catálogo oficial do Forge; os 404 registrados na Run #21 referem-se aos dois endpoints alternativos tentados pelo Mavenizer, não provam remoção do artefato do catálogo oficial. Não foi possível baixar/verificar o conteúdo binário nesta rodada. Não trocar para 1.4.6 sem demonstrar compatibilidade com o ForgeGradle/Mavenizer que o projeto usa. Próxima investigação: confirmar a URL canônica do Fatjar 1.4.5 e validar o SHA-1 antes de alterar qualquer resolução.
