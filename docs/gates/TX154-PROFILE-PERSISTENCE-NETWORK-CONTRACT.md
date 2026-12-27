# TX154 — Contrato proposto de perfil Saiyajin, persistência e sincronização

Data: 2026-12-27 (BRT)  
Status: **DRAFT / PROPOSTA TÉCNICA — NÃO APROVADO PARA IMPLEMENTAÇÃO OFICIAL**  
Branch: `lab/tx154-gate2-profile-persistence-contract-20261227`  
Base: `lab/tx153-gate2-evidence-delta-20261227`

## 1. Objetivo e limites

Fechar invariantes verificáveis para identidade, perfil mínimo Saiyajin, persistência e sincronização, sem depender do Forge. Este documento é contrato proposto, não código de runtime nem aprovação de Gate.

- Não altera `main`, projeto oficial, instalações ou saves reais.
- Não reutiliza código, assets, modelos, texturas ou animações de DMZ/DBC.
- Não define balanceamento final, aparência, textura, animação ou números de atributos.
- Evidências TX117/TX120/TX140/TX147/TX148/TX151 permanecem limitadas aos artefatos e runtimes declarados; não provam integração Forge.
- CODEX deve emitir parecer; decisões estratégicas e implementação oficial dependem do fundador.

## 2. Identidade e envelope do perfil

### Identidade canônica
- Chave primária: UUID autenticado do jogador fornecido pelo servidor Minecraft.
- Nome do jogador é mutável e nunca é chave primária.
- Cliente não escolhe nem sobrescreve o UUID da sessão.
- Perfil ausente, inválido/corrompido e com schema futuro são estados distintos.

### Campos conceituais versionados

| Campo | Tipo conceitual | Regra |
|---|---|---|
| schemaVersion | inteiro positivo | Obrigatório |
| playerUuid | UUID | Deve corresponder à identidade autenticada |
| profileRevision | inteiro monotônico | Incrementa a cada commit aceito |
| raceId | ID técnico estável | Na primeira fatia, somente `saiyajin` |
| attributes | mapa de IDs estáveis para inteiros | IDs e limites aguardam ORACLE/CODEX |
| createdAt / updatedAt | timestamp UTC | Metadados, não substituem revision |
| integrity | checksum/versionado | Algoritmo e serialização definidos em ADR |

IDs persistidos não podem depender de nomes de exibição, índices de enumeração ou posição de UI.

### Estados de carregamento
`NOT_FOUND`, `LOADED`, `INVALID`, `UNSUPPORTED_FUTURE_SCHEMA`, `IO_ERROR`, `RECOVERY_REQUIRED`.

Erro de leitura nunca pode ser interpretado como perfil vazio. INVALID, IO_ERROR e schema futuro bloqueiam gravação automática sobre a fonte original. Recuperação exige procedimento explícito, backup preservado e evento auditável.

## 3. Autoridade e mutações

- Servidor é autoridade única para criação, carregamento, validação, mutação e commit.
- Cliente envia intenção (ex.: solicitar alocação), nunca estado final, UUID, revision ou valores arbitrários.
- Servidor valida sessão, permissão, estado, limites, custo/recurso e revision esperada.
- Mutação inválida é rejeitada sem alterar estado persistido.
- Todas as superfícies (HUD, comandos, NPCs, pacotes) usam um serviço de domínio único; não gravam diretamente no storage.
- Dados de apresentação não são fonte de verdade.

## 4. Persistência e recuperação — invariantes

1. Atomicidade observável: leitor vê snapshot anterior completo ou novo completo, nunca perfil parcial válido.
2. Durabilidade: sucesso só após política de flush/commit definida pelo backend.
3. Serialização por UUID: commits não se sobrescrevem fora de ordem.
4. Revision check: escrita baseada em revision obsoleta é rejeitada ou reconciliada explicitamente.
5. Backup: backup anterior não é substituído sem retenção e identificador únicos.
6. Falha conservadora: parse, checksum, I/O ou schema futuro não geram perfil default que sobrescreva a fonte.
7. Migração reversível: candidato validado; fonte anterior preservada até confirmação.
8. Idempotência: repetir a mesma operação identificada não duplica efeitos.
9. Escopo de armazenamento (mundo/servidor) precisa ser decidido em ADR.
10. Logout não pode ser a única garantia de save; crash abrupto precisa de teste.

Escolha entre NBT, arquivo por UUID ou banco permanece decisão aberta. Não escolher backend por analogia com projeto de terceiros.

## 5. Rede — contrato proposto

