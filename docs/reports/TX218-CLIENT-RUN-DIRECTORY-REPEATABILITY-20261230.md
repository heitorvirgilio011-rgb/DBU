# TX218 — Diretório de cliente repetível e disjunto do servidor

Data: 2026-12-30 (America/Sao_Paulo)
Branch: `lab/tx202-wrapper-version-reconciliation-20261229`
Commit de código: `0182662ff1c956c138f9ef3fab73610aa8b64c09`

## Leitura do último registro
TX217 confirmou que a execução GitHub Actions 52655541418 aprovou build e smoke test do servidor, mas não executou `runClient`. O relatório também identificou que a guarda TX216 rejeitava qualquer diretório de cliente com uma pasta `saves` preexistente, bloqueando relançamentos legítimos.

## Entrega desta rodada
Arquivo alterado: `mod/build.gradle`.

- Removida a rejeição genérica de uma pasta `saves` já existente. Diretório de saves do cliente não é, por si só, evidência de compartilhamento com saves pessoais.
- Adicionada propriedade Gradle `-PdbuClientRunDir=<caminho>` para selecionar um diretório descartável novo por execução.
- Mantido um diretório padrão isolado sob `mod/build/tx218-client-run`.
- Adicionada validação canônica de que os caminhos do cliente e do servidor são disjuntos; rejeita igualdade, cliente dentro do servidor ou servidor dentro do cliente.
- Mantida a criação do diretório e o log `TX218_CLIENT_WORKING_DIR`.
- Perfil de servidor, `main`, saves pessoais e dependências não foram alterados.

## Testes e evidências
- Inspeção do bloco TX216 e confirmação da substituição exata: aprovada localmente durante a operação de edição via GitHub Contents API.
- Commit gravado na branch experimental: `0182662ff1c956c138f9ef3fab73610aa8b64c09`.
- Compilação após TX218: aguardando execução CI.
- `runClient` / display virtual: não executado nesta rodada.
- Inicialização visual, gameplay, multiplayer e reconexão: não testados.

## Próxima validação
1. Confirmar no GitHub Actions a execução push do commit TX218 e resultado de `clean build`/regressões.
2. Validar os caminhos com duas propriedades distintas:
   - `-PdbuClientRunDir=<build>/tx218-client-run-1`
   - `-PdbuClientRunDir=<build>/tx218-client-run-2`
3. Confirmar que ambos são disjuntos de `mod/run` e entre si.
4. Só então introduzir smoke test gráfico com timeout e estratégia explícita de encerramento do cliente; não interpretar timeout forçado como inicialização aprovada.

## Responsáveis funcionais e aceite
- CODEX: revisar a regra de disjunção de caminhos.
- SANDBOX: fornecer diretórios temporários exclusivos.
- FORGE/DEVOPS: executar CI e preparar o teste gráfico.
- SENTINEL: guardar logs e crash reports.
- PHOENIX: reproduzir e corrigir falhas.
- OMEGA: repetir regressão de forma independente.
- ARGUS: auditar evidência separando build, servidor, cliente e gameplay.

Critério de aceite TX218: CI verde após o commit e prova de dois caminhos de cliente distintos, ambos disjuntos de `mod/run`. A inicialização gráfica continua sendo um critério separado e ainda não aprovado.

Nenhum merge em `main`, publicação, monetização, alteração de instalação principal ou acesso a saves reais.
