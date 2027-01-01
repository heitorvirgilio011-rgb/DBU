# TX254 — Auditoria de persistência e recompensa única
Data: 2027-01-01
Frente: A — Persistência / narrativa / recuperação
Branch: lab/tx237-frontal-guard-event-routing-20261231
Base auditada: 2780aa0d527befdbb17bd0de29ece4c02c9bda98

## Escopo desta rodada
Leitura estática dos caminhos de missão, sessão narrativa e persistência do perfil. Nenhum código de gameplay foi alterado e nenhum teste Forge foi executado nesta rodada. O objetivo foi localizar a janela de duplicação/perda antes de propor implementação.

## Evidências no código
- `PlayerProfile.completeMission()` protege a recompensa da missão inicial com `missionRewarded` e muda o estágio para `COMPLETED`.
- `ProfileStore.write()` grava o perfil experimental sob `Player.PERSISTED_NBT_TAG`, chave `dbu2_experimental_v1`; leituras inválidas/futuras ficam em `PROTECTED` e bloqueiam sobrescrita.
- `StorySession.advance()` calcula recompensas não pagas e `arrive()` adiciona seus IDs ao conjunto `paid` antes do pagamento.
- `Saga.arrive()` percorre as recompensas e chama `pay()`; a persistência da sessão narrativa por `save()` acontece depois do retorno de `arrive()` no caminho de avanço.
- Recompensa TP altera o perfil via `grantStoryTp()`; recompensa ITEM tenta inserir no inventário e, se cheio, cria drop no mundo.
- `StorySession.save()` serializa IDs pagos em `story.rewards`; `Saga.run()` reidrata a sessão a partir dos dados persistidos do jogador.

## Risco concreto
Existe uma janela entre o efeito de recompensa e a persistência do conjunto `story.rewards`. Se o processo cair após `pay()` mas antes de `Saga.save()`/gravação do jogador, o estado salvo pode não conter o ID como pago. Ao reconectar, a sessão pode recalcular a recompensa como não paga e concedê-la novamente. O caminho ITEM também usa drop no mundo quando o inventário está cheio, criando um segundo estado persistente fora do arquivo do jogador. Isso precisa de teste de falha e não deve ser declarado corrigido por leitura estática.

## Contrato proposto para TX255
1. Toda recompensa narrativa possui ID estável e único no escopo do save; IDs publicados não podem ser renomeados sem migração.
2. A reivindicação deve ser mediada por um ledger persistente por jogador, com estados explícitos `PENDING` e `DELIVERED` (ou equivalente).
3. O registro da reivindicação e o conteúdo de entrega pendente devem residir no estado persistente do jogador, sob namespace DBU próprio, sem reescrever chaves desconhecidas.
4. A entrega TP deve ser idempotente por reward ID; repetir o mesmo pedido não altera TP.
5. Itens devem usar inbox persistente do jogador quando o inventário estiver cheio; não usar drop no mundo como fallback da recompensa única.
6. Reconexão deve reconciliar pendências antes de aceitar novos pedidos de avanço.
7. Dados ausentes podem iniciar estado novo; dados inválidos, incompatíveis ou de versão futura devem ficar protegidos, sem reset ou sobrescrita.
8. Toda mutação de missão/recompensa deve ocorrer no servidor; pedidos duplicados ou fora de ordem não podem conceder efeitos.
9. Manter separação entre dados do DBU experimental e dados/saves legados.

## Testes de aceitação obrigatórios
- Repetir a mesma reivindicação TP 2+ vezes: saldo muda uma vez.
- Repetir a mesma reivindicação ITEM: uma unidade/quantidade total é entregue uma vez.
- Injetar falha depois de marcar PENDING e antes da entrega; reconectar e entregar uma vez.
- Injetar falha depois da entrega e antes de marcar DELIVERED; reconciliar sem duplicar.
- Inventário cheio: item fica na inbox e é resgatável após liberar espaço/reconectar; nenhum drop duplicável.
- Repetir avanço de nó/objetivo e pacotes atrasados: sem pagamento adicional.
- Reconectar com sessão e ledger válidos: progresso preservado.
- NBT malformado ou versão futura: estado protegido, sem apagar dados.
- Regressão: missão inicial `PlayerProfile.completeMission()` continua concedendo TP uma vez.
- Regressão independente OMEGA e auditoria ARGUS separadas.

## Próximo responsável e aceite
- CODEX: decidir o desenho do ledger e a localização do contrato.
- VAULT + NEXUS: implementar persistência e reconciliação em laboratório isolado.
- SAGA: integrar a reivindicação ao fluxo narrativo.
- PHOENIX: criar teste que falha na janela de crash e corrigir com os donos dos módulos.
- SENTINEL: GameTests de duplicação, falha e reconexão.
- OMEGA: repetir regressão independentemente.
- ARGUS: auditar evidências e confirmar que não houve alteração em `main`/saves reais.

Aceite: todos os testes acima aprovados em laboratório, logs anexados, JAR identificado por SHA-256, e nenhuma integração oficial antes do parecer e aprovação estratégica do fundador.

## Limites desta evidência
Esta rodada é auditoria estática de código e contrato proposto. Não prova crash reproduzido, não prova duplicação em runtime e não prova correção. Não houve execução de Forge/GameTests, não houve JAR novo e não houve alteração em `main`.
