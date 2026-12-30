# TX219 — Prova automatizada da separação dos diretórios do cliente

Data: 2026-12-30 (America/Sao_Paulo)
Branch: `lab/tx202-wrapper-version-reconciliation-20261229`

## Leitura e confirmação do registro anterior
- TX218 alterou `mod/build.gradle` para aceitar `-PdbuClientRunDir=<caminho>`, manter padrão sob `build/tx218-client-run` e rejeitar caminhos canônicos iguais ou sobrepostos ao diretório do servidor `mod/run`.
- Commit de código TX218: `0182662ff1c956c138f9ef3fab73610aa8b64c09`.
- A execução GitHub Actions associada a esse commit foi localizada pela API: run `52671770632`, execução #14, evento `push`, conclusão `success` (iniciada em 2026-12-30T03:32:30Z e concluída em 03:36:17Z).
- Importante: o workflow anterior aprovava build/testes e smoke test do servidor, mas não inicializava o cliente Minecraft. Portanto, run #14 não comprova abertura gráfica do cliente.

## Entrega desta rodada
Arquivo atualizado: `.github/workflows/tx205-forge-build.yml`.

Foi adicionada uma etapa TX219 de validação de configuração com `runClient --dry-run`:
1. Seleciona `build/tx219-client-a` e exige o marcador `TX218_CLIENT_WORKING_DIR`.
2. Seleciona `build/tx219-client-b` e exige o marcador de caminho correspondente.
3. Confirma que a configuração rejeita `run/tx219-overlap`, que fica dentro do diretório do servidor.
4. Armazena os logs da validação como evidência do artefato CI.

A validação usa `--dry-run`: ela avalia a configuração Gradle e os caminhos sem iniciar Minecraft. É uma prova de isolamento/configuração, não um teste de cliente jogável.

## Evidências
- Commit do workflow TX219: `457e4152527942dd6c5a1f5828d47532c9832468`.
- Run #14 TX218: `https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52671770632` — sucesso real de build e servidor.
- Nova execução TX219: aguardando o push do workflow atualizado.
- Inicialização gráfica do cliente, tela principal, gameplay, multiplayer e reconexão: ainda não executados nesta rodada.

## Pesquisa pública atualizada em 2026-12-30
- Forge oficial para Minecraft 1.20.1 lista 47.4.32 como Recommended e Latest, com data 2026-12-18: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Repositório oficial MinecraftForge informa Java 17 para Minecraft 1.18–1.20.4: https://github.com/MinecraftForge/MinecraftForge
- Gradle 9.8.2 release notes: https://docs.gradle.org/9.8.2/release-notes.html
Nenhuma versão ou dependência foi alterada nesta rodada.

## Responsáveis funcionais e aceite
- CODEX: revisar regra canônica de disjunção.
- DEVOPS/FORGE: confirmar CI verde com os dois caminhos distintos.
- SANDBOX: manter diretórios de teste descartáveis.
- SENTINEL: inspecionar logs TX219.
- PHOENIX: tratar falha reproduzível.
- OMEGA: repetir a validação de regressão.
- ARGUS: auditar separadamente build, servidor e cliente.

Critério de aceite TX219: workflow verde; os dois diretórios exclusivos são aceitos e o caminho sobreposto é rejeitado. O próximo gate, TX220, continua sendo smoke test gráfico real do cliente em display virtual, com marcador explícito de carregamento e política de encerramento; timeout forçado não será classificado como encerramento gracioso.

## Limites preservados
Nenhum merge em `main`, publicação, monetização, alteração de instalação principal ou acesso a saves reais. Nenhum código DMZ/DBC foi copiado. Texturas continuam sob responsabilidade exclusiva do fundador.
