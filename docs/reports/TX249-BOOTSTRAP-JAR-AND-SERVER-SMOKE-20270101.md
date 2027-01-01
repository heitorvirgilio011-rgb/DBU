# TX249 — Artefato Forge recuperado e smoke test de servidor

Data: 2027-01-01
Branch: `lab/tx243-forge-bootstrap-20270101`
Commit do workflow de servidor: `45917a9da34cfd991de316dd8c22327aa33e83f7`

## Atualização da evidência TX248

A consulta atualizada ao GitHub Actions confirmou que as execuções TX248 Run #4 e Run #5 terminaram com sucesso. Isso corrige o estado anterior dos relatórios TX248, que registravam as execuções como ainda em andamento.

- Run #4: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53159498732 — success.
- Run #5: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53159510953 — success.
- Job Run #5: `164616651927`.
- Java 17 e Gradle 8.8 configurados.
- Sonda de endpoints Maven completada.
- Gradle build: `BUILD SUCCESSFUL in 20m 22s`.
- Coleta e upload de artefato: success.

## Sonda Maven — Run #5

Respostas registradas no runner:
- Forge POM 1.20.1-47.4.32: HTTP 200.
- FML Core POM: HTTP 200.
- FML Loader POM: HTTP 200.
- Maven Central Mixin 0.8.5: HTTP 404.
- SpongePowered Mixin 0.8.5: HTTP 200.
- Forge Maven JarJarFileSystems 0.3.19 POM: HTTP 200.
- NeoForged JarJarFileSystems 0.3.19 POM: HTTP 200.
- NeoForged JarJarFileSystems 0.3.19 JAR: HTTP 200.
- Forge Maven SRGUtils 0.4.15 POM: HTTP 200.

A hipótese de indisponibilidade global de JarJarFileSystems não se confirmou. O Gradle concluiu o build usando a configuração atual; não foi necessário trocar coordenadas nem adicionar repositório de terceiro.

## Artefato recuperado e inspecionado

Artifact Actions ID: `18409653753`
Artifact name: `tx245-forge-jar-and-evidence`
Run: #5 / `53159510953`
Archive digest: `sha256:7764683ed25d26f9445a621fbee74e801a9413cc460c092034a6a7b564d88cbd`
Expires: 2027-01-08T15:55:09Z

Conteúdo do ZIP:
- `dragon-ball-ultimate-0.1.0-alpha.jar` — 1,548 bytes.
- `SHA256SUMS.txt`.

SHA-256 do JAR:
`a2f380ca53eb20a35c721f160ffc77c0b0a92b2b438daadc1706469cae46241a`

O JAR foi baixado pelo conector GitHub e inspecionado localmente. Contém:
- `META-INF/mods.toml`
- `META-INF/MANIFEST.MF`
- `com/envisiongames/dbu/DragonBallUltimate.class`

O arquivo é apenas um bootstrap mínimo. Não contém gameplay, entidades, menus, HUD, Ki, combate, missões ou sistemas de persistência. Build aprovado não equivale a alfa jogável.

## Teste de servidor descartável

Foi criado o workflow:
`.github/workflows/tx249-forge-server-smoke.yml`

O workflow:
1. Configura JDK 17 e Gradle 8.8.
2. Cria `run/eula.txt` apenas no runner descartável.
3. Executa `gradle --no-daemon runServer` com limite de 240 segundos.
4. Exige a linha de inicialização `Done (` para marcar PASS.
5. Preserva o log como artefato temporário.

Execução: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53166736072

Estado na criação deste relatório: in_progress. Nenhuma conclusão de inicialização de servidor é afirmada ainda.

## Responsáveis funcionais e critérios

- FORGE / DEVOPS: completar o smoke test e preservar log.
- SENTINEL: verificar marcador de servidor pronto e código de saída.
- PHOENIX: corrigir somente falha reproduzida.
- OMEGA: repetir regressão após correção.
- ARGUS: auditoria independente, aguardando evidência.
- CODEX: manter o bootstrap mínimo até o teste de runtime.

Aceite do marco de compilação: build verde, JAR recuperável, conteúdo inspecionado e SHA-256 registrado — atendido.
Aceite do marco de servidor: log contendo marcador `Done (` em instância descartável — pendente.
Aceite do marco cliente: ainda não testado.

## Governança

Somente laboratório isolado. Sem alteração em `main`, sem saves reais, sem instalação principal, sem merge, publicação ou monetização. Sem código copiado de DMZ/DBC. Texturas continuam sob controle exclusivo do fundador.

Gate 2 permanece parcialmente aberto até runtime de servidor e cliente, testes de persistência/reconexão e auditorias independentes.
