# TX213 — Validação concluída da cadeia Forge e smoke tests isolados

Data: 2026-12-30
Repositório: heitorvirgilio011-rgb/DBU
Branch: lab/tx212-ci-evidence-recovery-20261230
Commit testado: ca2a33861fb4b4fbb9ea27d71a016fb7129d4f6d
Workflow run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52793348639
Run ID: 52793348639
Job ID: 163412019456
Artifact: tx205-forge-build-evidence (ID 18259123359)
Artifact SHA-256: d36b5458f7a7ebe18b4e04217db98a153daabe54175a4e90f28230173785acdf

## Resultado
Run #22: SUCCESS. Todas as etapas reportadas pelo job concluíram.

## Evidências do job
- JDK Temurin 17.0.21+2 selecionado pelo setup-java.
- Gradle Wrapper validado; Gradle 9.8.2 iniciado com launcher e daemon JVM 17.
- Diagnóstico TX221 confirmou JAVA_HOME apontando para JDK 17 e java resolvendo para /usr/lib/jvm/temurin-17-jdk-amd64/bin/java.
- ForgeGradle/Minecraft Mavenizer 0.5.21 concluiu a resolução dos artefatos oficiais Minecraft 1.20.1 / Forge 47.4.32; não se repetiu a falha de download de installertools vista na Run #21.
- Compilação: BUILD SUCCESSFUL in 3m 9s.
- Tarefas de verificação subsequentes concluíram com BUILD SUCCESSFUL.
- Teste de isolamento TX219: dois diretórios de cliente distintos aceitos; caminho sobreposto ao servidor rejeitado (TX219_PATH_GUARD_PASS).
- Servidor dedicado Forge descartável: chegou a Done, registrou namespace GameTest dbuexperimental, recebeu comando stop e encerrou normalmente (SERVER_SMOKE_PASS).
- Cliente Forge em Xvfb: permaneceu em observação limitada até timeout esperado de 90 s; log confirmou inicialização do ResourceManager e engine de som com ALSOFT_DRIVERS=null (TX210_CLIENT_SMOKE_PASS).
- Coleta TX212: manifest e logs foram gerados; artifact final 1,161,759 bytes, 14 arquivos, SHA-256 informado acima.

## Interpretação e limites
A Run #22 comprova build do laboratório, inicialização/encerramento de servidor dedicado e inicialização limitada do cliente até ResourceManager + Sound engine. Não comprova sessão jogável completa, interação com menus, gameplay, missão Saiyajin, persistência/reconexão, multiplayer entre clientes ou teste no PC do fundador.
O timeout de 90 s no cliente é o limite de observação intencional; o smoke test passou porque os marcadores exigidos foram encontrados e não houve assinatura fatal.
A hipótese anterior de Java 25 como causa raiz não foi demonstrada. O diagnóstico desta execução mostra Gradle e JAVA_HOME em Java 17; a etapa atual não registra a falha anterior. Não alterar toolchain ou dependências sem nova reprodução.
O artifact foi criado como evidência de CI. A retenção configurada é de 7 dias; baixar enquanto disponível. Não é publicação do mod.

## Próxima rodada — Frente B
1. DEVOPS/OMEGA: baixar e inspecionar o ZIP do artifact, confirmar manifest, SHA-256 do JAR, nome/tamanho e correspondência do JAR com o build.
2. ARGUS: auditoria independente do workflow, branch e isolamento; não reutilizar a própria conclusão do job como auditoria independente.
3. CODEX/NEXUS: inspecionar escopo real do código experimental e selecionar o primeiro incremento mínimo de personagem Saiyajin somente após inventário de módulos e contratos.
4. SENTINEL: definir testes para atributos, HUD, Ki, missão/recompensa idempotente e reconexão; ainda NOT RUN.
5. Manter Gate 2 aberto até auditoria independente e contrato de persistência/recompensa/reconexão validado.

## Registro administrativo
A lista fornecida no plano soma 58 funções distribuídas em 12 setores, embora o cabeçalho solicite 60 funções em 14 setores. Não inventar as duas funções ou dois setores ausentes; ATHENA/STRATEGOS devem reconciliar o cadastro.

## Guardrails
Branch de laboratório apenas. Nenhum merge oficial, publicação, monetização, alteração de instalação principal, save real ou textura do fundador.
