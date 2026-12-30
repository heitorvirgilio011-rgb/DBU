# TX217 — Resultado de CI da TX216 e bloqueios do smoke test de cliente

Data da verificação: 2026-12-29 (America/Sao_Paulo)
Branch: `lab/tx202-wrapper-version-reconciliation-20261229`
Commit testado: `33372a91488cc5cd751769dbc613b6ef51c58f04`

## Evidência real do GitHub Actions

Execução associada ao commit (evento push):
- Run ID: `52655541418`
- Workflow: `TX205 — Forge 1.20.1 Java 17 build and regression`
- Resultado geral: `success`
- Job `forge-build`: `success`
- As etapas 2 a 10 concluíram com sucesso: checkout, JDK 17, validação do wrapper, verificação do checksum/URL Gradle 9.8.2, registro do ambiente, `clean build` com as suítes configuradas, inicialização e encerramento gracioso do servidor Forge descartável, registro de checksums e upload de artefatos.

Artefato:
- Nome: `tx205-forge-build-evidence`
- ID: `18201611837`
- SHA-256 do arquivo ZIP: `01f1dda6b95d0bfb0b24df91d09fa8bdb7da9cafc106c16608aa843af4a98569`
- Criado: 2026-12-30T01:39:50Z
- Expira: 2027-01-06T01:39:49Z
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52655541418

## Limite importante da evidência

O workflow executado não contém etapa `runClient`, nem Xvfb/display virtual. Portanto, o sucesso prova build, suítes configuradas e smoke test do servidor; **não prova inicialização do cliente Minecraft**. Cliente, tela principal e gameplay continuam pendentes.

## Risco encontrado para a próxima alteração

O bloco TX216 recusa iniciar quando `<clientDir>/saves` já existe. Como uma execução anterior do cliente pode criar esse diretório, essa guarda pode impedir uma segunda inicialização legítima, mesmo que o diretório seja dedicado e isolado. Antes de exigir duas inicializações, o teste deve usar um diretório novo por execução ou limpar somente o diretório temporário confirmado, nunca saves do usuário.

## Próxima tarefa delimitada — TX218

1. Manter a proteção de separação entre `mod/run` e o diretório do cliente.
2. Ajustar a estratégia de diretório para ser exclusivo por execução de CI (diretório temporário novo), sem apagar diretórios preexistentes arbitrariamente.
3. Adicionar execução de cliente em display virtual somente após confirmar suporte do workflow e limites de tempo; capturar log, crash report e marcador de carregamento DBU.
4. Executar duas vezes com diretórios temporários distintos.
5. Se o ambiente CI não conseguir abrir o cliente, registrar o erro concreto e não declarar aprovação.

## Classificação

- Laboratório/CI: build e servidor aprovados nesta execução.
- Forge cliente: não executado.
- Jogo visual: não testado.
- Servidor dedicado: inicialização e encerramento aprovados nesta execução.
- Multiplayer/reconexão/persistência do ciclo Saiyajin: não testados.
- Código: permanece na branch experimental; nenhum merge em `main`.

## Responsáveis funcionais

- FORGE/DEVOPS: implementar e executar o smoke test de cliente.
- SANDBOX: garantir diretório temporário exclusivo.
- SENTINEL: coletar logs e crash reports.
- PHOENIX: reproduzir e corrigir falhas.
- OMEGA: repetir regressão independentemente.
- ARGUS: auditar evidências e separar CI, cliente, jogo e servidor.
- CODEX: revisar arquitetura antes de qualquer proposta de integração.

Nenhuma alteração em saves reais, publicação ou monetização.
