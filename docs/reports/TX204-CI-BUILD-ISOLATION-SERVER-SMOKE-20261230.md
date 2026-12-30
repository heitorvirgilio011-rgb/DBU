# TX204 — Evidência de build, isolamento e smoke test do servidor (30/12/2026)

## Escopo
Validação da execução real do workflow TX205 na branch laboratorial `lab/tx203-build-pipeline-exitcode-20261230`. Sem merge, sem publicação, sem monetização, sem alteração de saves reais ou instalação principal.

## Execução confirmada
- Repositório: `heitorvirgilio011-rgb/DBU`
- Branch: `lab/tx203-build-pipeline-exitcode-20261230`
- Commit: `0531d7c01e951afec6786d7e7b0b9c96992ed534`
- Workflow run: `52721646892` (#18)
- Job: `forge-build`, ID `163168658459`
- Conclusão: `success`
- Artefato: `tx205-forge-build-evidence`, ID `18228469685`, 1,130,155 bytes
- Digest ZIP: `sha256:5b9b91a5a434878fc769853d4eef3742f6834f7dc1b81e288b70c67dd96a9a9a`
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52721646892

## Evidências extraídas dos logs
1. Java: Temurin 17.0.21.
2. Gradle: 9.8.2.
3. Gradle Wrapper validation: etapa concluída com sucesso.
4. Build: `BUILD SUCCESSFUL`, 13 tarefas executadas.
5. Suítes observadas no trecho final do log:
   - Story: 17 PASS, 0 FAIL.
   - Customization: 1,871 verificações, 0 falhas.
   - O log também registra a conclusão das tarefas `:test`, `:check` e `:build`.
6. Isolamento do cliente em modo `--dry-run`:
   - Diretório A aceito: `mod/build/tx219-client-a`.
   - Diretório B aceito: `mod/build/tx219-client-b`.
   - Caminho sobreposto ao servidor rejeitado com a mensagem esperada.
   - Marcador: `TX219_PATH_GUARD_PASS`.
7. Smoke test de servidor Forge descartável:
   - Marcador de prontidão `Done (` observado.
   - Namespace GameTest `dbuexperimental` observado.
   - Comando de parada enviado.
   - Encerramento gracioso confirmado.
   - Marcador: `SERVER_SMOKE_PASS`.

## JARs produzidos e hashes SHA-256
- `dbuexperimental-0.0.28-tx153-bootstrap-unobfuscated.jar`: `f837dcb4fb22c22c212594dec45ac75369aae66d5cfb6edb4952399be89138c2`
- `dbuexperimental-0.0.28-tx153-bootstrap.jar`: `f60dd867e2e985e9843ef429ce09e6a82c4369ea5e0fdc29630e002c05e7c1dd`

Os JARs foram produzidos no runner GitHub Actions e incluídos no artefato. Esta evidência não significa que o cliente gráfico foi iniciado.

## Limites e bloqueios restantes
- O teste do cliente usa `runClient --dry-run`: valida configuração e separação de caminhos, mas NÃO inicia Minecraft, não comprova renderização, tela principal, HUD ou interação.
- O servidor foi iniciado no runner descartável da CI, não em servidor de produção nem em instalação local do fundador.
- A validação do Wrapper reconhece o arquivo e o build executou com sucesso; a trilha TX202 ainda registra divergência histórica entre Wrapper JAR e distribuição configurada. A execução TX204 confirma que a cadeia atual conseguiu compilar, mas a auditoria formal de alinhamento do wrapper permanece item separado até ser comprovada por checksum oficial específico do Wrapper 9.8.2.
- Não há teste de reconexão de jogador, persistência in-game ou recompensa única nesta execução.

## Próxima tarefa e aceite
Responsáveis funcionais: DEVOPS/SANDBOX/FORGE; CODEX revisa arquitetura; SENTINEL observa; PHOENIX corrige defeitos reproduzíveis; OMEGA repete regressão; ARGUS audita.

Próxima tarefa: preparar um teste gráfico real em runner com display virtual ou ambiente local descartável, usando o JAR experimental gerado. Não confundir a execução de servidor com inicialização do cliente.

Critério de aceite:
1. Iniciar `runClient` sem `--dry-run` em ambiente gráfico descartável.
2. Capturar log completo e evidência de tela principal.
3. Confirmar carregamento do mod DBU.
4. Encerrar cliente sem crash.
5. Repetir inicialização em diretório distinto.
6. Manter saves pessoais e instalação principal intocados.

## Referências públicas consultadas em 30/12/2026
- Forge 1.20.1, versão recomendada 47.4.32 (publicada em 18/12/2026): https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Gradle 9.8.2 release notes: https://docs.gradle.org/9.8.2/release-notes.html
- MinecraftForge — Java exigido para Minecraft 1.18–1.20.4: Java 17: https://github.com/MinecraftForge/MinecraftForge

## Governança
A execução #18 é evidência de laboratório/CI e servidor descartável. Não é teste de cliente gráfico nem aprovação integral do Gate 2. Nenhuma integração ao projeto oficial foi feita.
