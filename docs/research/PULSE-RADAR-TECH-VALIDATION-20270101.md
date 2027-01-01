# PULSE + RADAR — validação tecnológica diária

Data da consulta: 2027-01-01  
Escopo: Forge 1.20.1, Java 17 e isolamento entre JVM do Gradle e toolchain.  
Contato externo: nenhum.

## Fontes públicas consultadas

1. Forge Downloads — Minecraft 1.20.1  
   https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html  
   Consulta: 2027-01-01. A página lista Forge 47.4.32 como Latest e Recommended, com publicação em 2026-12-18. Impacto: fixar a versão do laboratório em vez de usar faixa dinâmica. Viés/limite: fonte primária do próprio projeto Forge; não mede adoção comunitária.

2. Gradle Daemon  
   https://docs.gradle.org/current/userguide/gradle_daemon.html  
   Consulta: 2027-01-01. Documenta que Gradle Client e Daemon podem executar em JVMs diferentes e descreve org.gradle.java.home e daemon JVM criteria. Impacto: diagnóstico deve registrar java.home no daemon, não apenas JAVA_HOME no shell. Viés/limite: documentação normativa, não evidência do ambiente específico do DBU.

3. Gradle Toolchains  
   https://docs.gradle.org/current/userguide/toolchains.html  
   Consulta: 2027-01-01. Diferencia JVM do daemon, compilador, launcher e testes; mostra configuração de toolchain Java 17. Impacto: fixar Java 17 para compilação e execução de testes do mod. Viés/limite: documentação genérica Gradle, compatibilidade do ForgeGradle ainda precisa ser testada no workflow TX243.

4. MinecraftForge — repositório oficial  
   https://github.com/MinecraftForge/MinecraftForge  
   Consulta: 2027-01-01. A tabela de requisitos lista Java 17 para Minecraft 1.18–1.20.4. Impacto: confirma o requisito de runtime para Minecraft 1.20.1. Viés/limite: fonte primária; não substitui teste no ambiente de CI.

## Deduplicação e frequência independente

As fontes 1 e 4 são fontes primárias diferentes, mas ambas mantidas pelo ecossistema Forge; não são tratadas como duas medições independentes de adoção. As fontes 2 e 3 pertencem à documentação Gradle e cobrem mecanismos distintos. Não foram encontradas estatísticas públicas comparáveis de frequência de uso do Forge 47.4.32 nesta rodada; registrar como lacuna, sem estimar.

## Decisão
- Fixar Forge 1.20.1-47.4.32.
- Fixar Java toolchain 17.
- Registrar JVM do daemon e compilador separadamente.
- Não atualizar versões antes do build reproduzível.
- Não inferir bugs de terceiros a partir de documentação.

Responsáveis funcionais: PULSE (pesquisa de demanda/tecnologia), RADAR (fontes), ARCHIVE (registro), CODEX (decisão técnica).
