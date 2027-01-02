# TX264 — Contrato v1 de estado do personagem (laboratório)

Data: 2027-01-02  
Base: `lab/tx262-tx261-server-smoke-20270102`  
Escopo: contrato de dados; não integra gameplay nem altera saves.

## Objetivo

Definir uma representação autoral, versionada e validável para o estado mínimo do personagem Saiyajin. O servidor é a única autoridade para aceitar alterações, calcular recursos e gravar o estado. O cliente recebe uma projeção sincronizada e nunca pode enviar um snapshot completo para sobrescrever o servidor.

## Envelope lógico

```json
{
  "schemaVersion": 1,
  "characterId": "UUID",
  "revision": 0,
  "race": "SAIYAN",
  "attributes": {
    "strength": 0,
    "defense": 0,
    " ki": 0,
    "stamina": 0
  },
  "resources": {
    "health": 0,
    "ki": 0,
    "stamina": 0
  },
  "progression": {
    "level": 1,
    "experience": 0,
    "trainingPoints": 0
  }
}
```

Nota: o campo de atributo Ki deve ser implementado com o identificador canônico `kiPower` (sem espaço); o exemplo acima é ilustrativo e não deve ser usado como serialização executável.

## Campos e invariantes

- `schemaVersion`: inteiro positivo; obrigatório para toda leitura/gravação.
- `characterId`: UUID gerado no servidor na criação; imutável após criação.
- `revision`: inteiro monotônico controlado pelo servidor; incrementa uma vez por transação aceita.
- `race`: enum do domínio; v1 aceita somente `SAIYAN`. Não confiar no valor enviado pelo cliente.
- `attributes`: inteiros não negativos. Limites e custo de distribuição ficam em contrato de balanceamento separado; nunca aceitar valores acima dos limites definidos pelo servidor.
- `resources`: valores atuais não negativos; limites máximos são derivados de regras server-side, não escolhidos pelo cliente.
- `progression`: progresso controlado pelo servidor. XP e pontos não podem diminuir por atualização de cliente.

## Regras de autoridade e concorrência

1. O servidor cria, valida, normaliza e persiste o estado.
2. Cliente envia comandos/intenção (ex.: gastar ponto), nunca um objeto de estado completo.
3. Toda mutação exige `characterId`, `expectedRevision` e comando permitido.
4. Se `expectedRevision` divergir da revisão atual, rejeitar como conflito; não fazer last-write-wins.
5. Aplicar a mutação e incrementar revisão em uma única transação lógica.
6. Repetição do mesmo comando deve ser idempotente por `commandId`; uma operação já aplicada não concede recursos novamente.
7. Não aceitar NaN, infinito, overflow, campos desconhecidos críticos ou valores negativos.

## Persistência, recuperação e legado

- Usar namespace/arquivo próprio do DBU; nunca sobrescrever chaves de mods antigos.
- Não converter nem regravar saves legados automaticamente.
- Migração futura deve ler uma cópia, validar, produzir novo registro versionado e preservar backup imutável.
- Escrita deve ser atômica: preparar novo estado, validar, gravar, confirmar; em falha, manter a última revisão íntegra.
- Se o registro estiver corrompido ou a versão for desconhecida, falhar fechado e preservar bytes originais para diagnóstico.
- Não usar dados enviados pelo cliente para recuperação ou restauração.

## Critérios de aceite para implementação

- [ ] Serialização/desserialização round-trip preserva todos os campos v1.
- [ ] UUID permanece estável após salvar/recarregar.
- [ ] Revisão stale é rejeitada sem alterar o estado.
- [ ] Reenvio de `commandId` não duplica gasto/recompensa.
- [ ] Valores negativos, overflow e enum inválido são rejeitados.
- [ ] Falha simulada durante gravação mantém a última revisão válida.
- [ ] Dados de namespace legado permanecem byte-a-byte inalterados.
- [ ] Testes rodam sem Forge por meio de módulo puro; teste Forge separado valida integração.

## Fora de escopo

HUD, menu de atributos, combate, Ki em tempo real, transformação, rede multiplayer real, migração de saves existentes e qualquer merge em `main`.

## Próximos responsáveis funcionais

- CODEX: revisar consistência arquitetural e nomes canônicos.
- NEXUS: implementar modelo/validação pura em laboratório após aprovação do contrato.
- VAULT: desenhar adaptador de persistência atômica.
- SYNAPSE: mapear comandos/revisões para sincronização futura.
- SENTINEL: escrever testes negativos e concorrência.
- OMEGA: repetir testes de regressão independentemente.
- ARGUS: auditar isolamento, integridade e preservação de legado.

Status: **contrato proposto; implementação e auditorias pendentes.**
