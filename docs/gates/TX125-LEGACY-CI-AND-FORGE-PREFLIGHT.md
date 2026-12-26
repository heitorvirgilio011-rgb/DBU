# DBU TX125 — Auditoria do pipeline legado e preflight Forge

Data: 2026-12-26 (America/Sao_Paulo)
Base de laboratório: TX124 / contrato de concorrência
Escopo: leitura somente do repositório privado legado `heitorvirgilio011-rgb/DBUltimate`; nenhuma alteração nele, nenhum workflow disparado.

## Evidência recuperada do GitHub

1. `DBUltimate/README.md` (main): descreve repositório privado DBU Minecraft 1.20.1, Forge 47.3.0 / Java 17; declara que o código completo 1.5.4 r3 ainda precisa ser enviado e que o workflow sozinho não gera JAR.
2. `.github/workflows/compilar-mod.yml` (main): workflow manual e por push em main, executa em ubuntu-latest com setup Java 17; valida build.gradle/settings.gradle/gradlew/wrapper/src/tools; executa quatro smoke checks; depois `./gradlew build`; exige `build/libs/dragonballultimate-1.5.4.jar`; publica artefato GitHub Actions por 14 dias.

## Achados e riscos

- O workflow é infraestrutura CI, não prova de que a fonte esteja presente nem de que exista JAR.
- O README e o workflow indicam Forge 47.3.0; a página oficial consultada nesta rodada lista Forge 1.20.1-47.4.32 como Latest e Recommended, publicada em 2026-12-18. Isso é uma diferença de versão a avaliar, não autorização para atualizar o legado.
- O workflow é acionado por push na main ou manualmente. Não foi disparado.
- O passo "Publicar JAR" envia artefato ao armazenamento de Actions; embora não seja um GitHub Release público, ainda é uma ação de upload. Nenhum upload foi iniciado nesta rodada.
- O README instrui enviar código legado para main. Isso conflita com a regra atual de não alterar legado/branch oficial sem parecer e aprovação do fundador. Não executar essas instruções automaticamente.

## Preflight técnico confirmado nesta execução

- Runtime disponível no ambiente: OpenJDK 21.0.12.1.
- `javac` disponível: 21.0.12.1.
- JDK 17 não detectado.
- Gradle instalado no PATH: não detectado.
- DNS para `maven.minecraftforge.net`: sem resolução nesta execução.
- A documentação Gradle consultada diz que Gradle requer JDK 17+ para execução; toolchains separam JVM do Gradle e JDK usado para compilar. Para o alvo Forge 1.20.1, manter Java 17 como baseline reproduzível.

## Fontes públicas verificadas nesta rodada

- Forge 1.20.1 downloads: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
  - 47.4.32, Latest e Recommended; data 2026-12-18.
  - MDK SHA-1 publicado: bddc4cafd9e0d28d504e59a77e2eb092d7516502.
- Gradle compatibility: https://docs.gradle.org/current/userguide/compatibility.html
- Gradle toolchains: https://docs.gradle.org/current/userguide/toolchains.html
- Gradle installation: https://docs.gradle.org/current/userguide/installation.html
- Mirror index (existência/listagem, não download verificado): https://mirror.lzu.edu.cn/bmclapi/net/minecraftforge/forge/1.20.1-47.4.32/

## Próximos responsáveis funcionais

- ATHENA / THEMIS: classificar o repositório DBUltimate como legado protegido e impedir instruções automáticas de upload para main.
- CODEX / FORGE: preparar uma branch de laboratório nova, separada do DBUltimate, com Forge 47.4.32 e Java 17.
- DEVOPS: obter runtime JDK 17 e wrapper por meios verificáveis; não assumir que bytecode `--release 17` substitui JVM 17.
- SANDBOX: executar build somente depois de validar MDK por checksum.
- SENTINEL: registrar logs de build e inicialização em instância descartável.

## Critérios de aceite da próxima etapa

1. MDK baixado e SHA-1 conferido contra o valor oficial.
2. JDK 17 real confirmado por `java -version` e `javac -version`.
3. Gradle Wrapper executado com versão registrada.
4. Build em repositório de laboratório separado.
5. JAR identificado por SHA-256.
6. Inicialização em instância descartável e log de jogo preservado.

## Limites

Nenhuma fonte foi enviada ao repositório privado. Nenhum workflow foi disparado. Nenhum JAR foi produzido. Nenhum teste no Minecraft ou servidor foi executado. Nenhum save real foi lido ou alterado. Não houve publicação de release nem merge. Gate 2 permanece PENDING.
