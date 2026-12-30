# TX215 — Isolamento do diretório de execução do cliente

Data: 2026-12-29
Frente: B — cliente Forge 1.20.1 / Java 17
Branch: lab/tx202-wrapper-version-reconciliation-20261229
Estado: BLOQUEIO DE SEGURANÇA IDENTIFICADO / CLIENTE NÃO EXECUTADO

## Escopo
Revisar o diretório de trabalho efetivo de `runClient` antes de qualquer inicialização gráfica. Objetivo: impedir que o cliente experimental reutilize mundos, configurações ou dados do servidor e garantir que nenhum save pessoal seja tocado.

## Evidência direta
Arquivo `mod/build.gradle`, blob SHA `2cbf77758e53459211b263fe91309aa34fc9ba1d`:
- O bloco `minecraft.runs.configureEach` define `workingDir.convention layout.projectDirectory.dir('run')`.
- Os perfis `client` e `server` não substituem explicitamente esse diretório.
- O workflow `.github/workflows/tx205-forge-build.yml`, blob SHA `1a94692c48781c9a95fffa036a68338bd3a7a049`, executa `runServer` no mesmo projeto e cria `mod/run/eula.txt`.
- A task `runClient` existe, mas o workflow não a chama.

## Diagnóstico de risco
Com a configuração atualmente visível, cliente e servidor herdam o mesmo diretório convencional `mod/run`. Não há prova de que esse diretório esteja vazio ou de que o cliente tenha um caminho separado. Executar `runClient` sem isolamento pode misturar logs/configurações e, dependendo dos argumentos e estado do diretório, expor dados de mundo de teste ao cliente.

Não foi iniciado cliente nesta rodada. Não foi aberto, copiado, modificado ou apagado qualquer save.

## Próxima alteração permitida em laboratório
Antes de executar o cliente, adicionar uma propriedade explícita e validada para diretório de execução do cliente (por exemplo, `-PdbuClientRunDir=<workspace temporário>`) e fazer o perfil `client` usar esse diretório isolado. A alteração deve:
1. rejeitar caminho vazio, relativo ambíguo ou igual ao diretório do servidor;
2. criar diretório temporário novo por execução;
3. confirmar por log o caminho absoluto efetivo;
4. garantir que não exista `saves/` herdado/copied-in;
5. manter `runServer` inalterado;
6. registrar o diretório e seus arquivos antes/depois;
7. excluir o diretório temporário após arquivar logs, sem tocar em nenhum outro caminho.

A implementação deve ser revisada e compilada antes de chamar `runClient`. Não assumir que apenas configurar Xvfb isola dados.

## Critérios de aceite TX216
- Teste unitário/script comprova que diretório de cliente é distinto do diretório do servidor.
- Caminho efetivo é absoluto, recém-criado e exclusivo da execução.
- Nenhum save pessoal ou diretório `mod/run/saves` é usado.
- `runClient` inicia sob Xvfb e carrega o namespace DBU.
- Um marcador de readiness da tela principal é identificado no código/log; se não existir, resultado permanece inconclusivo.
- Saída limpa é demonstrada; kill/timeout não contam como PASS.
- Segunda execução reproduz o resultado.
- Logs, crash reports e hashes são arquivados.

## Responsáveis funcionais
- SANDBOX + DEVOPS: isolamento do diretório e Xvfb.
- CODEX: revisar a alteração do working directory.
- FORGE: compilar e executar somente após o isolamento.
- SENTINEL: verificar logs/readiness.
- PHOENIX: reproduzir e corrigir falhas confirmadas.
- OMEGA: repetir regressão após correção.
- ARGUS: auditar caminhos, hashes e artefatos.
- Fundador: aprovar qualquer integração estratégica.

## Estado dos gates
- Build Java 17 / Forge: evidência verde da TX212.
- Servidor dedicado: evidência verde da TX212.
- Cliente: NÃO EXECUTADO.
- Multiplayer, persistência/reconexão e ciclo Saiyajin: NÃO VALIDADOS.
- Gate 2 geral: ABERTO.

## Restrições
Sem merge em main, publicação, monetização, alteração da instalação principal, acesso a saves reais ou cópia de código DMZ/DBC. Texturas permanecem exclusivas do fundador.
