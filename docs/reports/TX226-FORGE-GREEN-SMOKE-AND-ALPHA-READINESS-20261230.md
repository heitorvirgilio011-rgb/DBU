# TX226 — Forge green smoke e readiness do alfa
**Data:** 2026-12-30  
**Setores:** 02 Engenharia / 06 Qualidade / 09 Infraestrutura / 12 Experiência  
**Frente:** B — validação executável do laboratório Forge  
**Branch:** `lab/tx226-forge-green-smoke-and-alpha-readiness-20261230`  
**Base:** TX212, commit `84ed1fbd0e79d8f6da26a72c57681d96623f9bb7`

## Objetivo delimitado
Validar a evidência mais recente do pipeline Forge 1.20.1/Java 17, inspecionar o artefato ZIP real e separar build, servidor, cliente e gameplay.

## Evidência primária consultada
- Workflow run #22: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52793348639
- Run ID: `52793348639`
- Head branch: `lab/tx212-ci-evidence-recovery-20261230`
- Head SHA executado: `ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d`
- Job `forge-build`: ID `163412019456`, conclusão `success`.
- Artefato: `tx205-forge-build-evidence`, ID `18259123359`, 1.161.759 bytes, digest ZIP `sha256:d36b5458f7a7ebe18b4e04217db98a153daabe54175a4e90f28230173785acdf`.
- O ZIP foi baixado, extraído e inspecionado. Contém 14 arquivos, incluindo dois JARs e logs.

## Resultados reais do build
- Runner: Ubuntu 26.04.1.
- JDK Temurin: 17.0.21+2.
- Gradle: 9.8.2; launcher e daemon registrados como Java 17.
- ForgeGradle: 7.0.
- Mavenizer: 0.5.21; finalizou em 2m37s. O texto `Cache miss!` aparece como diagnóstico informativo e não impediu a build.
- `compileJava`, `compileTestJava`, `jar`, `renameJar`, `assemble`, `test`, `check` e `build` concluíram.
- Seis avisos de API Java/Forge depreciada; não houve falha de compilação.

## Testes automatizados executados
- CombatSelfTest: 219/219 PASS.
- CoreSelfTest: 79 verificações PASS.
- ProgressionSelfTest: 287/287 PASS.
- FormSelfTest: 59/59 PASS.
- CustomizationSelfTest: 1.871 verificações, 0 falhas.
- StorySelfTest: 17 PASS, 0 FAIL.
- O log também registra `test` e `check` concluídos.

## Evidência de servidor e cliente — não confundir categorias
- Servidor dedicado descartável: alcançou marcador `Done`, registrou namespace GameTest `dbuexperimental`, recebeu `stop` e encerrou graciosamente. Smoke aprovado.
- Cliente Xvfb: chegou a `Reloading ResourceManager` e `Sound engine started`; observação limitada de 90 segundos terminou pelo timeout esperado. Smoke de inicialização aprovado.
- `tx206-client-smoke.log` está vazio; o log efetivo do cliente é `tx210-client-smoke.log`.
- Não há evidência de menu jogável, controle de personagem, combate em partida, HUD funcional ou sessão multiplayer. Não declarar alfa jogável concluído.
- O servidor registrou namespace GameTest habilitado; este run não demonstra, por si só, que uma suíte Forge GameTest foi executada.

## JARs presentes no artefato
1. `dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar` — 598.435 bytes  
   SHA-256: `f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2`
2. `dbuexperimental-0.0.28-tx153-bootstrap.jar` — 599.261 bytes  
   SHA-256: `f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd`

O JAR contém classes de núcleo, perfil, treino, combate, persistência e recursos de idioma. Trata-se do bootstrap experimental TX153; os nomes não indicam uma versão final do alfa.

## Achado de configuração e correção do histórico
- O workflow TX205 no branch TX212 declara `workflow_dispatch` e está ativo. A afirmação TX225 de que o workflow não oferecia gatilho manual estava incorreta quanto ao YAML. O conector disponível nesta execução não expõe a ação de dispatch; a execução real #22 já ocorreu por `push`.
- O branch TX212 atualmente aponta para `84ed1fbd0e79d8f6da26a72c57681d96623f9bb7`, enquanto o run #22 executou o commit anterior `ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d`. Portanto, a evidência do run não deve ser atribuída ao conteúdo posterior sem comparar os diffs.
- O workflow contém uma inconsistência de nome de arquivo: cria `tx206-client-smoke.log` vazio, enquanto a saída real é gravada em `tx210-client-smoke.log`. O coletor inclui ambos e o manifesto identifica corretamente o vazio e o log real.
- O diagnóstico TX221 do run registra launcher/daemon Java 17. Não foi observado Mavenizer em Java 25 nesse run; a observação anterior de outro run não prova causalidade de timeout.

## Decisão / próxima tarefa
A infraestrutura mínima para construir, iniciar servidor descartável e inicializar cliente gráfico está comprovada no commit executado. Próxima entrega da Frente B: inspecionar contratos e entrypoints atuais do personagem Saiyajin e escolher uma fatia jogável mínima (spawn/perfil + menu de atributos), sem mexer em texturas. Antes de declarar sucesso, exigir novo run no HEAD correspondente e smoke funcional dentro de mundo descartável.

**Aceite TX226:** evidência primária baixada e inspecionada; hashes dos JARs reproduzidos localmente; build, suítes, servidor e smoke de inicialização do cliente documentados com limites explícitos.

## Governança
Somente branch experimental. Nenhum merge em `main`, publicação, monetização, gasto, alteração de instalação principal ou saves reais. Sem código DMZ/DBC. Texturas exclusivas do fundador.
