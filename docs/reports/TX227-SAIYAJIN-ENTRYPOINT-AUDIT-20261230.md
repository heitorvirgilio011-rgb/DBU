# TX227 — Auditoria dos entrypoints do Saiyajin e prontidão do primeiro ciclo jogável

**Data:** 2026-12-30  
**Frente:** B — alfa experimental Forge 1.20.1 / Java 17  
**Base:** `lab/tx226-forge-green-smoke-and-alpha-readiness-20261230`  
**Commit-base:** `8ceb39d9c368f2a8a187a835fa706a1fadd5c496`  
**Setores funcionais:** 02 Engenharia; 03 Game design; 04 Arte/UI; 06 Qualidade; 09 Infraestrutura; 12 Experiência.

## Objetivo delimitado

Antes de criar outra tela ou outro perfil, inspecionar os entrypoints atuais de criação de raça, menu de personagem, atributos e sincronização. Evitar duplicação e transformar a próxima etapa em um teste de aceitação reproduzível.

## Arquivos inspecionados

- `mod/src/main/java/br/com/dbu/experimental/core/PlayerProfile.java`
- `mod/src/main/java/br/com/dbu/experimental/core/RaceId.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/ClientHooks.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/client/ClientState.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/client/CharacterScreen.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/DbuMenuScreen.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/client/SkillsScreen.java`
- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStore.java`

## Achados confirmados por leitura estática

1. **Não criar uma segunda tela de personagem.** `CharacterScreen` já exibe raça, poder, Vida, Ki, Stamina, atributos e TP; também envia compras de atributos ao servidor via `DbuNet.Act.ATTRIBUTE`.
2. **Não criar outro seletor de raça.** `DbuMenuScreen` já percorre `RaceId.values()`, mostra prévia e inicia criação/troca pelo comando `dbu criar <id>` após confirmação.
3. **Atalho existente.** `ClientHooks` registra V para personagem; se ainda não existe personagem, abre `DbuMenuScreen`; caso contrário, abre `CharacterScreen`. B abre missões.
4. **Estado autoritativo no cliente.** `ClientState` mantém `OwnState` e `Fight` recebidos da rede; a classe declara que a cópia do cliente não decide regras de jogo.
5. **Raça Saiyajin existe.** `RaceId.SAIYAJIN` usa ID persistente `saiyajin`; IDs de raça são explicitamente protegidos contra alteração sem migração.
6. **Persistência experimental isolada.** `ProfileStore` armazena o perfil em `dbu2_experimental_v1` dentro de `Player.PERSISTED_NBT_TAG` e distingue ABSENT, VALID e PROTECTED.
7. **Compra de atributos é mediada pelo servidor.** A tela desabilita controles localmente por conveniência, mas envia o pedido ao servidor, que deve continuar sendo a autoridade sobre custo, limite e TP.

## Correção de expectativa do backlog

O item “criar/completar menu de atributos” da proposta inicial TX226 já existe no código inspecionado. Reimplementá-lo duplicaria UI e aumentaria risco de divergência. A próxima entrega deve ser integração e validação funcional, não uma segunda tela.

## Lacunas que a leitura estática não resolve

- Nenhum teste de criação Saiyajin em mundo descartável foi executado nesta rodada.
- Não foi demonstrado que o comando de criação persiste corretamente o perfil no servidor.
- Não foi demonstrado que a compra de atributo atualiza a tela após resposta de rede.
- Não foi demonstrado save/relog/reconnect do perfil recém-criado.
- Não foi demonstrada sessão de cliente jogável; o smoke TX226 foi somente inicialização.
- Não há execução de workflow associada ao commit TX226: a consulta de runs por SHA `8ceb39d9c368f2a8a187a835fa706a1fadd5c496` retornou lista vazia e o status combinado não apresentou checks. O relatório TX226 atribui os testes ao run #22, cujo HEAD é `ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d`, anterior ao commit TX226. Portanto, os testes do run #22 não validam automaticamente o commit TX226.

## Próxima entrega recomendada — TX228

**Dono funcional:** NEXUS + ORACLE; apoio de VAULT e SYNAPSE; SENTINEL automatiza; OMEGA repete; ARGUS audita separadamente.

### Teste de aceitação em instância descartável

1. Iniciar servidor e cliente com o mesmo JAR experimental, em mundo temporário.
2. Entrar sem perfil DBU e abrir V; confirmar que o seletor abre.
3. Criar Saiyajin; confirmar no servidor o ID persistente `saiyajin`.
4. Abrir V novamente; confirmar que `CharacterScreen` mostra raça, TP, Vida, Ki, Stamina e níveis.
5. Comprar um nível de atributo com TP suficiente; confirmar débito e nível no estado recebido do servidor.
6. Sair normalmente, reiniciar a instância e reconectar; confirmar raça, TP e atributo preservados.
7. Repetir a mesma requisição de compra/recompensa quando aplicável; confirmar ausência de duplicação.
8. Guardar log do servidor, log do cliente, versão do JAR e SHA-256 do artefato testado.

### Critério de aceite

Todos os passos acima reproduzidos no mesmo commit/artefato; nenhuma alteração em `main`, instalação principal, saves reais ou texturas do fundador. Até lá, status = **aguardando validação funcional**.

## Pesquisa tecnológica desta rodada

- Documentação oficial Forge 1.20.1: JDK 17 de 64 bits como pré-requisito.
  https://docs.minecraftforge.net/en/1.20.1/gettingstarted/
- Página oficial de downloads Forge 1.20.1: 47.4.32 indicada como Latest e Recommended; listagem data essa versão em 2026-12-18.
  https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Repositório oficial Forge: tabela de Java indica Java 17 para Minecraft 1.18–1.20.4.
  https://github.com/MinecraftForge/MinecraftForge

## Governança

Somente branch experimental e documentação nesta rodada. Nenhum código de gameplay foi alterado; nenhum build ou teste de jogo foi executado nesta rodada. Sem código copiado de DMZ/DBC, sem publicação, monetização, gastos ou alteração de saves reais. Texturas permanecem exclusivas do fundador.
