# TX188 — Regressão de recompensa única da missão Saiyajin

Data: 2026-12-28
Branch: `lab/tx188-mission-reward-idempotency-20261228`
Base: `lab/tx155-codigo-mod-20261227`
Escopo: Frente A (contrato de progressão/persistência) com avanço útil independente do bloqueio de execução Forge. Nenhuma alteração em código de produção ou branch oficial.

## 1. Últimos registros lidos
- TX187: auditoria estática do grafo de build/artefatos; Gradle/build não executados.
- TX186: baseline TX155 é Java 17, Minecraft 1.20.1, Forge 47.4.32, Gradle Wrapper 9.8.2.
- Issue #38: critérios exigem recompensa única após save/relog e distinção entre testes lógicos, build, cliente e servidor.
- Arquivos TX155 lidos nesta rodada:
  - `mod/src/main/java/br/com/dbu/experimental/core/PlayerProfile.java`
  - `mod/src/test/java/br/com/dbu/experimental/core/progression/ProgressionSelfTest.java`
  - `mod/src/main/java/br/com/dbu/experimental/core/story/StorySession.java`
  - `mod/src/test/java/br/com/dbu/experimental/core/story/StorySelfTest.java`

## 2. Achado técnico
`PlayerProfile.completeMission()` só aceita a missão em `FIGHT`, recusa se `missionRewarded` já estiver true, marca `missionRewarded`, avança para `COMPLETED` e credita TP. O método `restore(...)` valida coerência entre estado `COMPLETED` e flag de recompensa e restaura o valor de TP e a flag.

A suíte `ProgressionSelfTest` já cobria compra de atributos, TP de combate, stamina e restauração de atributos, mas não tinha um caso explícito cobrindo o ciclo da missão do perfil: concluir → persistir/restaurar todos os campos → tentar concluir novamente. StorySelfTest cobre pagamentos de recompensas narrativas dentro de StorySession, mas é outro agregado e não substitui o teste de missão do PlayerProfile.

## 3. Alteração isolada
Arquivo alterado:
`mod/src/test/java/br/com/dbu/experimental/core/progression/ProgressionSelfTest.java`

Adicionado `missionRewardIdempotency()`, conectado ao `main()`. O teste cobre:
1. iniciar missão uma única vez;
2. concluir exploração;
3. concluir treino físico e seguir a rota básica;
4. receber recompensa uma vez;
5. recusar segunda conclusão sem alterar TP;
6. restaurar o perfil usando os campos persistidos;
7. confirmar estado COMPLETED/rewarded após restauração;
8. recusar pagamento após relog lógico, preservando TP.

A alteração é somente teste de regressão em branch laboratorial; não altera a implementação de gameplay.

## 4. Evidência GitHub
- Commit: `bc46f9dda8f23dc8055759ada3d0bcc212861f7c`
- Arquivo: `mod/src/test/java/br/com/dbu/experimental/core/progression/ProgressionSelfTest.java`
- Diff esperado: somente o método de teste e sua chamada no main.
- Nenhum workflow/build foi declarado executado nesta gravação.

## 5. Resultado e limites
| Verificação | Estado |
|---|---|
| Leitura do código e dos testes | PASS estático |
| Lacuna de cobertura identificada | PASS |
| Teste de regressão escrito | PASS (arquivo commitado) |
| Compilação Java / Gradle | NOT RUN |
| Execução ProgressionSelfTest | NOT RUN |
| Persistência real em NBT/arquivo/servidor | NOT RUN |
| Crash entre crédito TP e gravação do save | NÃO COBERTO |
| Cliente Forge / servidor dedicado | NOT RUN |
| JAR / SHA-256 | NÃO PRODUZIDO |
| Validação independente OMEGA/ARGUS | AGUARDANDO |

Importante: o teste de restauração usa o método de domínio `PlayerProfile.restore`; não prova atomicidade de escrita em disco nem recuperação de crash no adaptador Minecraft. Esse risco continua aberto. O contrato de produção precisa garantir que TP e `missionRewarded` sejam persistidos no mesmo snapshot/commit do jogador, ou usar ledger idempotente por `playerId + missionId + rewardId`.

## 6. Próxima ação e aceite
- FORGE/SANDBOX: obter executor JDK 17, rodar `./gradlew clean check build --no-daemon --stacktrace --info`.
- SENTINEL: confirmar que `ProgressionSelfTest` inclui o novo cenário e executar a suíte.
- PHOENIX: se houver falha, reproduzir com teste vermelho antes de corrigir com dono do módulo.
- VAULT/SYNAPSE: localizar adaptador real de persistência e demonstrar snapshot atômico / idempotência após restart.
- OMEGA: repetir regressão de recompensa após save/relog; ARGUS audita separadamente logs e estado persistido.

Critério de aceite da lógica: a suíte executa sem falhas e o TP permanece invariável após segunda chamada e restauração. Critério adicional de backend real: teste em instância descartável com save/relog e interrupção controlada do servidor, sem duplicar nem perder a recompensa.

## 7. Registro de cobertura e governança
O organograma reproduzido no plano atual lista 12 setores e 58 funções (soma das quantidades informadas), apesar da meta declarada de 14 setores e 60 funções. Não inventar as duas áreas/funções ausentes; ATHENA deve reconciliar com o fundador ou com a versão integral do organograma antes de declarar cobertura total.

PULSE/RADAR: fontes públicas consultadas nesta rodada confirmam apenas o estado técnico do Forge/Java, não demanda de jogadores. Não houve amostra de comunidade, frequência independente ou evidência de demanda; registrar lacuna, sem contato externo e sem inferir preferência.

## 8. Limites
Sem merge, alteração de main, publicação, monetização, gasto, modificação de instalação principal ou saves reais. Sem cópia de código DMZ/DBC. Texturas permanecem exclusivas do fundador. Gate 2 continua PENDENTE.
