# DBU TX122 — Proteção de identidade no armazenamento de perfil

Data: 2026-12-26 (America/Sao_Paulo)

## Setores e escopo
Engenharia (VAULT/CODEX) e Correção/Qualidade (PHOENIX/SENTINEL). Rodada limitada a reproduzir e corrigir sobrescrita de identidade no protótipo TX120. Nenhuma integração Forge, nenhum save real e nenhuma alteração em main.

## Defeito reproduzido (teste vermelho)
O método `save(Profile)` validava o estado do arquivo existente, mas não comparava o UUID persistido com o UUID do novo perfil. Um chamador que associasse incorretamente o caminho de um jogador poderia substituir o perfil de A pelo perfil de B.

Execução antes da correção:
- `identity-mismatch-rejected=false`
- `original-profile-preserved=false`
- Processo terminou com AssertionError, como esperado para o teste que falha.

## Correção
Antes de criar arquivos temporários, o método agora compara `current.profile.playerId()` com `profile.playerId()`. Se forem diferentes, lança IOException e não inicia a sequência de gravação.

## Evidência após correção
- Compilação: `javac --release 17 -Xlint:all` — sucesso.
- Regressão TX120: **8/8 PASS**.
- Teste novo de identidade: **2/2 PASS**.
- `javap -verbose`: bytecode major version **61** (Java 17).
- O ensaio foi executado com OpenJDK/Javac 21.0.12.1, usando `--release 17`; JVM 17 real continua pendente.
- Transparência de execução: o executor local não conseguiu acessar a rede para baixar o MDK nem materializar diretamente o blob do GitHub. O teste foi compilado contra uma cópia local fiel do comportamento TX120 recuperado pelo conector; a alteração equivalente foi gravada separadamente no arquivo-fonte versionado. A compilação local, portanto, não é alegada como build do checkout remoto limpo.
- Arquivos e logs da rodada estão em `lab/tx122-identity-guard-20261226/`.

## Verificação paralela da Frente B
- Ambiente local consultado nesta rodada: Linux x86_64, OpenJDK/Javac 21.0.12.1; `gradle` ausente; nenhum JDK 17 encontrado em `/usr/lib/jvm` ou `/opt`.
- Tentativa de obter o MDK oficial 1.20.1-47.4.32 em `maven.minecraftforge.net` falhou por DNS no executor (`curl: (6) Could not resolve host`). O SHA-1 oficial publicado permanece `bddc4cafd9e0d28d504e59a77e2eb092d7516502`; o arquivo não foi baixado nem validado localmente.
- Não houve build Forge, JAR do mod, inicialização do Minecraft ou teste de jogo.

## Limites e riscos remanescentes
- Sem lock entre processos; concorrência de múltiplos escritores continua insegura.
- Sem injeção de falhas de filesystem em cada etapa.
- Sem teste de crash/power loss, JVM 17, Forge, servidor ou multiplayer.
- Protótipo continua proibido para saves reais.

## Próximos responsáveis e aceite
- OMEGA: repetir a regressão em checkout limpo e confirmar o bloqueio UUID divergente.
- ARGUS: auditoria independente de código, logs e ausência de saves reais.
- VAULT/CODEX: especificar coordenação de escritor único/lock e identidade derivada do UUID.
- DEVOPS/FORGE: desbloquear JDK 17 + MDK oficial; não misturar com o aceite TX122.

## Gestão e cobertura
O organograma fornecido soma 58 funções em 12 setores (5+6+7+6+5+4+4+3+4+2+6+6). A meta declarada é 60 funções em 14 setores; faltam identificar nominalmente 2 setores e 2 funções. ATHENA deve reconciliar a estrutura antes de afirmar cobertura integral.

## Decisão
Defeito específico corrigido em laboratório; regressão local aprovada. Validação independente pendente. Gate 2 permanece PENDING; TX122 não é integração Forge nem aprovação de uso em dados de jogadores.