# TX153 — Gate 2: matriz atualizada de evidências e lacunas

Data: 2026-12-27 (BRT)
Base: main @ a5d554b5ca18eb7cdc625bcc57b3eeb26d97312b
Branch: lab/tx153-gate2-evidence-delta-20261227
Frente: A — contratos de personagem, persistência e sincronização; Frente B permanece prioridade operacional, mas o bootstrap está bloqueado neste executor.
Status: **GATE 2 PENDING — NÃO ELEGÍVEL PARA ACEITE**. A Etapa 1 / fundação Forge ainda não foi aprovada.

## 1. Escopo normativo

Fonte de planejamento: issue #30. A Etapa 2 (05/01/2027–01/02/2027) exige perfil mínimo Saiyajin, dados de personagem, atributos simples, interface essencial, persistência após sair/entrar, sincronização cliente/servidor e reprodução independente; a matriz de TX119 identifica isso como Gate 2. Issue #32 complementa os contratos e exige aprovação do fundador antes de implementação/integração oficial.

Este documento é uma atualização de evidências e lacunas. Não altera decisões, não autoriza implementação Forge, não cria um novo repositório técnico e não aprova merge.

## 2. Pré-condição: Gate 1 / Etapa 1

| Requisito | Evidência disponível | Estado |
|---|---|---|
| Repositório técnico Forge isolado aprovado pelo fundador | Issue #30 mantém decisão de nome/visibilidade no gate; main deste repo é coordenação/documentação | BLOCKED |
| JDK 17 x64 autenticado no executor | TX152 registra apenas OpenJDK/Javac 21.0.12.1; JDK 17 ausente | BLOCKED |
| Forge MDK 1.20.1-47.4.32 obtido e verificado | Página oficial lista 47.4.32; nenhum MDK local obtido/hash calculado | BLOCKED |
| Gradle Wrapper presente e confiável | TX152 não encontrou wrapper/MDK/checkout | BLOCKED |
| Build reproduzível + JAR/hash | Não executado | NOT RUN |
| Inicialização cliente e mundo descartável | Não executado | NOT RUN |
| Inicialização servidor dedicado | Não executado | NOT RUN |
| Reprodução independente | Não executada | NOT RUN |

A documentação pública consultada em 27/12/2026 lista Forge 1.20.1-47.4.32 como Latest/Recommended, publicada em 18/12/2026, e a matriz oficial Forge exige Java 17 para Minecraft 1.18–1.20.4. Isso confirma o alvo público, não a prontidão do executor.

## 3. Matriz de Gate 2 — perfil e persistência

| ID | Requisito de aceite | Evidência existente | Lacuna / teste que falta | Estado |
|---|---|---|---|---|
| G2-01 | Identidade persistente do jogador por UUID, sem nome mutável | TX120 descreve UUID em modelo Java de persistência; TX140 usa player_id estável | Revisar fonte/artefato completo e fechar contrato canônico de identidade no projeto técnico aprovado | PARTIAL |
| G2-02 | Criação/seleção e carregamento de perfil Saiyajin | TX119 readiness audit cita perfil mínimo; TX120 é referência de armazenamento | Nenhum fluxo de personagem Forge/cliente/servidor existe comprovado; implementar e testar após Gate 1 | NOT RUN |
| G2-03 | Atributos básicos com limites e autoridade do servidor | TX120 relata validação de atributos no modelo Java | Falta contrato canônico de atributos, valores iniciais, limites, mutações permitidas e rejeição de pacotes adulterados | PARTIAL |
| G2-04 | Interface essencial refletindo estado autoritativo | Issues #30/#32 estabelecem interface essencial; #37 é apenas proposta visual | Sem GUI/HUD Forge; teste de atualização, escala, estados inválidos e desconexão | NOT RUN |
| G2-05 | Envelope de save versionado e leitura conservadora | TX117: modelo Python 7/7; TX120: referência Java 8/8 com javac --release 17 em JDK 21 | Reexecutar com JVM 17 real; definir schema aprovado; fault injection de todas as fases; concorrência multi-processo; migração | PARTIAL |
| G2-06 | Save → fechar → relogar mantém identidade/atributos | TX117/TX120 são modelos de laboratório, não Minecraft | Teste de persistência Forge em mundo descartável, incluindo crash/restart e comparação de estado | NOT RUN |
| G2-07 | Sincronização cliente/servidor segura | TX140 especifica cliente não concede recompensas; TX32/issue #32 pede sync | Falta contrato de protocolo do perfil, ownership, validação, rate limit, versão e teste com dois clientes | NOT RUN |
| G2-08 | Recuperação conservadora sem perda/overwrite de dados inválidos ou futuros | TX117 e TX120 documentam backup candidato e recusa de sobrescrita em modelos | Falta prova Forge/servidor, falhas abruptas, restore explícito aprovado e auditoria de integridade | PARTIAL |
| G2-09 | Regressão independente e auditoria | TX147 repetiu teste no mesmo runtime; TX148 fez 25 rodadas de 12 workers; TX151 13/13 no harness Java | OMEGA deve repetir em checkout/runtime limpo; ARGUS deve auditar independentemente; não há aceite independente | PENDING |
| G2-10 | Evidência integrada em Forge e dois clientes | Nenhuma | Build, cliente, servidor dedicado, dois clientes, save/relog e logs vinculados a commit | NOT RUN |

