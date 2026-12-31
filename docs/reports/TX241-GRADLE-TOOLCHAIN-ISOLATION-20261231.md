# DBU 2.0 — TX241: isolamento experimental da descoberta de toolchains

Data: 31/12/2026  
Frente: B — Forge 1.20.1 / Java 17  
Setores: 02 Engenharia; 09 Infraestrutura; 06 Qualidade (critérios de aceite)  
Estado: experimento submetido; resultado de CI ainda não confirmado.

## 1. Evidência de entrada

Run TX205 #26, attempt 2:
- URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52966063159
- Job: forge-build, ID 164044144811
- SHA testado: c54189952c6112b326ba2ac84d94e0b3ae94dc1c
- Conclusão: failure.
- Java do Gradle: 17.0.21.1.
- Mavenizer: 0.5.21; Forge 1.20.1-47.4.32; mappings official-1.20.1.
- Falha causal registrada: HttpTimeoutException durante mergeMappings / srg2names[official-1.20.1].
- O processo Mavenizer foi iniciado pelo caminho /usr/lib/jvm/temurin-25-jdk-amd64/bin/java, mas o log não prova que essa seleção causou o timeout.
- GameTests, cliente e servidor foram ignorados; manifesto informa ausência de JAR em mod/build/libs.
- Artefato de evidência: tx205-forge-build-evidence, ID 18336089129, SHA-256 1fc55666854af51df9b3f0c027c3ceb67732129342fc62158f486a3d842ee2d2.

## 2. Base técnica

A documentação oficial do Gradle permite desabilitar a descoberta automática de toolchains e indicar caminhos explícitos:
- https://docs.gradle.org/current/userguide/toolchains.html
- https://docs.gradle.org/current/userguide/project_properties.html

O experimento usa:
- -Dorg.gradle.java.installations.auto-detect=false
- -Dorg.gradle.java.installations.paths=$JAVA_HOME

Isso restringe a descoberta de toolchains Gradle ao JDK 17 instalado pelo setup-java. Não altera JAVA_HOME global, não troca a JVM do sistema e não substitui a prova de qual JVM o Mavenizer realmente inicia.

## 3. Alteração delimitada

Branch: lab/tx241-gradle-toolchain-isolation-20261231  
Commit da alteração de workflow: 9a231da7fe4fe895d54eb63101c36f49c1064828

Arquivo alterado:
- .github/workflows/tx205-forge-build.yml

Mudanças:
1. Adicionada a branch TX241 à allowlist do workflow TX205.
2. Adicionado passo de diagnóstico da descoberta de toolchains com JDK 17 explicitamente permitido.
3. Adicionados os mesmos parâmetros ao comando Gradle clean build.
4. Adicionado tx241-java17-toolchain.log ao pacote de evidências.

Nenhum arquivo de gameplay foi alterado. Nenhuma mudança em main, saves reais, instalação principal ou dependências de terceiros.

## 4. Limites e riscos do experimento

- A restrição de toolchain só controla as instalações visíveis ao mecanismo de toolchains do Gradle.
- Se o Mavenizer usar uma seleção própria ou variável externa, o experimento poderá não mudar o subprocesso.
- O timeout de rede em mergeMappings permanece um problema independente possível.
- Não foram adicionados espelhos Maven alternativos nem artefatos sem checksum verificado.
- A execução de CI para o commit TX241 ainda precisa ser consultada; a primeira consulta de runs por SHA/push retornou lista vazia.

## 5. Próximos passos e aceite

Responsáveis funcionais:
- DEVOPS/FORGE: acompanhar a execução e preservar logs.
- CODEX: verificar a resolução efetiva da JVM do Mavenizer.
- SENTINEL: executar GameTests somente após build válido.
- OMEGA: repetir regressões independentemente.
- ARGUS: auditar SHA, logs, JAR e resultados.

Aceite:
1. Confirmar execução de CI vinculada ao commit TX241.
2. Confirmar que a descoberta de toolchains não lista Java 25.
3. Confirmar no log do Mavenizer o executável realmente utilizado.
4. Ultrapassar mergeMappings e concluir build.
5. Produzir JAR e SHA-256.
6. Executar GameTest focal defesaSeguraParteDoFeixe (11 HP esperado) e regressões.
7. Só então iniciar servidor descartável e cliente gráfico.

Até cumprir os itens, TX237 permanece experimental e não validada; Gate 2 permanece aberto.
