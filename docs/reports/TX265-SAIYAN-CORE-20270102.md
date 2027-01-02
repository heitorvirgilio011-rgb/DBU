# TX265 — Núcleo puro de estado Saiyajin

Data: 2027-01-02  
Branch: `lab/tx265-saiyan-core-java17-20270102`  
Base: `lab/tx264-saiyan-state-contract-20270102`

## Escopo executado
Implementado módulo Java 17 independente do Forge em `lab/tx265-character-core`:
- Estado imutável com UUID, schemaVersion, revisão, raça, atributos, recursos e progressão.
- Validação de valores não negativos e versão suportada.
- Fábrica Saiyajin com UUID fornecido pelo chamador (a geração deve ocorrer na camada servidor).
- Mutação de recursos com compare-and-set por expectedRevision e rejeição de revisão obsoleta.
- Teste executável sem JUnit/Forge, compilado com `javac --release 17`.
- Workflow GitHub Actions isolado para compilar e executar os testes.

## Testes previstos no workflow
Identidade estável, raça v1, revisão inicial, incremento de revisão, imutabilidade, rejeição de revisão stale, valores negativos e versão desconhecida.

## Limites explícitos
- Não foi implementado armazenamento, serialização NBT/JSON, atomicidade em disco nem ledger de commandId/idempotência.
- Recursos máximos, custos de atributos e regras de progressão ainda dependem de contratos de gameplay.
- Nenhuma integração Forge, cliente, rede, HUD ou save legado.
- A execução local do workflow não foi simulada; aguarda GitHub Actions após os commits.
- O contrato TX264 continua proposta; TX265 é protótipo experimental e não constitui aprovação arquitetural.

## Aceite desta rodada
Entrega de código e teste em branch isolada. Aceite de comportamento depende do workflow terminar verde e de revisão independente OMEGA/ARGUS.

## Próximos responsáveis funcionais
- CODEX: revisar modelo e limites do contrato.
- VAULT: projetar serialização e gravação atômica em armazenamento temporário.
- SENTINEL: ampliar testes de idempotência e falha de escrita.
- OMEGA: repetir testes independentemente.
- ARGUS: auditar isolamento e ausência de alteração em dados legados.

Status: **implementação experimental commitada; CI e auditorias pendentes.**
