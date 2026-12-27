# DBU TX142 — Diagnóstico do ambiente Forge isolado

Data: 2026-12-26
Frente: B — primeiro alfa executável
Setores/funções: Infraestrutura (SANDBOX, TOOLSMITH, DEVOPS), Engenharia (FORGE, CODEX), Administração (JARVIS, ATHENA).

## Escopo
Verificar apenas o ambiente de execução disponível nesta sessão, sem tocar no computador do fundador, na instalação principal, em saves reais ou no projeto oficial.

## Evidência observada
Comandos executados no container isolado:
- `java -version`: OpenJDK 21.0.12.1 (64-bit), compilação 2026-08-18.
- `javac -version`: 21.0.12.1.
- `gradle --version`: comando não encontrado.
- Disco disponível no ambiente: aproximadamente 30 GiB.
- Não foi identificado um workspace de projeto DBU montado nesta sessão.

## Diagnóstico
Bloqueado para compilar o alfa Forge 1.20.1 nesta sessão:
1. O ambiente expõe Java 21, mas Forge/Minecraft 1.20.1 requer JDK 17.
2. Gradle não está instalado globalmente e não há projeto MDK montado para usar o Gradle Wrapper.
3. Portanto, nenhum JAR foi produzido e nenhum teste de inicialização Forge/Minecraft foi realizado.

A documentação oficial do Forge confirma JDK 17 de 64 bits para a linha 1.18–1.20.4 e recomenda Gradle integrado à IDE:
https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
A página oficial de downloads lista Forge 1.20.1 versão 47.4.32 como Latest e Recommended, publicada em 2026-12-18:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

## Retomada exata
- Disponibilizar JDK 17 de 64 bits no ambiente de build e confirmar com `java -version` e `javac -version`.
- Baixar o MDK oficial Forge 1.20.1-47.4.32 e verificar o hash publicado na página oficial.
- Extrair o MDK em diretório novo e isolado; não apontar para a instalação principal nem para saves existentes.
- Usar o Gradle Wrapper incluído no MDK (`./gradlew` ou `gradlew.bat`), sem depender de Gradle global.
- Executar `./gradlew --version`, `./gradlew build` e guardar logs completos.
- Só depois instalar o JAR em instância descartável com Forge correspondente e registrar log de inicialização.

## Próximo responsável e aceite
- TOOLSMITH/SANDBOX: preparar JDK 17 + MDK isolado.
- FORGE/DEVOPS: executar build pelo Wrapper e arquivar logs.
- SENTINEL: validar artefato e inicialização em instância descartável.
- ARGUS: auditar separadamente as evidências.
Aceite: build bem-sucedido, JAR identificado por SHA-256 e inicialização confirmada em instância descartável. Até lá, Gate 2 permanece aberto.

## Limites
Este diagnóstico descreve somente o container desta sessão; não infere a configuração do PC do fundador. Nenhum código foi integrado ao projeto oficial, nenhuma instalação ou save foi alterado e nada foi publicado ou monetizado.
