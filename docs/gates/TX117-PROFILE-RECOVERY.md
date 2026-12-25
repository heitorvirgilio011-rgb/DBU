# DBU TX117 — Perfil versionado e recuperação conservadora

**Data:** 25/12/2026  
**Setores:** Engenharia (VAULT/CODEX), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX)  
**Branch:** `lab/tx117-profile-recovery-20261225`, derivada da branch TX116; main não alterada.

## Motivo e continuidade
TX116 confirmou ausência de JDK 17, Gradle e MDK. Nesta rodada, uma nova tentativa real ao endpoint oficial do MDK Forge 1.20.1-47.4.32 terminou em curl exit 6: `Could not resolve host: maven.minecraftforge.net`. Nenhum arquivo foi obtido. Ambiente: OpenJDK/Javac 21.0.12.1; Gradle ausente.

## Entrega laboratorial
- `src/profile_store.py`: envelope JSON schemaVersion=1; estados ABSENT/VALID/INVALID/FUTURE; escrita em temporário, flush/fsync e replace atômico; backup antes de substituir.
- `tests/test_profile_store.py`: sete testes determinísticos.
- `evidence/phoenix-red.log`: teste de regressão que falhou antes da correção.
- `evidence/tests.log`: suíte após correção.
- `README.md`: garantias e limites.

## Correção PHOENIX
O teste novo `test_recovery_candidate_cannot_be_overwritten_implicitly` reproduziu uma falha: quando o primário era inválido e o backup válido, `load()` devolvia RECOVERED_BACKUP e `save()` aceitava sobrescrever o primário corrompido. Corrigi `save()` para inspecionar o arquivo primário diretamente e recusar escrita se ele não estiver VALID; também recusa escrita se houver backup sem primário, exigindo recuperação explícita.

## Testes reais
Comando: `python -m unittest discover -s tests -v`.
- Antes da correção: **6 PASS / 1 FAIL** (falha reproduzida conforme esperado).
- Depois da correção: **7/7 PASS**.
Casos: round-trip; interrupção antes de replace; schema futuro preservado; primário inválido + backup candidato; proibição de sobrescrever candidato de recuperação; inválido sem backup; envelope inválido.

## Limitações
Modelo Python local, não Java/Forge. Single-process; sem lock interprocesso/servidor. Não prova perda de energia, falha de controlador, corrupção de filesystem nem portabilidade total. Backup e primário não são transação multi-arquivo. Nenhum save real, JVM 17, Forge, cliente, servidor dedicado ou multiplayer foi testado. Recuperação não é aplicada automaticamente.

## Fonte técnica
Forge 1.20.1 downloads consultados em 25/12/2026: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html — 47.4.32 Latest/Recommended; MDK SHA-1 publicado `bddc4cafd9e0d28d504e59a77e2eb092d7516502`, não calculado localmente porque o download falhou.
Gradle Wrapper: https://docs.gradle.org/current/userguide/gradle_wrapper.html
Gradle build security: https://docs.gradle.org/current/userguide/securing_build_tool.html

## Próximo responsável / aceite
VAULT + CODEX: revisar portabilidade Java NIO e contrato de backup. PHOENIX: ampliar casos de falha; SENTINEL reproduzir; OMEGA repetir independentemente; ARGUS auditar separadamente. FORGE/DEVOPS/SANDBOX retomam Frente B quando JDK 17 e DNS/HTTPS funcional estiverem disponíveis. Gate 2 permanece PENDING.

Nenhuma alteração em main, legado, saves, instalação, texturas ou Resource Pack. Nenhum código DMZ/DBC copiado. Sem publicação/monetização.
