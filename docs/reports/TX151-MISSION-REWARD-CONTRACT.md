# TX151 — Contrato puro de recompensa única por missão

Data: 2026-12-27
Setores: Engenharia (CODEX/VAULT), Game Design (SAGA/ORACLE), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX).
Status: experimento Java isolado; não integrado ao projeto Forge.

## Entrega

Implementado um contrato de domínio puro e autoral para reivindicação de recompensa por chave `(playerId, missionId)`. O estado é imutável; uma reivindicação repetida retorna `ALREADY_CLAIMED`, credita zero TP e preserva a mesma instância de estado. Missões distintas e jogadores distintos têm chaves independentes. Recompensas negativas, identificadores vazios e overflow de saldo são rejeitados.

Arquivos:
- `docs/lab/tx151/MissionRewardContract.java`
- `docs/lab/tx151/MissionRewardContractTest.java`
- `docs/lab/tx151/test.log`

## Execução local

Ambiente: Debian 13, OpenJDK/Javac 21.0.12.1.
Comando: `javac --release 17 -Xlint:all -Werror -d out MissionRewardContract.java MissionRewardContractTest.java` seguido de `java -ea -cp out MissionRewardContractTest`.
Resultado: `13/13 PASS`.

Hashes SHA-256 calculados localmente:
- MissionRewardContract.java: `a27abc89f7d6e6f2fbae425140a0560d2fad0014dfa4b46bcd03b85a53344e52`
- MissionRewardContractTest.java: `4743eee9fc41a727a70091591943a938fc371bf660a0148a3635a6b01c91d0fb`
- test.log: `7451ac797f1e0d489b66587606c67906aa5a1ea65e9651be7a475ed261e2be09`

## Limites explícitos

- `--release 17` verifica compatibilidade da linguagem/API Java 17, mas o compilador e a JVM usados foram JDK/JRE 21; não prova execução em JDK 17 real.
- Este é um contrato puro em memória. Não prova atomicidade SQL, durabilidade, concorrência entre threads/processos, sincronização de rede, autoridade server-side nem recuperação após reinício.
- Não houve Gradle, Forge, JAR de mod, cliente Minecraft, servidor dedicado ou teste in-game.
- Não foi copiado código de DMZ/DBC nem alterado legado, saves, `main` ou projeto oficial.

## Próximos testes obrigatórios

1. Adaptador transacional persistente com constraint única `(player_uuid, mission_id)` e saldo/recibo no mesmo commit.
2. Teste concorrente com múltiplas threads e dois processos contra banco descartável.
3. Repetição após reinício e falha entre gravação de recibo e atualização de saldo.
4. Auditoria independente por OMEGA e ARGUS.
5. Integração Forge somente após JDK 17 real, MDK verificado e repositório técnico aprovado pelo fundador.

Critério de aceite desta rodada: contrato puro compilado com `--release 17`, harness executado e 13 verificações aprovadas. Critério cumprido somente para este escopo restrito.
