# DBU TX126 — Forge MDK acquisition attempt and bootstrap gate

Data: 2026-12-26 (America/Sao_Paulo)
Base: TX125, branch lab/tx125-legacy-ci-audit-20261226
Scope: Frente B, aquisição e validação do MDK Forge 1.20.1-47.4.32. Nenhuma alteração em DBUltimate, main, instalações Minecraft ou saves.

## Último registro lido

Foi recuperado do GitHub o arquivo docs/gates/TX125-LEGACY-CI-AND-FORGE-PREFLIGHT.md (blob SHA 04210cd6b6afe41da28aec214a2a63fced45ddd3). TX125 registra OpenJDK/Javac 21, ausência de JDK 17 e Gradle no PATH, DNS Forge sem resolução e ausência de build/JAR/teste em jogo.

## Fonte pública atualizada nesta rodada

Página oficial Forge 1.20.1:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

Consulta em 2026-12-26 mostra Forge 47.4.32 como Latest e Recommended, publicado em 2026-12-18.
MDK oficial: forge-1.20.1-47.4.32-mdk.zip
SHA-1 oficial: bddc4cafd9e0d28d504e59a77e2eb092d7516502
Gradle declarado pela distribuição: 1.20.1-47.4.32

Espelho LZU:
https://mirror.lzu.edu.cn/bmclapi/net/minecraftforge/forge/1.20.1-47.4.32/
A listagem pública mostra MDK de 94.7 KiB, datado de 2026-12-19. A listagem não prova integridade do arquivo.

## Tentativa concreta

1. A URL direta do artefato foi identificada na página oficial:
   https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.32/forge-1.20.1-47.4.32-mdk.zip
2. Tentativa de baixar o arquivo oficial para /tmp/forge-1.20.1-47.4.32-mdk.zip: FALHOU.
3. Tentativa anterior de baixar a URL do espelho LZU: FALHOU.
4. A abertura do artefato binário pela ferramenta de consulta web também não ficou acessível.
5. Nenhum arquivo MDK local foi produzido; portanto, nenhum SHA-1 foi calculado ou comparado.

## Correção de precisão técnica

A documentação atual do Gradle indica que Gradle 9.9.4 requer JVM 17–27 para executar. Java 17 é compatível para executar Gradle a partir de 7.3. Toolchains permitem fixar o compilador Java 17 separadamente do JVM que executa Gradle:
- https://docs.gradle.org/current/userguide/compatibility.html
- https://docs.gradle.org/current/userguide/toolchains.html

Para o alvo Minecraft/Forge 1.20.1, o aceite do DBU continua exigindo JDK 17 real para execução de Gradle e compilação, não apenas bytecode --release 17 produzido por JDK 21. Não se deve atualizar automaticamente o Gradle wrapper fornecido pelo MDK.

## Estado da Frente B

- Versão Forge escolhida para o laboratório: 1.20.1-47.4.32.
- MDK adquirido: NÃO.
- SHA-1 validado: NÃO.
- JDK 17: NÃO detectado na última inspeção TX125; não houve instalação nesta rodada.
- Gradle Wrapper: não executado.
- Projeto Forge isolado: ainda não criado a partir do MDK.
- JAR: não produzido.
- Inicialização em instância descartável: não executada.
- Teste em servidor: não executado.

## Retomada exata

1. Obter o arquivo MDK por navegador ou rede com acesso ao domínio oficial/espelho.
2. Calcular SHA-1 local: bddc4cafd9e0d28d504e59a77e2eb092d7516502.
3. Se divergir, descartar o arquivo e não extrair.
4. Instalar/selecionar JDK 17 e registrar java -version, javac -version e JAVA_HOME.
5. Extrair em diretório novo e isolado; preservar gradlew, gradle/wrapper e build.gradle fornecidos.
6. Executar ./gradlew --version e ./gradlew build, guardando logs completos.
7. Calcular SHA-256 do JAR resultante.
8. Só então preparar instância descartável Forge 1.20.1 e guardar latest.log/crash-reports.
9. Nenhum artefato deve ser enviado a release ou branch oficial.

## Responsáveis funcionais e aceite

- FORGE + DEVOPS: aquisição do MDK e JDK 17; aceite: checksum MDK confere e versões de java/javac/Gradle registradas.
- SANDBOX: extração isolada; aceite: diretório sem vínculo com DBUltimate e sem saves reais.
- CODEX: revisar configuração de build antes da primeira compilação.
- SENTINEL: build e smoke test; aceite: log completo, JAR com SHA-256 e inicialização confirmada.
- ARGUS: auditoria separada dos logs e limites de segurança.
- Fundador: aprovar qualquer promoção para projeto oficial.

## Outros bloqueios administrativos observados

A tabela funcional fornecida em 20/12 contém 12 setores e 58 funções (soma aritmética das quantidades listadas), embora a meta declarada seja 14 setores e 60 funções. ATHENA deve propor os dois setores e duas funções ausentes para aprovação; não inventar nomes nem atribuições.

## Decisão

TX126 entrega diagnóstico verificável da aquisição, não entrega executável. A tentativa de download falhou nesta execução; a Frente B permanece bloqueada no pré-requisito MDK/JDK 17. Não declarar compilação, JAR ou teste de jogo. Continuar no próximo ciclo por meio de uma rota de aquisição disponível, sem paralisar tarefas independentes de contratos/testes de persistência.

Gate 2: PENDING.
