# TX245 — alinhamento do teste unitário ao contrato de defesa frontal

Data: 31/12/2026

## Escopo desta rodada
Correção mínima e isolada no laboratório TX237. Nenhuma alteração em `main`, em saves, em implementação de gameplay ou em instalação real.

## Leitura prévia
- Issue #41 e comentários TX237–TX244 lidos.
- Branch: `lab/tx237-frontal-guard-event-routing-20261231`.
- Fonte de implementação conferida: `mod/src/main/java/br/com/dbu/experimental/core/combat/TechniqueDefinition.java` (blob `c02215b96d22378df12d453fa2122c995efc1b2e`).
- Teste: `mod/src/test/java/br/com/dbu/experimental/core/combat/CombatSelfTest.java` (blob anterior `e18e81de073370acd7005e5aed4d0bd04b4a9f66`).

## Diagnóstico
A implementação TX237 define que `TechniqueDefinition.damageAgainst()` apenas resolve fraquezas posicionais que pertencem à definição da técnica. Para `DEFESA_FRONTAL`, a mitigação foi transferida para `CombatState.receive()`, no caminho de evento de dano do servidor. O teste unitário puro ainda esperava dano zero diretamente em `damageAgainst()`, contradizendo esse contrato de camadas.

A integração Forge `defesaSeguraParteDoFeixe` continua sendo a prova da regra de combate no mundo e não foi removida nem enfraquecida.

## Alteração realizada
- Uma única asserção em `CombatSelfTest.techniqueEdges()` foi alinhada: para `DEFESA_FRONTAL`, `damageAgainst()` deve retornar o dano base da técnica; a mitigação será verificada pela integração `CombatState`/GameTest.
- Nenhuma asserção foi apagada.
- Nenhum valor de dano/guarda em produção foi alterado.

## Evidência de escrita
- Commit de atualização do arquivo será identificado pelo SHA retornado pelo GitHub nesta operação.
- O push na branch de laboratório deve disparar o workflow TX205 se a allowlist ainda estiver ativa. A execução ainda não foi observada nesta etapa; não declarar teste aprovado.

## Próximos critérios
1. TX205 compilar e executar todas as suítes puras.
2. GameTest focal `defesaSeguraParteDoFeixe` validar o resultado de HP do cenário (11 HP conforme fixture existente).
3. Regressões de guarda perfeita, dano parcial, quebra, PvP desligado, feixe sem guarda/custo de Ki/pulsos, cancelamento e reconexão.
4. CI ForgeGradle resolver processo filho com JDK 17; timeout Maven e fallback 404 continuam impedimentos separados caso reapareçam.
5. OMEGA repetir em execução distinta; ARGUS auditar SHA, logs e artefatos.

## Estado
Alteração de teste registrada; execução ainda pendente. Gate 2 permanece ABERTO. JAR, servidor e cliente não aprovados.

Sem merge em main, sem saves reais, sem publicação, sem monetização e sem código copiado de DMZ/DBC.
