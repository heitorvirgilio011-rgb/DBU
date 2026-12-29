# TX209 — Verificação independente do artefato Forge e prontidão para smoke test

Data: 2026-12-29
Branch: lab/tx202-wrapper-version-reconciliation-20261229
Escopo: verificar o artefato publicado pela execução TX205 Run 8. Nenhuma alteração em main, nenhum merge, nenhuma publicação e nenhum acesso a saves reais.

## Evidência GitHub
- Workflow: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52576597772
- Run ID: 52576597772
- Commit testado: fa520b3461feca02b6be9c0cf97fc637c039cae8
- Resultado: completed / success
- Job forge-build: success; todas as 9 etapas relevantes concluídas, incluindo upload do artefato.
- Artefato: tx205-forge-build-evidence
- Artifact ID: 18167093513
- Tamanho no GitHub: 1,124,890 bytes
- Digest do artefato ZIP (GitHub): sha256:21dc761493a09e6bf116a2f39fcc9cd987562a13f80c45f0a85dff9afea79d2d
- Expiração informada: 2027-01-05T17:41:38Z

## Inspeção do ZIP baixado
O artefato foi baixado pelo conector GitHub e inspecionado localmente. O ZIP contém seis arquivos:
- tx205-evidence/jar-sha256.txt
- tx205-evidence/tx205-build.log
- tx205-evidence/tx205-gradle-version.log
- tx205-evidence/tx205-java-version.log
- mod/build/libs/dbuexperimental-0.0.28-tx153-bootstrap.jar
- mod/build/libs/dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar

Ambos os JARs passaram em `unzip -t` (sem erros de integridade ZIP). Ambos contêm META-INF/MANIFEST.MF e META-INF/mods.toml, com modId `dbuexperimental`, dependência Forge [47.4.0,) e Minecraft [1.20.1,1.20.2).

## SHA-256 dos binários
- dbuexperimental-0.0.28-tx153-bootstrap.jar
  f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd
- dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar
  f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2

Os valores conferem com tx205-evidence/jar-sha256.txt dentro do ZIP.

## Build e testes
- Ambiente registrado: Eclipse Temurin 17.0.21.1+2.
- Gradle registrado: 9.8.2.
- Build: BUILD SUCCESSFUL in 4m 22s (conforme tx205-build.log).
- Suítes configuradas no build.gradle: CoreSelfTest, CombatSelfTest, FormSelfTest, ProgressionSelfTest, StorySelfTest e CustomizationSelfTest.
- Resultado previamente apresentado na execução: 2.532 verificações automatizadas aprovadas. Isso é evidência de testes automatizados, não teste de inicialização do Minecraft.
- Compilação reporta avisos de APIs depreciadas; não foram tratados como falhas nesta rodada.

## Limite da evidência
A pipeline atual executa `./gradlew --no-daemon clean build --stacktrace` e empacota os JARs. Ela NÃO executa `runClient`, `runServer` nem GameTest em uma instância Minecraft. A inspeção ZIP confirma integridade estrutural do arquivo, não compatibilidade em runtime.

## Próxima tarefa delimitada
SANDBOX + FORGE: preparar e executar smoke test isolado de servidor dedicado Forge 1.20.1/Java 17 com diretório de execução descartável, sem dados de mundo reais. Confirmar:
1. servidor inicia e carrega Forge;
2. mod dbuexperimental é descoberto e listado como carregado;
3. servidor alcança estado pronto para aceitar conexões;
4. encerramento controlado não gera crash nem altera saves reais.

SENTINEL recolhe logs e critérios; OMEGA repete o teste em execução separada; ARGUS audita os logs e o artefato. Somente após isso considerar teste cliente em instância descartável. Se o runner não suportar execução completa, registrar o bloqueio e transferir para uma máquina de teste isolada, sem fingir resultado.

## Critério de aceite
Dois JARs acessíveis e hashes conferidos (atingido); para avanço do Gate 2 ainda falta smoke test real de runtime Forge. Gate 2 permanece PENDENTE.

## Governança
Somente branch experimental. Sem merge em main, publicação, monetização, cópia de código DMZ/DBC ou acesso a saves reais. Texturas continuam sob responsabilidade exclusiva do fundador.


## Atualização da rodada — smoke test automatizado preparado
Após confirmar os dois JARs, a pipeline TX205 foi ampliada na mesma branch isolada para executar um servidor dedicado Forge em diretório efêmero do runner:
- Novo commit do workflow: e609696f5e7b372922d9d2141b26e9f3928812c3
- Run 9: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52586710835
- Run ID: 52586710835
- Estado no momento do registro: queued (não há resultado de runtime ainda).
- A etapa cria apenas mod/run/eula.txt com EULA aceita para o ambiente descartável do CI, executa runServer com limite de 180 segundos e exige os marcadores de servidor pronto e presença de dbuexperimental no log.
- O log do smoke test será incluído no próximo artefato, mesmo em caso de falha.

A execução Run 9 precisa terminar antes de classificar a inicialização como aprovada. Até então, o teste de runtime permanece PENDENTE e Gate 2 continua PENDENTE.
