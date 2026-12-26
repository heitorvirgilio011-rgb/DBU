# DBU TX132 — Diagnóstico reproduzível do bootstrap Forge

Data: 2026-12-26
Base: lab/tx131-lock-map-retention-audit-20261226
Frente: B — alfa experimental Forge 1.20.1 / Java 17
Escopo desta rodada: verificar a infraestrutura real disponível, consultar a versão oficial do Forge e registrar um diagnóstico objetivo. Nenhum código foi integrado ao projeto oficial.

## Setores e funções
- Administração: JARVIS (coordenação), ATHENA (cobertura).
- Engenharia: CODEX (arquitetura), FORGE (build).
- Infraestrutura: SANDBOX (isolamento), DEVOPS (ferramentas), TOOLSMITH (bootstrap).
- Conformidade: JUSTICE (dependências/licenças).

## Fonte pública consultada
Página oficial de downloads Forge para Minecraft 1.20.1:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

Na consulta de 2026-12-26, a página lista 47.4.32 como Latest e Recommended, publicada em 2026-12-18.
MDK SHA-1 publicado: bddc4cafd9e0d28d504e59a77e2eb092d7516502.

A documentação oficial Forge informa Java 17 para Minecraft 1.18–1.20.4:
https://github.com/MinecraftForge/MinecraftForge

A matriz oficial Gradle informa que Gradle 7.3 ou posterior pode executar com Java 17:
https://docs.gradle.org/current/userguide/compatibility.html

A documentação de toolchains recomenda declarar JavaLanguageVersion.of(17), pois --release sozinho não seleciona o JDK:
https://docs.gradle.org/current/userguide/toolchains.html

## Verificação local executada
Comandos executados nesta rodada:
```sh
java -version
javac -version
gradle --version
git --version
curl -IL --max-time 15 https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.32/forge-1.20.1-47.4.32-mdk.zip
```

Saídas observadas:
```text
openjdk version "21.0.12.1" 2026-08-18
javac 21.0.12.1
bash: gradle: command not found
git version 2.47.3
curl: (6) Could not resolve host: maven.minecraftforge.net
```

## Diagnóstico
- JDK 21 está disponível.
- JDK 17 não foi encontrado nesta sessão.
- Gradle não está instalado no PATH.
- A resolução DNS para maven.minecraftforge.net falhou; o MDK não pôde ser baixado.
- Nenhum projeto Forge foi gerado nesta rodada.
- Nenhum comando de build Forge foi executado.
- Nenhum JAR foi produzido.
- Nenhuma instância Minecraft, cliente, mundo ou servidor foi iniciado.

## Decisão e segurança
Não simular build nem fabricar um JAR placeholder. Não contornar o bloqueio com binários de origem desconhecida. O laboratório Forge continua separado do backend TX82 e do projeto oficial.

## Condições exatas para retomar
1. Disponibilizar JDK 17 (ou ambiente com JDK 17 verificável via java -version e javac -version).
2. Disponibilizar acesso DNS/rede a maven.minecraftforge.net OU fornecer o MDK oficial 1.20.1-47.4.32 obtido de fonte confiável.
3. Extrair MDK em diretório de laboratório isolado, sem apontar para a instalação principal ou saves reais.
4. Executar o Gradle Wrapper fornecido pelo MDK e registrar versão, comando e log completo.
5. Compilar o artefato mod e verificar o JAR gerado por caminho, tamanho e SHA-256.
6. Só depois iniciar uma instância descartável com Forge e registrar latest.log.

## Próximo responsável e critério de aceite
- FORGE/TOOLSMITH: retomar quando JDK 17 e MDK/rede estiverem disponíveis.
- SANDBOX: garantir diretório descartável e isolamento.
- SENTINEL: validar build e inicialização.
- ARGUS: auditar logs e artefato separadamente.

Aceite desta rodada: diagnóstico do ambiente comprovado por comandos reais e bloqueios registrados. Aceite de build/JAR: NÃO ATENDIDO.

## Separação de evidências
- Laboratório Java local: versões e falhas de ferramenta/DNS acima.
- Forge: nenhum build.
- Jogo: nenhum teste.
- Servidor dedicado: nenhum teste.

## Restrições preservadas
Sem merge na main, sem alteração no DBUltimate legado, sem saves reais, sem publicação, sem monetização e sem criação/alteração de texturas.
