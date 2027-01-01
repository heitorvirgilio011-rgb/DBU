# TX251 — Contrato de progresso persistente e recompensa única

Data: 2027-01-01
Base: lab/tx243-forge-bootstrap-20270101
Escopo: contrato de domínio independente do runtime Forge; laboratório isolado.
Status: PROPOSTA TÉCNICA — ainda não implementada nem validada em jogo.

## Objetivo
Definir regra verificável para salvar atributos/progresso Saiyajin e conceder recompensa de missão uma única vez, inclusive após repetição de evento, queda e reconexão. Não altera código de gameplay, formato de save legado ou branch oficial.

## Identidade e autoridade
- Chave primária do perfil: UUID imutável do jogador, nunca nome visível.
- Chave de personagem: character_id gerado no servidor e único dentro do perfil.
- O servidor é autoridade para atributos, Ki, TP, missão e concessão de recompensa.
- O cliente solicita ações; não declara saldo, conclusão ou recompensa.

## Modelo mínimo
PlayerProfile: schema_version, player_uuid, revision, characters.
CharacterState: character_id, race_id=saiyan, attributes, ki_current, ki_max, tp_balance, mission_states.
MissionState: status (LOCKED/AVAILABLE/ACTIVE/COMPLETED), objective_progress, claimed_reward_ids.
IDs desconhecidos, valores negativos e overflow devem ser rejeitados. Ki atual deve permanecer entre zero e ki_max.

## Idempotência da recompensa
Chave única: (player_uuid, character_id, mission_id, reward_id).
Uma segunda solicitação para a mesma chave retorna ALREADY_CLAIMED sem somar TP, criar transação ou alterar revision/saldo.

## Operação atômica ClaimReward
Entrada: identidade autenticada pelo servidor e IDs de personagem, missão e recompensa.
Pré-condições: perfil/personagem pertencem ao UUID autenticado; missão COMPLETED; reward pertence à missão; chave ainda não existe; quantidade e saldo respeitam limites.
Efeito indivisível: registrar chave única; somar TP uma vez; incrementar revision uma vez; persistir o estado completo.
Se qualquer etapa falhar, nenhuma alteração parcial pode ser observada. Retry após timeout consulta a chave idempotente antes de creditar.
Resultados: CLAIMED, ALREADY_CLAIMED, NOT_COMPLETED, INVALID_REWARD, NOT_OWNER, INVALID_AMOUNT, CONFLICT, STORAGE_ERROR.

## Persistência Forge proposta — não implementada
Para dados individuais, avaliar Capability serializável anexada ao Player, com cópia explícita no PlayerEvent.Clone e sincronização por pacotes server-to-client. Definir política de morte: progresso permanente e recompensa não são apagados por respawn.
Forge documenta que Capability não sincroniza automaticamente e que persistência através da morte exige copiar dados no PlayerEvent.Clone, distinguindo retorno do End de morte para evitar duplicação: https://docs.minecraftforge.net/en/1.20.1/datastorage/capabilities/
Para journal global do servidor, SavedData no Overworld é alternativa; toda mutação exige setDirty(): https://docs.minecraftforge.net/en/1.20.1/datastorage/saveddata/

## Recuperação e compatibilidade
- Validar schema_version; versão futura desconhecida não pode sobrescrever arquivo.
- Migrações sequenciais, determinísticas e não destrutivas; backup/checkpoint antes de migrar.
- Arquivo inválido/corrompido: falhar fechado, preservar bytes originais e registrar diagnóstico; nunca substituir silenciosamente por perfil vazio.
- Gravação temporária + flush + substituição atômica quando suportada; caso contrário, journal PREPARED/COMMITTED com recuperação idempotente.
- revision implementa optimistic concurrency: gravar apenas se revisão esperada ainda for atual; senão CONFLICT e reload.
- Não ler, migrar ou escrever saves reais/legados nesta fase.

## Testes de aceitação obrigatórios
| ID | Cenário | Resultado esperado |
|---|---|---|
| PERSIST-01 | Criar perfil UUID novo | Um perfil, revision inicial definida |
| PERSIST-02 | Salvar e recarregar atributos | Valores idênticos |
| REWARD-01 | Claim válido | TP creditado uma vez e claim registrado |
| REWARD-02 | Repetir claim | ALREADY_CLAIMED; saldo/revision inalterados |
| REWARD-03 | Duas solicitações concorrentes | Uma única concessão |
| REWARD-04 | Missão não concluída | NOT_COMPLETED; sem mutação |
| REWARD-05 | Claim em personagem alheio | NOT_OWNER; sem mutação |
| RECOVERY-01 | Queda antes do commit | Nenhum crédito parcial |
| RECOVERY-02 | Queda após commit antes da resposta | Retry retorna ALREADY_CLAIMED |
| RECOVERY-03 | Arquivo truncado/corrompido | Original preservado; falha fechada |
| RECOVERY-04 | Reconnect após salvar | Perfil e claims restaurados |
| MIGRATION-01 | Schema anterior conhecido | Migração determinística e backup |
| MIGRATION-02 | Schema futuro desconhecido | Sem sobrescrita |

## Separação das evidências
- Contrato: criado nesta rodada.
- Testes automatizados: NOT RUN — backend ainda não implementado.
- JAR bootstrap anterior não prova este contrato.
- Servidor Forge vazio: smoke test TX249 aprovado; não prova persistência DBU.
- Cliente gráfico/in-game: NOT RUN.
- OMEGA/ARGUS: validação independente pendente.

## Próximos responsáveis funcionais
- CODEX: aprovar arquitetura e converter contrato em interfaces/classes autorais.
- VAULT: implementar serialização, journal/atomicidade, migração e recuperação.
- NEXUS: integrar UUID e propriedade do personagem.
- SAGA: fornecer IDs estáveis de missão/recompensa.
- SYNAPSE: definir sincronização e reconexão server-authoritative.
- PHOENIX: produzir primeiro teste negativo antes da correção.
- OMEGA: repetir suíte independentemente.
- ARGUS: auditar invariantes, migração e preservação dos dados.

## Critério de saída
Contrato versionado em branch isolada; nenhuma alegação de implementação ou teste de runtime. Próxima rodada começa após inspeção da árvore-fonte real e confirmação do esqueleto Forge. Sem merge em main, publicação, gastos ou código/ativos de terceiros.