## 4. Evidências de apoio — limites preservados

- **TX117** — referência Python para perfil versionado/recuperação, 7/7 PASS no laboratório descrito; não é Java/Forge.
- **TX120** — referência Java de persistência, 8/8 PASS com `javac --release 17` e execução em JDK 21; não prova JVM 17, Forge, multiplayer ou segurança multi-processo.
- **TX140** — contrato documental de idempotência de recompensa; 12 cenários propostos, sem execução indicada no próprio contrato.
- **TX141** — simulador Python/SQLite corrigido após defeito em testes; 6/6 PASS no escopo do simulador; não é backend Forge.
- **TX147** — SQLite/Python: 6/6 PASS e repetição 6/6 no mesmo runtime; ARGUS pendente.
- **TX148** — 25 casos isolados × 12 workers = 300 tentativas; uma concessão por banco em cada caso; não prova multi-processo, Forge ou servidor real.
- **TX151** — contrato puro Java imutável: 13/13 PASS, compilado com JDK 21 usando `--release 17`; não prova persistência, concorrência ou servidor.

Nenhuma dessas evidências, isolada ou somada, constitui PASS do Gate 2.

## 5. Contratos que CODEX/VAULT/SYNAPSE ainda precisam fechar

1. **Player identity/profile:** UUID estável, IDs técnicos versionados, ausência versus corrupção versus schema futuro.
2. **Saiyajin profile:** campos mínimos, defaults, validação e compatibilidade de evolução.
3. **Attributes:** nomes técnicos estáveis, tipos/unidades, limites, mutações autorizadas e origem server-side.
4. **Persistence:** schemaVersion, envelope/checksum, política de backup, escrita atômica, lock, crash consistency e migração sem sobrescrita silenciosa.
5. **Network:** versão do protocolo, direção dos pacotes, validação server-side, autorização, rate limit, replay/retry e sincronização após login/relog.
6. **Recovery:** comportamento determinístico em falha antes/depois do commit, corrupção, versão futura e reconciliação.
7. **UI:** estado de carregamento/erro/desconectado; cliente apenas apresenta dados autoritativos.

Cada contrato deve ter invariantes, API, dependências, ameaças, rollback e testes reproduzíveis. Não duplicar autoridade entre módulos.

## 6. Próximas tarefas, em ordem de dependência

| Responsável funcional | Tarefa | Critério de aceite |
|---|---|---|
| TOOLSMITH / SANDBOX | Desbloquear executor com DNS/HTTPS e JDK 17 autenticável | DNS + HTTPS oficial; java/javac 17; checksums/assinaturas validados |
| FORGE / DEVOPS | Concluir Gate 1 | MDK verificado, wrapper validado, build, JAR/hash e log de inicialização |
| CODEX / VAULT | Consolidar contrato canônico de perfil e save | ADR + schema + APIs + migração/rollback + casos de falha |
| SYNAPSE | Fechar contrato de sincronização | Protocolo versionado, direção/ownership, validação e rate limits |
| ORACLE / FRIDAY | Fechar perfil Saiyajin, atributos e UI mínima | Campos, limites, estados e critérios visuais mensuráveis |
| PHOENIX / SENTINEL | Criar testes negativos e de recuperação | Testes red/green para corrupção, schema futuro, replay e falhas transacionais |
| OMEGA | Repetir regressões em ambiente limpo | Logs reproduzíveis e comparação de resultados |
| ARGUS | Auditoria independente | Parecer independente sobre fonte, testes, hashes e limites |
| Fundador | Aprovar Gate 1, repositório técnico e escopo de implementação | Aprovação explícita registrada antes de integração |

## 7. Governança e cobertura

- Nenhuma alteração em main, legado, saves reais ou instalação Minecraft do fundador.
- Nenhum código, asset, textura, modelo ou animação DMZ/DBC foi copiado.
- Nenhum JAR ou build Forge foi produzido nesta atualização.
- Sem publicação, monetização ou gastos.
- O organograma apresentado pelo fundador soma 12 setores e 58 funções, apesar da meta declarada de 14 setores e 60 funções. ATHENA deve manter a lacuna explícita até correção do cadastro; não inventar os dois setores/funções ausentes.
- Relatórios diários/semanais/mensais devem consolidar diferenças reais; este documento é atualização pontual, não substitui fechamento periódico.

## 8. Parecer desta rodada

**Gate 2: PENDING / NOT ELIGIBLE.** A fundação Forge (Gate 1 / Etapa 1) ainda está bloqueada neste executor. Há evidência útil de contratos e modelos isolados para idempotência e persistência, mas nenhuma prova integrada de perfil Saiyajin, interface, save/relog, sincronização ou dois clientes no Forge.

Próxima entrega útil: primeiro desbloquear Gate 1; em paralelo, CODEX/VAULT/SYNAPSE podem fechar os contratos de perfil/persistência/rede sem criar dependência falsa de Forge. Não aprovar implementação oficial nem merge até parecer técnico e aprovação estratégica do fundador.
