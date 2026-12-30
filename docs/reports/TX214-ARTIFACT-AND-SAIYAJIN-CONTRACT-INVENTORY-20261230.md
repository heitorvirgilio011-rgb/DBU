# TX214 — Inspeção independente do artefato e inventário dos contratos Saiyajin

Data: 2026-12-30
Repositório: heitorvirgilio011-rgb/DBU
Branch: lab/tx212-ci-evidence-recovery-20261230
Base inspecionada: ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d
Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52793348639
Artifact: tx205-forge-build-evidence (ID 18259123359)

## Escopo delimitado
1. Baixar e verificar o ZIP de evidências da Run #22.
2. Conferir manifesto, hashes e conteúdo dos JARs.
3. Inspecionar contratos já existentes de raça, atributos, missão/recompensa, persistência e rede.
4. Registrar lacunas e testes de aceite antes de alterar código.

## Evidência independente do artefato
- Download do artefato pelo conector GitHub; arquivo local inspecionado como ZIP.
- Tamanho: 1,161,759 bytes.
- SHA-256 do ZIP recalculado: d36b5458f7a7ebe18b4e04217db98a153daabe54175a4e90f28230173785acdf — coincide com digest do GitHub.
- ZIP contém 14 entradas, incluindo:
  - collection-manifest.txt (467 bytes)
  - jar-sha256.txt (261 bytes)
  - dois JARs: dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar (598,435 bytes) e dbuexperimental-0.0.28-tx153-bootstrap.jar (599,261 bytes).
- SHA-256 recalculados e coincidentes com jar-sha256.txt:
  - f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2 — unobfuscated.
  - f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd — bootstrap.
- O inventário dos JARs confirmou classes de core, progression, story, forge, client e net; inclui ProfileStore, SaveRecovery, AttributeStore, DbuNet, AttributeLevels, StorySession e StoryReward.
- O manifesto marca tx206-client-smoke.log como EMPTY (0 bytes). O log TX210 é o que contém a observação do cliente e os marcadores do teste. Não usar o arquivo TX206 vazio como evidência positiva.
- Retenção do artefato indicada pelo GitHub: até 2027-01-06T16:44:50Z. Baixar antes da expiração se for necessário preservar fora do Actions.

## Inventário de contratos existentes (não são aprovação de balanceamento)
- RaceId.java: ID persistente "saiyajin"; seis raças já declaradas. Os IDs de save não devem ser renomeados sem migração. Multiplicadores de TP estão marcados como experimentais.
- AttributeLevels.java: níveis por atributo, limite 20, compra com nível observado (seenLevel), rejeição de pedido antigo/duplicado, gasto TP tudo-ou-nada e restauração estrita.
- PlayerProfile.java: estado lógico independente do Minecraft; contém Ki, TP, estágio de missão e flags de treino/recompensa.
- StoryReward.java / StorySession.java: recompensas possuem ID persistente; StorySession mantém conjunto de recompensas pagas e fornece lista vazia quando ramo já foi pago.
- ProfileStore.java: namespace separado dbu2_experimental_v1; estados ABSENT/VALID/PROTECTED; versão/tipos inválidos ou versão futura bloqueiam sobrescrita.
- SaveRecovery.java: recuperação de chaves dbu2_ a partir de .dat_old; cópia dos arquivos originais antes de recuperação. O comentário/código não substitui teste real de corrupção e recuperação.
- DbuNet.java: protocolo versionado "15"; comentário estabelece cliente como solicitante e servidor como autoridade; validação e persistência devem continuar server-authoritative.

## Lacunas e riscos encontrados
- A existência das classes no JAR não prova que o ciclo jogável esteja integrado nem que o cliente consiga concluir uma sessão.
- Nenhum teste desta rodada executou criação de jogador, save/reload, reconexão, compra de atributo via pacote de rede ou recompensa em duas transações/relog.
- A auditoria independente de ARGUS ainda não foi executada por uma segunda identidade/ferramenta; esta inspeção é evidência técnica adicional, não selo independente.
- O contrato de atributos e a persistência de atributos precisam ser revisados juntos (AttributeStore + ProfileStore) antes de incrementar o personagem; não criar um segundo modelo concorrente.
- O smoke test de cliente continua limitado a 90 segundos sob Xvfb, ResourceManager e Sound engine; não é gameplay nem validação de menu.

## Próxima entrega — TX215
Executar testes determinísticos isolados, sem Forge quando possível:
1. Repetir pedido de compra de atributo com seenLevel antigo: TP não pode ser debitado duas vezes.
2. Compra em lote sem saldo: nenhuma alteração parcial de TP/nível.
3. Round-trip de atributos: save -> restore mantém todos os níveis e rejeita IDs/níveis inválidos sem sobrescrever origem.
4. StorySession: recompensa paga uma vez, save/restore e replay não pagam novamente.
5. ProfileStore: ABSENT/VALID/PROTECTED; tag incompatível ou versão futura não pode ser sobrescrita.
6. SaveRecovery: simulação em diretório temporário com .dat corrompido e .dat_old válido; preservar ambos os originais e restaurar apenas namespace dbu2_.
7. Reconexão: reload do mesmo UUID recupera raça, atributos, TP, Ki, estágio e recompensas pagas.

Critério de aceite: testes falham antes da correção quando houver defeito, passam após correção, preservam fixture original e são repetidos pela regressão OMEGA. ARGUS deve registrar auditoria separada. Não implementar ainda novas telas/efeitos ou duplicar os contratos existentes.

## Registro de execução
- Artefato baixado, ZIP aberto, SHA-256 do ZIP e dos dois JARs recalculados e conferidos.
- Fontes Java listadas acima lidas diretamente da branch.
- Nenhum arquivo de código foi modificado nesta rodada; apenas este relatório.
- Nenhum JAR foi instalado no Minecraft do fundador.
- Nenhum save real foi lido ou alterado.

## Guardrails
Somente branch de laboratório. Sem merge para main, publicação, monetização, contato externo ou alteração de texturas do fundador.
