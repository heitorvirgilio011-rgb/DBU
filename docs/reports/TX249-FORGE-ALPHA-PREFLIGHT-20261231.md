# TX249 — Preflight do alfa Forge isolado (Frente B)
Data local: 2026-12-31
Branch: `lab/tx237-frontal-guard-event-routing-20261231`
Escopo: inspeção estática de configuração e trilha CI; sem build executado nesta rodada.

## 1. Resultado do preflight
- `mod/gradle.properties`: Minecraft `1.20.1`, Forge `47.4.32`, mappings oficiais `1.20.1`, mod `0.0.28-tx153-bootstrap`.
- `mod/build.gradle`: toolchain Java `17`; define execuções Forge `client`, `server`, `gameTestServer`; o diretório de cliente usa `build/tx218-client-run` por padrão e verifica que ele não se sobrepõe ao diretório `run` do servidor.
- `mod/gradle/wrapper/gradle-wrapper.properties`: Gradle Wrapper `9.8.2-bin`, com SHA-256 fixado `21bd5da2de49b642904077f38c0efdc7778e92b3ed0889392dca61b97e389607`.
- `mod/build.gradle` configura as suítes puras no `check` e `jar` exclui GameTests/estrutura de teste do artefato final.

## 2. Conferência pública de tecnologia
A página oficial de downloads do Forge, consultada em 2026-12-31, lista Forge 1.20.1 **47.4.32** como Latest e Recommended, arquivo datado de 2026-12-18. O README oficial do Forge informa Java 17 para Minecraft 1.18–1.20.4.
- https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- https://github.com/MinecraftForge/MinecraftForge

A configuração versionada do laboratório coincide com a referência pública atual.

## 3. Trilha de execução — limite comprovado
- TX248 foi criado no commit `139de5ffd6b5a5aae6c97c39083ad5d28ababfb5`.
- A consulta de workflow runs para esse SHA, evento `push`, retornou lista vazia. Portanto, **não há CI nova vinculada ao commit TX248**.
- O relatório TX247 documenta um run anterior (TX205 #31) em outro SHA: `191aad38c5bf5d5abc1c698e0ce474d45c5ae335`, com 61 GameTests obrigatórios aprovados, servidor descartável e smoke Xvfb. Isso não substitui uma execução do estado atual da branch nem prova um JAR produzido após TX248.
- Não foi executado Gradle localmente nesta rodada e não foi gerado JAR novo. Não declarar compilação, inicialização real ou teste de jogo nesta TX249.

## 4. Diagnóstico de prioridade
O preflight estático não aponta incompatibilidade de versões: Forge 47.4.32 e Java 17 estão alinhados. O bloqueio agora é **evidência de execução no commit atual**: falta workflow/run associado à cabeça da branch com build, GameTests, servidor descartável, cliente isolado e artefatos com hash.

## 5. Próxima ação operacional
Responsáveis funcionais: DEVOPS + SANDBOX + FORGE.
1. Obter o SHA atual da branch e confirmar que o workflow de validação está habilitado para push nela.
2. Executar a matriz já configurada sem tocar em `main`, instalação principal ou saves reais.
3. Arquivar logs completos, JARs e SHA-256; confirmar inicialização de servidor descartável e cliente em diretório separado.
4. Só então retomar a implementação NPC da Frente A, em alternância com a Frente B, sem bloquear o alfa por falta de evidência documental.

## 6. Critério de aceite TX249
Preflight de versões/configuração confirmado; build e jogo permanecem **AGUARDANDO EXECUÇÃO**. Gate 2 continua ABERTO. Nenhum código de gameplay alterado, nenhum merge, publicação, monetização ou acesso a saves reais.
