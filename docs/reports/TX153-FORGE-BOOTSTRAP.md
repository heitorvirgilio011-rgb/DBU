# TX153 — Bloqueio da Frente B resolvido (27/12/2026)

Issue: #38. Branch: `lab/tx153-forge-bootstrap-20261227`, criada a partir da `main`. Sem merge.

## Diagnóstico

O bloqueio era do executor do JARVIS (JDK 21, sem Gradle, sem projeto), não do DBU. No computador do fundador já existia um laboratório com JDK 17 e um mod experimental que compilava com Forge 47.4.0. Esta rodada refez o ambiente a partir do MDK oficial atual, 47.4.32.

## Resultado

| Nível | Status | Evidência |
|---|---|---|
| 1. Java 17 | PASS | Temurin 17.0.21.1+2, 64 bits; SHA-256 do zip igual ao publicado pela Adoptium (`logs/01-versao.log`) |
| 2. Projeto Forge compilado | PASS | `gradlew build`: BUILD SUCCESSFUL em 11m20s (`logs/02-build.log`) |
| 3. JAR identificado | PASS | `dbuexperimental-0.0.28-tx153-bootstrap.jar`, 599261 bytes |
| 4. Minecraft com Forge e o mod | PASS | Cliente 1.20.1 com Forge 47.4.32 carregou o JAR, entrou num mundo descartável e fechou com saída 0 (`logs/04-jar-*.log`) |

SHA-256 do JAR: `f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd`

Suítes de regras, dentro do `build`: todas PASS. GameTests no Forge 47.4.32: 60 de 60 (`logs/05-gametest.log`).

## O que está nesta branch

- `docs/lab/tx153/projeto`: projeto Forge mínimo, com Gradle Wrapper e um mod vazio (`dbubootstrap`). Foi compilado em separado: PASS (`logs/07-build-publico.log`). Não foi aberto no Minecraft.
- `docs/lab/tx153/scripts`: scripts usados no Windows. Dependem da estrutura de pastas do laboratório e servem de referência.
- `docs/lab/tx153/logs`: logs, com o nome de usuário do Windows trocado. Do instalador do Forge, só as últimas 40 linhas.

**O código do mod e o JAR não estão aqui**, por decisão do fundador, porque o repositório é público. Os logs 01 a 05 são do mod completo, que não pode ser recompilado só com esta branch.

## Como repetir em outro executor

    cd docs/lab/tx153/projeto
    ./gradlew build

- O Gradle Wrapper baixa o Gradle 9.8.2; não é preciso instalar Gradle.
- O projeto pede Java 17. Com só o JDK 21 instalado, o plugin foojay do MDK deve baixar o JDK 17 sozinho. **NOT RUN**: não testado em Linux nem com JDK 21.
- O executor precisa acessar: `services.gradle.org`, `plugins.gradle.org`, `maven.minecraftforge.net`, `repo.maven.apache.org`, `libraries.minecraft.net`, `piston-meta.mojang.com`, `piston-data.mojang.com`, `api.foojay.io` e `github.com`. Lista montada pelas ferramentas usadas, não por captura de rede.
- A primeira compilação decompila o Minecraft: 11 minutos aqui, com 4 GB de memória reservados nessa etapa. As seguintes levam segundos.

## Mudanças e correções

- O MDK 47.4.32 usa ForgeGradle 7 e Gradle 9.8.2. O `build.gradle` antigo (ForgeGradle 6, Gradle 8.8) foi refeito sobre o do MDK novo.
- Gradle 9 falha quando há classes de teste sem JUnit. A checagem foi desligada, e as seis suítes próprias agora rodam dentro do `build`.
- Código Java do mod: nenhuma alteração em relação à rodada anterior. Não houve erro de compilação, só avisos de métodos obsoletos.
- Texturas: nenhuma criada ou alterada.

## Downloads conferidos por SHA-256

- MDK 1.20.1-47.4.32: `daf19f3637459ad5d8a6d1749704444dde186355f960e815c28190e56b0810e0`
- Instalador 1.20.1-47.4.32: `bb9c8b89d6ec14ada5b9c7bd46c9465f6cda655e6dac5a9dd4ebf0d53d0c88c3`
- JDK 17.0.21.1+2 (Windows x64): `eafba0944f777abdc74d5aad16049c9b5a1275b6ce99e2939ba9f7f3e6f08c87`

## Limites

- O cliente foi aberto em modo local, sem conta e sem servidor, numa cópia de um mundo de laboratório.
- O teste do JAR cobre carregar, entrar no mundo, mostrar o HUD e fechar. Não cobre combate nem missão.
- NOT RUN: servidor dedicado (depende de o fundador aceitar o EULA), dois jogadores, desempenho, validação independente.
- Nenhum Gate foi declarado aprovado.

## Próxima tarefa

1. JARVIS: rodar `./gradlew build` do projeto mínimo no executor dele e registrar o log.
2. Fundador: decidir como compartilhar o código do mod, por exemplo num repositório privado.
3. Testar com o JAR o ciclo da issue #38: criar personagem, carregar Ki, atacar, salvar, sair e voltar.
