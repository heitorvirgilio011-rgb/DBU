# TX213 — Contrato de validação do cliente Forge (pré-execução)

Data: 2026-12-29
Frente: B — alfa jogável em laboratório isolado
Branch: lab/tx202-wrapper-version-reconciliation-20261229
Estado: CONTRATO DEFINIDO / TESTE DE CLIENTE AINDA NÃO EXECUTADO

## Contexto verificado

A TX212 (workflow run 52607856861, commit e52487b4b0a252957c366dc105e5ae72840c8b86) comprovou build Java 17/Gradle 9.8.2, inicialização de servidor dedicado Forge 1.20.1-47.4.32, carregamento do namespace dbuexperimental e encerramento gracioso com salvamento das dimensões.

A mesma evidência declara explicitamente: teste de cliente NOT RUN, login NOT RUN, multiplayer/reconexão NOT RUN. Portanto, este documento não promove o Gate 2.

## Objetivo delimitado

Definir o primeiro teste de cliente antes de implementar novas mecânicas. Usar somente instância descartável Forge 1.20.1, Java 17 e os JARs do artefato TX212. Não apontar para diretórios de mundos reais, launcher principal ou saves pessoais.

## Pré-condições

1. Artefato TX212 baixado do GitHub Actions e digest do ZIP conferido:
   6a81b3d0dd3d92ce4998fe4cf901e830c0ae8f494f616aee9f2d33bccc115152
2. Selecionar um dos JARs experimentais e registrar seu SHA-256; não misturar variantes na mesma execução.
3. Instância nova, sem outros mods, com Minecraft 1.20.1 / Forge 47.4.32 / Java 17.
4. Diretório de jogo e diretório de dados temporários exclusivos do teste; nenhum save real montado.
5. Capturar versão Java, versão Forge, comando de inicialização, stdout/stderr, latest.log e crash-reports.

## Procedimento

1. Criar uma instância descartável limpa com Forge 1.20.1-47.4.32.
2. Copiar apenas o JAR selecionado para a pasta mods dessa instância.
3. Iniciar o cliente e aguardar a tela principal, sem carregar mundo real.
4. Confirmar no log o registro/carregamento do mod DBU e a ausência de exceção fatal, mod dependency failure ou crash report.
5. Fechar o cliente normalmente.
6. Repetir uma segunda inicialização limpa para detectar falha não determinística.
7. Arquivar logs, captura da tela principal, versão do JAR e SHA-256.

## Critérios de aceite

- Duas inicializações independentes chegam à tela principal.
- O mod DBU aparece carregado na lista/registro de mods e no log correspondente.
- Nenhum crash report ou exceção fatal atribuível ao DBU.
- Encerramento normal nas duas execuções.
- Artefatos e hashes correspondem exatamente ao JAR testado.
- O teste não acessa nem altera mundos/saves reais.

Qualquer falha deve ser preservada como evidência e encaminhada a PHOENIX com passos mínimos de reprodução. Não corrigir silenciosamente o log nem classificar falha de ambiente como bug do DBU.

## Separação das evidências

- Build/compilação: TX212, GitHub Actions.
- Servidor dedicado: TX212, log tx205-server-smoke.log.
- Cliente: ainda NÃO EXECUTADO; exige ambiente gráfico/instância cliente descartável.
- Multiplayer/login/reconexão: NÃO EXECUTADOS.
- Gameplay Saiyajin: NÃO EXECUTADO.

## Próximos responsáveis funcionais

- SANDBOX/DEVOPS: disponibilizar runner de cliente gráfico descartável ou instrução reproduzível para instância local temporária.
- FORGE: executar as duas inicializações e preservar logs.
- SENTINEL: classificar os resultados sem confundir build, servidor e cliente.
- PHOENIX: reproduzir e corrigir qualquer falha confirmada junto ao dono do módulo.
- OMEGA: repetir independentemente após correção.
- ARGUS: auditar hashes e pacote de evidências.
- CODEX: emitir parecer técnico após evidência de cliente.
- Fundador: aprovar qualquer integração estratégica; nenhuma integração é autorizada por este contrato.

## Restrições

Nenhum merge em main, publicação, monetização, alteração de instalação principal, acesso a saves reais ou cópia de código DMZ/DBC. Texturas continuam exclusivas do fundador.

## Decisão

TX212 aprova somente o subgate build + servidor dedicado. TX213 define o contrato para o próximo teste; não afirma que o cliente foi iniciado. O Gate 2 geral permanece ABERTO até cliente, login/multiplayer, persistência/reconexão e ciclo Saiyajin serem comprovados separadamente.
