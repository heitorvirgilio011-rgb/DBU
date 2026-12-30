# TX224 — Diagnóstico confirmado do bloqueio Mavenizer/Forge

**Data:** 2026-12-30  
**Setores:** 02 Engenharia / 06 Qualidade / 09 Infraestrutura  
**Frente:** B — desbloqueio do build experimental Forge  
**Branch:** `lab/tx224-mavenizer-timeout-diagnostic-20261230`  
**Base:** `f119a60896ce45d9258e7746a190810052bc42f4`

## Registro anterior consultado

O relatório TX223 apontava falha na etapa 8 do workflow TX205 e ausência de logs completos no artefato. Nesta rodada, o log integral do job foi recuperado diretamente pela integração GitHub Actions.

## Evidência nova

- Run #17: [52703726469](https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52703726469)
- Job: `forge-build`
- Job ID: `163109057922`
- Commit executado: `f119a60896ce45d9258e7746a190810052bc42f4`
- Resultado: `failure`, em 2026-12-30 07:33:56 UTC.

O log mostra:

1. O runner, o Gradle Launcher e o Gradle Daemon usaram Temurin Java 17.0.21.1.
2. O Mavenizer processou `net.minecraftforge:forge:1.20.1-47.4.32`, com cache miss, e falhou na tarefa `mergeMappings`, necessária para `srg2names[official-1.20.1]`.
3. A exceção raiz registrada foi `java.net.http.HttpTimeoutException: request timed out`.
4. O Gradle reportou que o processo filho do Mavenizer foi iniciado com `/usr/lib/jvm/temurin-25-jdk-amd64/bin/java` e terminou com código 1.
5. As etapas TX219 de isolamento de caminhos, inicialização do servidor e cliente gráfico foram ignoradas por dependência da etapa de build.

## Interpretação técnica

Há dois fatos observados: timeout HTTP durante `mergeMappings` e seleção de Java 25 pelo processo filho. O log não prova que Java 25 causou o timeout. Não alterar toolchain, Forge, Gradle ou dependências com base apenas em correlação.

O artefato de 174 bytes da run #17 não continha logs completos. A inspeção do workflow mais recente na branch de trabalho mostra uma coleta `if: always()` com cópia explícita dos logs, mas essa versão não foi a que executou o commit f119. Portanto, não atribuir a coleta atual à run #17.

## Decisão desta rodada

- Recuperado e filtrado o log integral do job.
- Criada branch isolada para este diagnóstico.
- Nenhum código de runtime ou configuração de build foi alterado.
- Não foi disparada nova compilação, para evitar repetição cega de um download/mapeamento que já falhou por timeout.
- Nenhum JAR novo foi produzido; não há teste de jogo ou servidor nesta rodada.

## Próxima tarefa delimitada — TX225

1. Verificar o HEAD atual da branch que contém o workflow TX212 de coleta de evidências e confirmar se o push desse HEAD dispara o workflow TX205.
2. Executar uma única tentativa controlada, mantendo Forge 47.4.32 e Java 17 no launcher/daemon.
3. Garantir que os logs de build sejam anexados mesmo em falha, preservando o exit code original.
4. Capturar separadamente a JVM efetiva do processo Mavenizer, sem presumir que a divergência é a causa.
5. Se houver novo timeout, comparar endpoint, duração e primeira exceção; só então decidir entre retry limitado, ajuste de timeout ou investigação de rede.
6. Se o build passar, validar os três casos de caminho TX219, depois smoke do servidor e, por último, cliente descartável.

**Aceite:** build e suítes verdes; logs completos e JAR com SHA-256; isolamento de cliente aprovado; servidor inicia/carrega o mod/encerra graciosamente. Cliente gráfico e gameplay continuam gates separados.

## Governança e segurança

Branch experimental apenas. Sem merge em `main`, publicação, monetização, gasto, acesso a saves pessoais ou alteração da instalação principal. Nenhum código DMZ/DBC utilizado. Texturas continuam exclusivas do fundador.
