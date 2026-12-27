# DBU TX144 — Probe de recuperação após encerramento de processo

Data: 2026-12-26
Frente: A — persistência / integridade; entrega independente do Forge.
Setores/funções: Engenharia (VAULT/CODEX), Qualidade (SENTINEL/PHOENIX), Infraestrutura (SANDBOX), Administração (JARVIS).

## Leitura do último registro
TX143 foi relido no GitHub antes desta rodada. O relatório confirma ausência de JDK 17 e MDK no container; nenhuma compilação ou inicialização Forge havia ocorrido.

## Escopo executado
Criar um probe independente com SQLite temporário e IDs sintéticos. Um subprocesso grava uma recompensa e encerra sem devolver confirmação; um segundo subprocesso repete a mesma chave; o processo de teste consulta o banco e verifica saldo e quantidade de recibos.

## Evidência local
Comando: `python /tmp/tx144_restart_recovery_test.py`
Resultado: 1 teste executado, 0 falhas, 0 erros.
Asserções: subprocessos concluíram com código 0; saldo final = 100; quantidade de recibos = 1.
Banco criado em diretório temporário e removido ao final.

## Limites importantes
Este probe é uma implementação mínima e independente do contrato SQLite. Não importa nem testa diretamente o módulo TX141, não é código Java/Forge e não demonstra durabilidade em servidor Minecraft, hardware real, rede ou banco de produção. O resultado não substitui revisão do CODEX/VAULT nem auditoria OMEGA/ARGUS. Não houve alteração no projeto oficial, legado ou saves.

## Fontes públicas consultadas nesta rodada
- Forge oficial 1.20.1: 47.4.32 consta como Latest e Recommended; publicação em 2026-12-18; MDK SHA-1 bddc4cafd9e0d28d504e59a77e2eb092d7516502 e MD5 e2374a80e9ecc5c964083f7eddb183f6. https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- The Hacker News, 2026-12-25: incidente Adoptium; chave de assinatura de metadados do Marketplace exposta e usada para alterar temporariamente uma URL; nenhum arquivo de release Temurin foi identificado como modificado nas verificações relatadas; API restaurada e segredos afetados rotacionados segundo a atualização citada. https://thehackernews.com/2026/12/leaked-adoptium-key-used-to-sign.html
- HOL Blog, publicado há 3 dias (consultado em 2026-12-26): contextualiza os bots e os escopos de credenciais expostos. https://hol.org/blog/eclipse-temurin-adoptium-ci-compromise

## Decisão de aquisição Java
Não selecionar espelho alternativo. Para retomar TX143, exigir arquivo oficial de release, SHA-256 comparado a valor publicado pelo projeto e verificação da assinatura GPG do release quando disponível. O incidente afetou assinatura de metadados do Marketplace; não confundir essa chave com a chave GPG dos binários.

## Próximos responsáveis e aceite
- CODEX/VAULT: comparar o probe com o contrato TX140/TX141 e definir migração para persistência Java.
- OMEGA: repetir o teste em execução independente e adicionar falha entre commit e resposta.
- ARGUS: auditar código, comando e resultado.
- TOOLSMITH/SANDBOX: retomar aquisição JDK 17 e MDK; build só após verificação.
Aceite desta rodada: probe executado após encerramento de dois subprocessos, saldo 100 e um único recibo; relatório versionado.
