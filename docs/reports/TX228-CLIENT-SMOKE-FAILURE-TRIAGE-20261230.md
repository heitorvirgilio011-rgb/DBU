# TX228 — Triagem do smoke gráfico e consolidação de evidências

**Data:** 30/12/2026  
**Setores funcionais:** Engenharia (FORGE/NEXUS), Infraestrutura (DEVOPS/SANDBOX), Qualidade (SENTINEL/OMEGA/ARGUS), Experiência (NOVICE/PSYCHE)  
**Repositório:** https://github.com/heitorvirgilio011-rgb/DBU  
**Branch:** `lab/tx228-client-smoke-failure-triage-20261230`  
**Base:** `2f889e34635aa6e5f8a8165706d69f6348b27ff8` (TX224)  
**Escopo:** auditoria da execução CI #23 e classificação do bloqueio do cliente; sem alteração de código de gameplay, sem merge em main, sem publicação e sem acesso a saves pessoais.

## 1. Resumo verificável

A execução mais recente encontrada no GitHub Actions é o Run #23:

- Run ID: `52865412222`
- Branch: `lab/tx224-gametest-terrain-ci-evidence-20261230`
- Commit: `2f889e34635aa6e5f8a8165706d69f6348b27ff8`
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52865412222
- Conclusão geral: **FAILURE**, exclusivamente no passo de smoke gráfico do cliente.

O log do job foi recuperado pelo GitHub e inspecionado. A execução comprova:

| Verificação | Resultado observado |
|---|---|
| Gradle clean build | **PASS** — BUILD SUCCESSFUL em 30s |
| Suítes automatizadas configuradas | **PASS** — task :test e :check concluídas |
| Forge GameTests | **PASS** — 61/61 obrigatórios |
| Guardas de diretório cliente/servidor TX219 | **PASS** |
| Servidor Forge descartável | **PASS** — iniciou, registrou namespace GameTest e encerrou normalmente |
| Cliente gráfico Xvfb | **FAIL / aguardando triagem** — não encontrou o marcador de ResourceManager em 90s |
| Coleta de evidências | **PASS** — artefato completo enviado |

## 2. Evidência do GameTest

O log da execução contém:

```
========= 61 GAME TESTS COMPLETE ======================
All 61 required tests passed :)
```

O servidor de teste foi encerrado normalmente depois de salvar mundo e chunks.

O teste canário de câmara vazia e as regressões anteriores estão, portanto, aprovados nesta execução de CI. Isso é evidência de Forge/GameTest, não de partida interativa.

## 3. Evidência do servidor

O smoke de servidor produziu:

```
SERVER_SMOKE_READY: dedicated Forge server reached Done and registered dbuexperimental GameTest namespace.
SERVER_SMOKE_PASS: startup, mod load, console stop, and graceful shutdown confirmed.
```

Classificação: inicialização e encerramento do servidor descartável aprovados.

## 4. Bloqueio do cliente gráfico

O passo TX210 iniciou o cliente em Xvfb com OpenAL null e limite de observação de 90 segundos. O log confirma:

- ModLauncher iniciado com Java 17.0.21.1.
- Forge 1.20.1-47.4.32 selecionado.
- Contexto OpenGL 4.6 obtido com llvmpipe.
- Mensagens de download de assets ausentes.
- Não foi encontrado `Reloading ResourceManager:` dentro da janela observada.
- O passo falhou antes de validar `Sound engine started`.

A condição de falha emitida foi:

```
TX210_CLIENT_FAIL: Minecraft client did not reach resource-manager initialization.
```

O log recuperado não mostra, no trecho final, assinatura de crash fatal ou exceção principal; mostra o cliente ainda no bootstrap/asset loading. A causa não está provada. Hipóteses a testar: limite de 90s insuficiente em runner frio, download de assets lento/incompleto, ou bloqueio real de inicialização. Não classificar como crash confirmado.

**Próxima verificação:** separar no workflow os marcadores de processo vivo, ResourceManager, tela/tick de jogo e áudio; capturar tempo por fase; repetir em ambiente com assets já aquecidos e, separadamente, em runner limpo. Só ampliar o timeout se os logs demonstrarem progresso contínuo e ausência de crash.

## 5. Artefato e integridade

Artefato CI:

- Nome: `tx205-forge-build-evidence`
- ID: `18289326396`
- Tamanho: 2.781.651 bytes
- SHA-256 do ZIP: `933b79522e0868acf9bceff72ec40861b4faa51c2b14f5cd782728e5d049b2be`
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52865412222/artifacts/18289326396
- Retenção informada pelo GitHub: até 06/01/2027.

Hashes dos JARs registrados no manifesto do job:

```
eb8a8c953e7f09c02bd789301c293e0ba29ac88626992366de0e031430d3ce89  dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar
d4185a23ce9f531709d7719118da168f4ef5264f50c1251759ef8b6bb81d4cdb  dbuexperimental-0.0.28-tx153-bootstrap.jar
```

Os JARs são artefatos experimentais do build. A inicialização do servidor foi validada; o cliente gráfico ainda não foi aprovado. Não declarar alfa jogável.

## 6. Decisão e próximo responsável

- **FORGE/DEVOPS:** instrumentar a fase de bootstrap do cliente e preservar logs completos.
- **SENTINEL:** definir critérios distintos para processo ativo, ResourceManager, áudio e entrada em mundo.
- **PHOENIX:** só corrigir código de runtime se um crash ou defeito for reproduzido; não tratar timeout do smoke como bug de gameplay.
- **OMEGA:** repetir as regressões 61/61 e servidor após qualquer ajuste.
- **ARGUS:** auditar artefatos, hashes e separação entre evidência de servidor, cliente e GameTest.
- **NEXUS/ORACLE/FRIDAY:** aguardar cliente validado para executar o ciclo visual de criação Saiyajin e menu de atributos.

Critério de aceite do próximo ciclo: cliente ultrapassa ResourceManager, inicializa áudio, abre mundo descartável e produz log inequívoco; em seguida, criar Saiyajin, abrir atributos, comprar TP e verificar reconexão.

## 7. Governança e limites

A lista funcional enviada ao projeto contém 58 funções distribuídas em 12 setores (soma dos quantitativos: 58). A meta declarada é 60 funções em 14 setores. ATHENA deve reconciliar os dois setores e duas funções ausentes com o fundador; não inventar cargos.

Nenhuma mudança foi feita em `main`, saves reais, instalação principal ou texturas do fundador. Nenhum código DMZ/DBC foi copiado. Nenhum gasto, release ou monetização foi iniciado.

**Conclusão:** Gate 2 permanece aberto. Build, suítes e GameTests 61/61 estão aprovados nesta revisão; servidor descartável aprovado; cliente gráfico bloqueado por ausência de marcador de ResourceManager no limite de 90s. Gameplay integrado não comprovado.
