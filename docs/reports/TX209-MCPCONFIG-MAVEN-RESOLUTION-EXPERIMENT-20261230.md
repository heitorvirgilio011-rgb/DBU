# TX209 — experimento isolado de resolução MCPConfig

Data: 2026-12-30 (UTC)
Branch: `lab/tx209-mcpconfig-maven-resolution-20261230`
Base: `437b5932c520a01cce6545e7d6f2aa38285164ad`

## Objetivo
Testar uma única hipótese controlada para o HTTP 404 do TX207: disponibilizar o repositório Maven público NeoForged como fallback de resolução da coordenada MCPConfig já existente, sem alterar Minecraft, Forge, mappings, versão do artefato ou código de domínio.

## Evidência prévia
- TX207: ForgeGradle/Mavenizer falhou ao obter `de.oceanlabs.mcp:mcp_config:1.20.1-20230612.114412` nos dois endpoints registrados no log.
- TX208: índice oficial Forge lista a versão e SHA-1 `c7d29380ddb38becad7c0819b5b325e43bca23f0`.
- Índice Maven NeoForged lista POM, ZIP e metadados de checksum para a mesma coordenada.
- Fontes consultadas: https://files.minecraftforge.net/de/oceanlabs/mcp/mcp_config/index_1.20.1.html e https://maven.neoforged.net/releases/de/oceanlabs/mcp/mcp_config/1.20.1-20230612.114412/

## Alteração experimental
Em `mod/build.gradle`, foi adicionado o repositório `https://maven.neoforged.net/releases` ao bloco de repositórios antes de `minecraft.mavenizer(it)`. Nenhuma versão, mapping ou dependência foi trocada.

O workflow TX205 foi atualizado somente para permitir execução na branch TX209. A execução deverá ser avaliada pelo run gerado pelo push.

## Java filho — limite do diagnóstico
A etapa TX221 existente não mede de forma confiável o Java efetivo do subprocesso Mavenizer: a variável `GRADLE_JAVA_HOME` é impressa a partir de `JAVA_HOME` no shell, não da JVM filha observada. Portanto, o caminho Java 25 relatado no TX207 permanece uma observação do log anterior, mas sua origem ainda não está isolada. Não declarar a divergência corrigida por esta mudança.

## Critério de avaliação
1. A compilação ultrapassa a resolução MCPConfig.
2. O artefato obtido corresponde à identidade oficial; comparar SHA-1 com `c7d29380ddb38becad7c0819b5b325e43bca23f0` quando o ZIP estiver disponível no runner.
3. Registrar a JVM real usada por Gradle e por Mavenizer sem inferir a segunda a partir de JAVA_HOME.
4. Se build passar, continuar para isolamento, servidor descartável e cliente gráfico; se falhar, capturar o primeiro erro e parar antes de etapas dependentes.

## Guardrails
Somente laboratório. Sem merge em main, publicação, monetização, uso de saves reais ou alteração de texturas do fundador. A mudança ainda não é uma correção aceita: aguarda resultado de CI, OMEGA e ARGUS.

## Responsáveis funcionais
FORGE/DEVOPS: experimento; RADAR: proveniência/checksum; CODEX: revisão da configuração; PHOENIX: correção após reprodução; OMEGA: regressão; ARGUS: auditoria independente.
