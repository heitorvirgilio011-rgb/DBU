# DBU TX140 — Contrato de idempotência da recompensa de missão Saiyajin

Data: 2026-12-26
Frente: A (contrato de backend, independente do bootstrap Forge)
Base documental: TX139 / branch lab/tx140-saiyajin-reward-idempotency-contract-20261226
Status: proposta técnica isolada; não implementada nem integrada.

## Objetivo

Definir o contrato mínimo para que concluir uma missão conceda sua recompensa exatamente uma vez, inclusive após repetição de eventos, desconexão, reconexão, timeout ou reinicialização do servidor. O contrato é autoral e não depende de código de DBC/DMZ.

## Identidade e invariantes

- `player_id`: UUID persistente do jogador; nunca usar nome mutável como identidade.
- `mission_id`: identificador estável da definição da missão.
- `mission_instance_id`: identificador único da instância/progresso da missão quando a missão puder ser repetida em temporadas ou ciclos.
- `completion_key`: chave determinística única composta por `player_id + mission_instance_id + reward_id`.
- A persistência deve impor unicidade de `completion_key` no armazenamento autoritativo do servidor.
- Uma conclusão válida e a concessão da recompensa pertencem à mesma transação lógica persistente.
- A confirmação enviada ao cliente só ocorre depois do commit durável.
- O cliente nunca decide quantidade, elegibilidade ou concessão de TP/itens.
- Reenvio da mesma conclusão retorna o resultado já registrado; não cria uma segunda concessão.
- Se a transação falhar antes do commit, não pode existir recompensa parcial.
- Se o commit ocorrer e a resposta se perder, a repetição deve recuperar o recibo original.

## Estados normativos

`ACTIVE -> COMPLETION_PENDING -> REWARDED`

- `ACTIVE`: objetivos ainda não concluídos.
- `COMPLETION_PENDING`: servidor validou os objetivos e iniciou a operação transacional; estado transitório, não deve ser exposto como recompensa recebida.
- `REWARDED`: recibo durável existe e a recompensa está aplicada.

Falhas antes do commit retornam a operação a um estado recuperável sem concessão. Não criar estado terminal "falhou" que impeça uma repetição legítima.

## Operação transacional proposta

1. Receber pedido de conclusão; validar jogador, instância, objetivos, pré-requisitos e versão da missão no servidor.
2. Calcular `completion_key` e consultar/inserir registro com restrição única.
3. Na mesma transação, gravar recibo imutável e aplicar a alteração de saldo/itens/atributos.
4. Commit durável.
5. Só então emitir confirmação ao cliente com `completion_key`, `receipt_id` e saldo resultante.
6. Se a chave já existir, retornar o recibo existente sem reaplicar efeitos.

Se o armazenamento não suportar transação envolvendo todas as tabelas/recursos, usar ledger append-only + outbox/inbox idempotente e reconciliação; não alegar atomicidade sem demonstrá-la.

## Reconexão e recuperação

- No login, o servidor carrega o estado persistido e consulta recibos pendentes de confirmação.
- Reenviar notificações é permitido; reaplicar recompensas não.
- O cliente trata `receipt_id` repetido como confirmação duplicada e não duplica animação/feedback crítico.
- A recuperação deve ser segura após queda antes do commit, após commit e antes da resposta, e após resposta.
- Nenhum teste deste contrato usa saves reais: usar banco/arquivo temporário e jogadores sintéticos.

## Casos de teste obrigatórios (SENTINEL)

| ID | Cenário | Resultado esperado |
|---|---|---|
| RWD-01 | Conclusão válida única | Um recibo e uma recompensa |
| RWD-02 | Mesmo evento enviado duas vezes | Um recibo; saldo aplicado uma vez |
| RWD-03 | 20 pedidos concorrentes com a mesma chave | Uma concessão; demais retornam recibo existente |
| RWD-04 | Queda antes do commit | Nenhum recibo/recompensa parcial; repetição funciona |
| RWD-05 | Queda depois do commit e antes da resposta | Repetição retorna recibo; sem segunda concessão |
| RWD-06 | Reconexão após conclusão | Estado REWARDED e saldo persistidos |
| RWD-07 | Jogador diferente tenta reutilizar chave | Rejeitado; nenhum efeito |
| RWD-08 | Instância de missão diferente | Recompensa separada somente se regra permitir |
| RWD-09 | Objetivos incompletos | Rejeitado sem recibo |
| RWD-10 | Recompensa inválida ou valor alterado pelo cliente | Ignorado/rejeitado; configuração do servidor prevalece |
| RWD-11 | Reexecução após restart do servidor | Idempotência preservada |
| RWD-12 | Ledger/recibo inconsistente | Falha fechada, alerta e reconciliação; não conceder novamente |

## Separação de evidências

- Contrato: este documento (evidência documental).
- Teste unitário/simulação: ainda não executado.
- Persistência real: ainda não implementada.
- Forge/cliente: não testado.
- Servidor dedicado: não testado.
- Auditoria independente ARGUS: pendente.
- Regressão OMEGA: pendente.

## Donos funcionais e aceite

- CODEX: aprovar desenho e limites transacionais.
- VAULT: definir implementação persistente e migração versionada.
- SYNAPSE: garantir que pedidos de conclusão são validados no servidor.
- SAGA: definir `mission_instance_id` e política de repetição.
- EDITH/ORACLE: validar tipo e fórmula de recompensa conforme progressão aprovada.
- SENTINEL: implementar e executar RWD-01..RWD-12 em armazenamento temporário.
- OMEGA: repetir após correção.
- ARGUS: auditar independência, logs e ausência de duplicação.
- Fundador: aprovar qualquer integração estratégica.

Aceite: 12 casos automatizados aprovados; prova de concorrência; prova de recuperação nos dois lados do commit; recibos e hashes de evidência; nenhum acesso a saves reais.

## Bloqueios e próximo passo

O Forge/JDK ainda não foi obtido neste ambiente; este contrato não depende deles para revisão ou futura simulação. Próxima tarefa: CODEX/VAULT revisar o contrato e SENTINEL criar um protótipo de armazenamento temporário com falhas injetáveis, sem Forge e sem saves reais.

## Restrições

Não fazer merge em `main`; não publicar, monetizar ou distribuir; não copiar código de DBC/DMZ; não alterar DBUltimate legado, saves reais ou texturas. Gate 2 permanece aberto.
