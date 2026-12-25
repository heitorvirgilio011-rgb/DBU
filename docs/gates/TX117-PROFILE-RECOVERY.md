# DBU TX117 — Perfil versionado e recuperação conservadora

**Data:** 25/12/2026  
**Setores:** Engenharia (VAULT/CODEX), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX)  
**Branch:** `lab/tx117-profile-recovery-20261225` (derivada da branch TX116, sem alteração de main)

## Por que esta rodada
TX116 confirmou que a Frente B continua sem JDK 17, Gradle ou MDK. Nesta execução houve nova tentativa real ao endpoint oficial do MDK: `curl` terminou com exit 6 (`Could not resolve host: maven.minecraftforge.net`). Nenhum arquivo foi baixado. Como a infraestrutura Forge continua bloqueada, avancei uma entrega independente da Frente A para reduzir risco de perda de dados.

## Entrega de laboratório
- `src/profile_store.py`: envelope JSON versionado; estados ABSENT/VALID/INVALID/FUTURE; gravação em temporário, flush/fsync e replace atômico; backup do último perfil antes de substituir; recusa sobrescrever perfil inválido/futuro.
- `tests/test_profile_store.py`: seis testes determinísticos.
- `evidence/tests.log`: saída integral da execução.
- `README.md`: garantias e limitações.
- `SHA256SUMS`: hashes dos arquivos-fonte/teste/evidência.

## Testes reais
Comando: `python -m unittest discover -s tests -v`  
Resultado: **6/6 PASS**.
1. AUSENTE e round-trip válido.
2. Interrupção injetada antes do replace preserva o perfil antigo.
3. Schema futuro é classificado FUTURE e não pode ser sobrescrito.
4. Perfil primário inválido permanece intacto; backup válido é oferecido como candidato de recuperação.
5. Perfil inválido sem backup não pode ser sobrescrito.
6. Envelope inválido é rejeitado.

## Limitações explícitas
- Modelo Python local, não implementação Java/Forge.
- Single-process; sem lock interprocesso/coordenação de servidor.
- Não prova perda de energia, falha de controlador, corrupção de filesystem nem semântica idêntica em todos os SOs.
- Backup e arquivo primário não são uma transação multi-arquivo; recuperação é apresentada como candidata, nunca aplicada silenciosamente.
- Nenhum save real, cliente, servidor dedicado, multiplayer ou Forge foi testado.

## Bloqueio Frente B nesta rodada
Ambiente ainda tem OpenJDK/Javac 21.0.12.1, sem Java 17 e sem Gradle. Nova tentativa de MDK 47.4.32 falhou por DNS (exit 6). SHA-1 oficial publicado é `bddc4cafd9e0d28d504e59a77e2eb092d7516502`, mas não houve artefato para calcular/verificar hash.

Fonte Forge consultada em 25/12/2026: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html  
Gradle recomenda checksum SHA-256 independente para distribuição e validação do Wrapper JAR: https://docs.gradle.org/current/userguide/securing_build_tool.html

## Próximo responsável / aceite
VAULT + CODEX: revisar contrato e definir portabilidade Java/NIO e política de backup. PHOENIX deve criar casos de falha adicionais; SENTINEL reproduzir; OMEGA repetir independentemente; ARGUS auditar. Aceite futuro inclui testes em JVM 17, falha durante escrita, reinício de processo e filesystem alvo, além de integração em servidor descartável.
FORGE/DEVOPS/SANDBOX retomam a Frente B assim que JDK 17 e DNS/HTTPS funcional estiverem disponíveis. Gate 2 permanece PENDING.

Nenhuma alteração em main, legado, saves, instalação, texturas ou Resource Pack. Nenhum código DMZ/DBC copiado; nenhuma publicação/monetização.
