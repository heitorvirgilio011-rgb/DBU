# TX246 — resultado CI TX245 e auditoria de evidências do Gate 2

Data: 31/12/2026

## Escopo
Inspecionar o workflow TX205 disparado pelo commit TX245, conferir jobs, logs e artefatos, separar testes de laboratório, GameTests, servidor e cliente. Nenhuma alteração em main, gameplay ou saves reais.

## Identidade e proveniência
- Branch: `lab/tx237-frontal-guard-event-routing-20261231`
- Commit testado: `191aad38c5bf5d5abc1c698e0ce474d45c5ae335`
- Workflow: TX205 #31
- Run: `53042410994`
- Job: `forge-build` / `164244784509`
- Resultado do run e do job: `completed / success`
- Log: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53042410994
- Issue de acompanhamento: #41

## Resultados observados no log
- Configuração de JDK 17: concluída; o ambiente do job registra Temurin 17.0.21 em JAVA_HOME.
- Gradle wrapper: validação e checksum da distribuição concluídos.
- Build e suítes configuradas: BUILD SUCCESSFUL.
- CombatSelfTest: 219/219 PASS.
- GameTests Forge: 61 testes obrigatórios concluídos; log declara "All 61 required tests passed".
- Isolamento de diretórios de cliente: dois caminhos distintos aceitos e caminho sobreposto ao servidor rejeitado.
- Servidor Forge dedicado descartável: alcançou marcador Done, registrou namespace dbuexperimental, recebeu stop e encerrou graciosamente.
- Cliente Forge em Xvfb: alcançou inicialização do resource manager e "Sound engine started" com backend OpenAL null, durante observação limitada.
- Artefato de evidências: `tx205-forge-build-evidence`, ID `18362547045`, digest SHA-256 `13848fd134b0bbc903e4443a693e67fb5029560d676d4e8dc51bf04bc7753656`, retenção até 07/01/2027.
- JARs produzidos:
  - `dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar` — SHA-256 `d376481e19cd01724c8e71295b68143686bdf708f787fcd4e20febbbd5f7bfe0`
  - `dbuexperimental-0.0.28-tx153-bootstrap.jar` — SHA-256 `be178591769ba16fedc2123c63019b15125dae04b412a76340d95415185bbfa3`

## Limites e pendências
1. O log agregado não identificou nominalmente `defesaSeguraParteDoFeixe`; embora os 61 GameTests obrigatórios tenham passado, não atribuir aprovação individual ao cenário sem localizar seu identificador/resultado nominal no log ou artefato.
2. O cliente passou por smoke limitado de inicialização; isso não equivale a teste manual de gameplay, interface, HUD ou combate em sessão.
3. OMEGA ainda precisa repetir a regressão em execução independente; ARGUS precisa auditar separadamente SHA, logs e artefatos.
4. O JAR é artefato experimental da branch de laboratório, não versão aprovada para instalação/uso em saves existentes.

## Próxima rodada
- Responsáveis funcionais: PHOENIX/CODEX localizar a prova nominal do teste frontal e confirmar o caminho de dano para jogadores e NPCs; OMEGA repetir a regressão em run distinto; ARGUS auditar os hashes e a proveniência.
- Critério de aceite: prova nominal do teste de defesa frontal; repetição independente; auditoria dos artefatos; nenhuma regressão nos contratos de persistência/reconexão.
- Gate 2 permanece ABERTO até parecer técnico independente e aprovação estratégica do fundador.

## Segurança e governança
Somente branch experimental. Sem merge em main, sem saves reais, sem publicação, sem monetização e sem código copiado de DMZ/DBC. Texturas permanecem exclusivas do fundador.
