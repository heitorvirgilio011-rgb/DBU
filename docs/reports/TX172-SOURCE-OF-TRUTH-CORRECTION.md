# TX172 — Correção da fonte de verdade do alfa DBU 2.0

Data: 2026-12-28 (UTC)
Issue operacional: #38
Branch-base: `lab/tx155-codigo-mod-20261227` (`a7959ad2189587ff7d22974c796dd044ecc0332f`)
Nova branch: `lab/tx172-source-of-truth-correction-20261228`

## Objetivo
Corrigir o diagnóstico TX171, que tratou o repositório privado `DBUltimate` (legado 1.5.x) como se fosse o destino do novo DBU 2.0. Separar fonte do DBU 2.0, legado 1.5.x e evidências históricas de build.

## Evidências verificadas nesta rodada

1. O repositório privado `heitorvirgilio011-rgb/DBUltimate` tem na raiz `.github/`, `CLAUDE.md`, `DBU-SINCRONIZACAO.md`, `GITHUB_ACTIONS_GUIA.md` e `README.md`. O README descreve o pacote 1.5.4 r3 e a sincronização distingue a fonte r3 do binário r4. Esse repositório é legado 1.5.x, não a fonte principal do novo DBU 2.0.
2. A issue oficial #1 registra a decisão de DBU 2.0 autoral novo do zero, mantendo DMZ-LAB separado e preservando histórico.
3. A branch pública `lab/tx155-codigo-mod-20261227` contém `mod/` com projeto Forge, `build.gradle`, `gradlew`, `gradle/wrapper/gradle-wrapper.jar`, `src/main/java` e `src/test/java`. O relatório TX155 declara 175 arquivos de projeto.
4. O relatório TX155 declara build + seis suítes puras PASS em Windows/JDK 17 com cache Gradle já preparado e GameTests Forge 47.4.32 PASS, 60/60. A mesma fonte declara Linux/sem cache/JDK 21, cliente e servidor dedicado NOT RUN. São evidências históricas registradas, não execução independente desta rodada.
5. A branch TX155 contém Wrapper JAR (blob Git `e6441136f3d4ba8a0da8d277868979cfbc8ad796`) e `gradle-wrapper.properties` sem `distributionSha256Sum`.
6. A branch TX170 contém a propriedade de checksum da distribuição Gradle 9.8.2. O valor coincide com a lista oficial do Gradle: `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`. O Wrapper JAR da branch TX170 ainda não teve seu SHA-256 calculado nesta rodada.
7. O ambiente local disponível nesta execução tem OpenJDK/Javac 21.0.12.1, sem Gradle global, 30 GB livres. Não tem JDK 17. A tentativa de `git clone` falhou por DNS (`Could not resolve host: github.com`). Portanto não foi possível executar build novo neste executor.
8. GitHub Actions no repositório DBU retornou `total_count=0` nesta consulta. Não foi disparado runner hospedado, para manter custo zero.
9. A página oficial do Forge consultada nesta rodada lista Forge 1.20.1 Recommended 47.4.32, publicado em 2026-12-18.

## Correção do diagnóstico TX171
A frase “fonte completa ausente” é verdadeira apenas para o repositório privado legado `DBUltimate`, não para o laboratório DBU 2.0. Existe fonte experimental do DBU 2.0 na branch TX155. Não devemos perseguir a fonte r4 do legado como pré-requisito do alfa novo, nem importar r3/r4.

## Estado técnico honesto
- Código experimental DBU 2.0 em branch: PRESENTE.
- Build histórico Windows/JDK17 + cache: PASS (evidência TX155).
- GameTests históricos Forge: PASS 60/60 (evidência TX155).
- Build limpo reproduzível em Linux/sem cache: NOT RUN.
- Build nesta rodada: NOT RUN (executor sem JDK17 e sem DNS para GitHub).
- Cliente Minecraft descartável: NOT RUN.
- Servidor dedicado / dois clientes: NOT RUN.
- JAR verificável disponível nesta rodada: não localizado/confirmado.
- Gate 2: PENDENTE; não há base para declarar aprovação.

## Próximo trabalho e critérios de aceite
1. SANDBOX/DEVOPS: fornecer executor isolado sem custo com JDK 17 e acesso a dependências oficiais, ou documentar procedimento local reproduzível.
2. AEGIS/FORGE: verificar SHA-256 real do Wrapper JAR antes de executar `./gradlew`; manter URL e checksum da distribuição pinados.
3. FORGE: executar `./gradlew clean build` sem cache preexistente e registrar versões/logs.
4. SENTINEL: repetir as seis suítes e GameTests; OMEGA repetir regressões separadamente.
5. Testar cliente e servidor em instâncias descartáveis; obter log de inicialização, tamanho e SHA-256 do JAR.
6. ARGUS auditar as evidências sem reutilizar o relatório TX155 como validação independente.

## Responsabilidades funcionais
- JARVIS: coordenação e correção da fonte de verdade.
- ATHENA/ARCHIVE: inventário e reconciliação de branches/artefatos.
- CODEX: arquitetura e revisão de dependências.
- DEVOPS/SANDBOX/FORGE: executor e compilação.
- AEGIS: integridade da cadeia de build.
- SENTINEL/OMEGA: testes e regressão independentes.
- ARGUS: auditoria final.
- Fundador: aprovação estratégica; nenhum merge oficial autorizado por este registro.

## Limites
Nenhum arquivo de produção alterado, nenhum merge, nenhum runner hospedado iniciado, nenhuma publicação/monetização/gasto. Nenhum save real ou instalação principal tocados. Texturas não foram criadas ou alteradas.
