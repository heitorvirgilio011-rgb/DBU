# TX207 — diagnóstico da falha do smoke test gráfico

Data: 2026-12-30
Branch: `lab/tx206-client-graphical-smoke-20261230`
Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52740955061
Commit testado: `10e98aa8eddca53be111b8b85c44bc685d1d9bdc`

## Resultado observado

O workflow terminou com `failure`. A etapa de build falhou antes das etapas de isolamento, servidor descartável e cliente gráfico; estas foram ignoradas. Portanto, não há evidência de inicialização gráfica do Minecraft nesta rodada.

## Evidência primária

- O setup do runner e a etapa de diagnóstico reportaram Java 17.0.21.
- Gradle 9.8.2 iniciou com daemon JVM em `/usr/lib/jvm/temurin-17-jdk-amd64`.
- Durante a configuração ForgeGradle, o subprocesso de Mavenizer foi executado com `/usr/lib/jvm/temurin-25-jdk-amd64/bin/java` e terminou com código 1.
- A causa imediata registrada foi HTTP 404 ao buscar:
  `https://maven.minecraftforge.net/de/oceanlabs/mcp/mcp_config/1.20.1-20230612.114412/mcp_config-1.20.1-20230612.114412.zip`
- O fallback em `libraries.minecraft.net` também retornou 404.
- O job registrou o artefato de evidências `18236773374`, mas o ZIP tem apenas 174 bytes; não contém JAR útil nem logs completos.

## Interpretação limitada

Há dois fatos a investigar, sem assumir ainda qual é a causa raiz:
1. A resolução do executável Java pelo subprocesso ForgeGradle/Mavenizer divergiu do Java 17 reportado pelo runner e pelo daemon.
2. A coordenada MCPConfig solicitada não foi encontrada nos dois repositórios consultados.

Não classificar isso como defeito do cliente DBU nem como bug confirmado do Forge. Não alterar versões, mappings ou dependências até reproduzir e verificar a origem da coordenada e a seleção do Java filho.

## Próximas ações

- **FORGE / DEVOPS:** instrumentar o ambiente do subprocesso e a configuração Java usada pelo Mavenizer; preservar Java 17 explícito em toda a cadeia.
- **CODEX:** revisar a configuração ForgeGradle, mappings e repositórios sem trocar versões por tentativa.
- **RADAR:** conferir a coordenada MCPConfig em fontes oficiais e registrar URL, versão e data.
- **PHOENIX:** somente corrigir após reproduzir uma causa controlável no laboratório.
- **OMEGA:** repetir build e regressão depois da correção.
- **ARGUS:** auditar os logs e a evidência do artefato separadamente.

## Critério de aceite para retomar TX206

1. O build completo passa em Java 17.
2. O MCPConfig usado pela versão declarada é obtido com sucesso e seu checksum/identidade é registrado.
3. Os testes de isolamento e o servidor descartável voltam a executar e passam.
4. A etapa `runClient` realmente inicia; logs mostram os marcadores de sessão e áudio.
5. Artefato contém logs completos e JARs com SHA-256 verificável.

## Guardrails

Nenhum merge em `main`, nenhuma publicação, nenhum uso de saves reais e nenhuma alteração de texturas do fundador.
