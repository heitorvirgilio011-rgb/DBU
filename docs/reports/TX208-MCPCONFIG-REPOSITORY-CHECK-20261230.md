# TX208 — checagem pública da coordenada MCPConfig

Data da consulta: 2026-12-30
Escopo: pesquisa pública para explicar o 404 observado no TX207; nenhuma dependência foi alterada.

## Resultado

A coordenada `de.oceanlabs.mcp:mcp_config:1.20.1-20230612.114412` não parece inexistente:
- O índice oficial de downloads Forge para MCPConfig 1.20.1 lista `20230612.114412` e SHA-1 `c7d29380ddb38becad7c0819b5b325e43bca23f0`.
- O índice público do repositório NeoForged lista o arquivo ZIP e metadados para a mesma coordenada.
- O log TX207 mostra 404 em `maven.minecraftforge.net` e `libraries.minecraft.net`; não mostra tentativa ao repositório NeoForged.

## Fontes consultadas em 30/12/2026

1. Forge — índice MCPConfig 1.20.1: https://files.minecraftforge.net/de/oceanlabs/mcp/mcp_config/index_1.20.1.html
2. NeoForged — índice Maven da coordenada: https://maven.neoforged.net/releases/de/oceanlabs/mcp/mcp_config/1.20.1-20230612.114412/
3. MavenRepository — metadados e repositório NeoForged: https://mvnrepository.com/artifact/de.oceanlabs.mcp/mcp_config/1.20.1-20230612.114412

## Interpretação e limite

A existência da coordenada é corroborada, mas ainda não prova que ForgeGradle 7.x possa ou deva resolver MCPConfig por NeoForged neste projeto. O 404 pode ser um problema de disponibilidade/rota do repositório configurado, e a divergência do Java do subprocesso permanece um segundo achado separado.

## Próxima experiência segura

Em branch de laboratório, instrumentar e testar resolução da mesma coordenada em um repositório Maven adicional, sem alterar a versão, mappings ou arquivos de produção. Antes de aplicar, confirmar que o artefato baixado corresponde ao SHA-1 oficial `c7d29380ddb38becad7c0819b5b325e43bca23f0`. Registrar o Java efetivo do subprocesso Mavenizer. Não copiar nem redistribuir o ZIP.

## Responsáveis funcionais

- RADAR: fontes e validação da coordenada.
- FORGE / DEVOPS: experimento de resolução e Java do subprocesso.
- CODEX: revisar impacto arquitetural antes de qualquer alteração persistente.
- PHOENIX: correção apenas após reprodução.
- OMEGA e ARGUS: regressão e auditoria independentes.

Critério de aceite: build completo em Java 17, coordenada MCPConfig validada por checksum, servidor descartável e cliente gráfico executados com logs íntegros.