- Negociar versão de protocolo antes de aceitar mensagens de perfil.
- C2S expressa intenção e inclui operation ID e revision-base quando necessário.
- Nenhum pacote C2S define diretamente raça, UUID, atributos finais, TP, Ki ou recompensa.
- S2C entrega snapshot inicial ou delta com revision monotônica.
- Cliente descarta delta fora de ordem e solicita resync controlado; servidor pode enviar snapshot completo.
- Validar direção, tamanho, frequência, estado da sessão e autorização; processar mundo na thread segura definida pelo Forge.
- Não enviar dados privados de perfil a trackers sem necessidade explícita.
- Rate limit, replay, reconexão e compatibilidade entre versões precisam de especificação e testes.

## 6. Casos de aceitação negativos — especificação, NÃO executados

| ID | Cenário | Resultado obrigatório |
|---|---|---|
| P01 | UUID autenticado tenta carregar outro UUID | Rejeitar; sem acesso cruzado |
| P02 | Nome muda, UUID permanece | Mesmo perfil |
| P03 | Perfil ausente | NOT_FOUND; criação server-side explícita |
| P04 | Arquivo truncado/malformado | INVALID; fonte preservada |
| P05 | Checksum inválido | INVALID/RECOVERY_REQUIRED; sem overwrite |
| P06 | Schema futuro | Read-only; sem downgrade |
| P07 | Dois saves simultâneos do mesmo UUID | Sem lost update |
| P08 | Save antigo chega após novo | Rejeitar revision obsoleta |
| P09 | Crash antes do commit | Snapshot anterior válido |
| P10 | Crash após commit | Novo snapshot recuperável conforme durabilidade |
| P11 | Backup já existe | Não sobrescrever silenciosamente |
| P12 | Migração falha | Fonte original íntegra |
| P13 | Cliente envia atributo fora do limite | Rejeitar no servidor |
| P14 | Cliente forja UUID/revision | Rejeitar/ignorar campos não autorizados |
| P15 | Pacote duplicado/replay | Efeito não se repete |
| P16 | Delta fora de ordem | Cliente não regride; resync |
| P17 | Desconexão durante save | Resultado conforme estado transacional |
| P18 | Dois clientes consultam a mesma sessão | Nenhum vira autoridade |
| P19 | Perfil pertence a outro escopo | Não carregar sem política explícita |
| P20 | I/O falha durante escrita | Erro explícito; snapshot anterior preservado |

Estes são casos especificados, não testes executados.

## 7. Decisões abertas e responsáveis

| Decisão | Responsável | Entrada exigida |
|---|---|---|
| IDs, nomes, tipos e limites dos atributos | ORACLE + CODEX | Proposta de domínio, sem balanceamento presumido |
| Campos mínimos do Saiyajin | ORACLE + NEXUS | Requisitos da alfa |
| Estados/navegação da UI | FRIDAY | Wireflow: vazio, carregando, erro, desconectado |
| Backend e formato físico | CODEX + VAULT | ADR NBT/arquivo/DB, falhas, backup, migração |
| Protocolo, revision, rate limit, resync | CODEX + SYNAPSE | Threat model e contrato de pacotes |
| Testes red/green e fault injection | PHOENIX + SENTINEL | Harness e casos P01–P20 |
| Regressão limpa | OMEGA | Checkout/runtime independente |
| Auditoria independente | ARGUS | Revisão de contrato, testes e evidências |
| Aprovação estratégica | Fundador | Parecer consolidado |

## 8. Próximas ações e critérios

1. CODEX revisa fronteiras, invariantes e contradições, sem implementar.
2. VAULT apresenta ADR comparando opções de armazenamento e recuperação.
3. SYNAPSE detalha protocolo versionado proposto.
4. ORACLE fecha IDs/campos/limites do Saiyajin; FRIDAY fecha estados da UI.
5. PHOENIX transforma P01–P20 em testes negativos red/green.
6. OMEGA repete em ambiente limpo; ARGUS audita separadamente.
7. Fundador decide aprovação do contrato e escopo de implementação.

Aceite documental exige parecer CODEX, ADR VAULT, protocolo SYNAPSE, definição ORACLE, estados FRIDAY, testes PHOENIX/SENTINEL, regressão OMEGA e parecer ARGUS. TX154 permanece DRAFT até revisão.

Gate 2 exige também implementação e prova integrada de perfil Saiyajin, atributos, UI, save/relog, sync cliente/servidor e reprodução independente em projeto Forge aprovado. Este documento não concede PASS.

## 9. Registro da rodada

- Setores: Engenharia, Game Design, Arte/Experiência, Qualidade e Administração.
- Tarefa: contrato proposto e matriz de aceitação documental do Gate 2.
- Evidência: este arquivo na branch experimental.
- Testes executados: nenhum; P01–P20 são especificações.
- Bloqueio: Gate 1/Forge não elegível; decisões da seção 7 pendentes.
- Próximo responsável: CODEX; depois VAULT/SYNAPSE/ORACLE/FRIDAY.
- Aceite: seção 8.
- Sem alteração em main, merge, JAR, execução Minecraft ou alteração de saves reais.
