# TX215 — Revisão estática dos contratos de personagem, missão e recuperação

**Data:** 2026-12-30  
**Base verificada:** `ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d`  
**Branch:** `audit/tx215-persistence-contract-review-20261230`  
**Escopo:** inspeção estática de código no laboratório; nenhuma alteração no código de gameplay, nenhuma execução de testes nesta rodada.

## Resultado da rodada

A execução GitHub Actions #52793348639 existe e terminou com sucesso. O job `forge-build` (ID `163412019456`) marcou como concluídas com sucesso as etapas de JDK 17, validação do Gradle Wrapper, compilação/verificações configuradas, isolamento de diretório do cliente, inicialização de servidor Forge descartável e smoke de cliente sob Xvfb. O artefato `tx205-forge-build-evidence` tem 1.161.759 bytes e digest SHA-256 `d36b5458f7a7ebe18b4e04217db98a153daabe54175a4e90f28230173785acdf`.

Isso comprova o workflow automatizado configurado, não uma sessão manual de jogo nem os cenários funcionais de missão/reconexão abaixo.

## Arquivos inspecionados

- `mod/src/main/java/br/com/dbu/experimental/core/PlayerProfile.java` — blob `7af98d85b5c3154cd9b35eeac29d14dd3eeb35f1`
- `mod/src/main/java/br/com/dbu/experimental/forge/ProfileStore.java` — blob `c75f656920cceda3f4ea788f6377ca159aee0aa5`
- `mod/src/main/java/br/com/dbu/experimental/forge/SaveRecovery.java` — blob `443b374b7d43ceb5214b6db0fba0423ebd047b4b`

## Achados estáticos

1. **Recompensa de missão idempotente no modelo:** `completeMission()` só aceita `FIGHT`, verifica `missionRewarded`, marca a missão como concluída e credita TP. Repetição no mesmo objeto retorna `false`. Falta ainda teste automatizado que prove persistência desse bloqueio após save/reload e reconexão.
2. **Leitura protegida:** `ProfileStore.read()` exige tipos NBT e versão exatos; valores inválidos retornam `PROTECTED`. `write()` bloqueia sobrescrita de um perfil existente que não seja válido. Isso é uma proteção relevante, mas não substitui testes com NBT truncado, tipos incorretos e versão futura.
3. **Risco a investigar em recuperação:** `SaveRecovery.onLoad()` retorna cedo quando `p.getPersistentData()` já contém `Player.PERSISTED_NBT_TAG`. É necessário provar, com fixture real de evento Forge, se dados persistentes de outros mods podem fazer essa condição impedir a recuperação DBU quando o perfil DBU estiver ausente. Registrar como hipótese, não como bug confirmado.
4. **Backup sem confirmação de sucesso:** `keep()` captura IOException e registra erro, mas não devolve status ao chamador. Antes de qualquer recuperação automática, adicionar teste/falha simulada de cópia para provar que a recuperação não prossegue sob a falsa suposição de que o backup foi preservado. Não alterar esse comportamento nesta rodada.
5. **Concorrência de recuperação:** `RECOVERED` é um `HashSet<UUID>` estático. Verificar/documentar que os callbacks relevantes são sempre executados na thread do servidor; caso contrário, proteger acesso ou mover para estrutura adequada. Não classificado como falha sem evidência de thread concorrente.

## Matriz de validação pendente

| Caso | Evidência exigida | Estado |
|---|---|---|
| Completar missão duas vezes | teste unitário: primeira true, segunda false, TP sem duplicação | Aguardando teste |
| Salvar e recarregar após recompensa | fixture NBT + reload + tentativa repetida | Aguardando teste |
| Perfil NBT com tipo errado | leitura PROTECTED e bytes originais preservados | Aguardando teste |
| Versão futura | escrita bloqueada, tag intacta | Aguardando teste |
| .dat corrompido + .dat_old válido | restauração DBU sem substituir inventário/posição | Aguardando teste |
| Falha de cópia de backup | recuperação interrompida ou claramente reportada sem alegar backup | Aguardando teste |
| ForgeData presente sem chave DBU | verificar se recuperação continua quando DBU está ausente | Aguardando teste |
| Reconexão | estado da missão/recompensa permanece idêntico | Aguardando teste |

## Próximos responsáveis funcionais

- **VAULT:** fornecer fixtures NBT e testes de persistência/recovery.
- **SENTINEL:** implementar testes reproduzíveis; incluir teste que falha para cada regressão.
- **PHOENIX:** assumir somente falhas reproduzidas e corrigir com o dono do módulo.
- **OMEGA:** repetir a suíte independentemente.
- **ARGUS:** revisar evidências e integridade dos backups.
- **CODEX:** decidir contrato de recuperação após os resultados.

## Critério de aceite

Todos os casos da matriz executados em laboratório descartável, evidência dos resultados anexada, sem sobrescrita de perfil inválido, sem recompensa duplicada e sem alteração de saves reais.

## Limites

Nenhum merge, publicação, monetização, alteração em `main`, instalação principal ou saves reais. Nenhum código de terceiros foi copiado. Texturas permanecem sob responsabilidade exclusiva do fundador.
