# TX259 — Auditoria do smoke test Forge dedicado

Data: 2027-01-02
Escopo: laboratório isolado; revisão da TX257/TX258; nenhuma alteração em main.

## Evidência consultada

- Repositório: https://github.com/heitorvirgilio011-rgb/DBU
- Branch examinada: `lab/tx258-smoke-shutdown-fix-20270102`
- Execução TX257: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53236698460
- Job: `dedicated-server-smoke`, ID `164862257631`
- Resultado do job: `completed / cancelled`.
- Passos concluídos: checkout, Java 17, recuperação do artefato TX255, staging do JAR e instalação do servidor Forge.
- Passo de inicialização/inspeção/encerramento: cancelado.

A consulta do job comprova preparação e instalação, mas não comprova encerramento limpo. A referência `Done (21.475s)` mencionada no relatório anterior não foi recuperada nesta consulta como log independente; portanto, não é promovida aqui a prova de sucesso completo.

## Falha técnica identificada na automação

O workflow anterior usava `kill -0 PID` para inferir que o processo ainda estava ativo. Em processos filhos que já terminaram mas ainda não foram recolhidos pelo shell, o estado zombie pode continuar respondendo ao teste de existência. Isso pode provocar falso timeout e SIGTERM desnecessário.

## Correção aplicada nesta rodada

Arquivo atualizado:
`.github/workflows/tx257-dedicated-server-smoke.yml`

A espera agora consulta o estado do processo via `ps -o stat=`, considera estado vazio ou `Z` como encerrado, recolhe o processo com `wait` e exige status zero. Mantém o timeout de encerramento e os logs como artefato.

## Testes

- Revisão estática do YAML e do fluxo shell: concluída.
- Execução GitHub Actions após a correção: aguardando novo push/execução.
- Inicialização real do servidor: não revalidada nesta rodada.
- Carregamento da classe principal DBU: não comprovado.
- Encerramento limpo: não comprovado.

## Separação de evidências

- Laboratório/GitHub: workflow atualizado e commit registrado.
- Forge: instalação anterior concluída; nova execução pendente.
- Servidor: job anterior cancelado durante etapa de smoke.
- Cliente/jogo: não testado.

## Próximo responsável funcional

FORGE/DEVOPS executam a nova pipeline; SENTINEL valida o log de prontidão; OMEGA repete o ciclo; ARGUS audita os logs de forma independente. NEXUS só inicia o marcador de mod após confirmar o caminho de carregamento da classe principal.

## Critério de aceite

Execução nova com status success; log de prontidão Forge; confirmação explícita de carregamento DBU; comando stop; processo recolhido com status zero; artefatos de log preservados.

Nenhuma alteração em main, nenhum merge, nenhum save real, nenhuma publicação ou monetização.
