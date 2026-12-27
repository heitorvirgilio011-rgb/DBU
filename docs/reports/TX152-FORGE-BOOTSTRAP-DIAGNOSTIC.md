# TX152 — Diagnóstico de prontidão do laboratório Forge 1.20.1

Data: 2026-12-27
Frente: B — primeiro alfa executável
Setores/funções: Infraestrutura (SANDBOX, TOOLSMITH, DEVOPS), Engenharia (FORGE, CODEX), Administração (JARVIS).
Status: BLOQUEADO PARA BUILD FORGE; diagnóstico local concluído.
Escopo: somente ambiente descartável desta execução. Nenhuma alteração no projeto oficial, instalação Minecraft do usuário ou saves.

## Evidência observada nesta execução

Comandos executados:
```sh
cat /etc/os-release
java -version
javac -version
gradle --version
mvn -version
df -h .
```

Resultados:
- SO: Debian GNU/Linux 13 (trixie).
- Runtime disponível: OpenJDK 21.0.12.1 (2026-08-18).
- Compilador disponível: javac 21.0.12.1.
- Gradle: comando não encontrado.
- Maven: comando não encontrado.
- Disco do ambiente: overlay de 32 GB, aproximadamente 30 GB livres no momento da verificação.
- Não há checkout do MDK Forge nem instância Minecraft descartável nesta área de trabalho.

## Conclusão técnica

Ainda não é possível executar o build Forge nem testar inicialização de cliente/servidor. A ausência de Gradle e de um JDK 17 real é bloqueio objetivo. O JDK 21 pode compilar código com --release 17, mas isso não substitui o teste no JDK 17 exigido pelo alvo Minecraft 1.20.1.

## Referências públicas verificadas em 2026-12-27

- Forge 1.20.1: build Latest/Recommended 47.4.32, publicado em 2026-12-18:
  https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Documentação oficial Forge 1.20.x: requer JDK 17 e JVM 64-bit; recomenda Eclipse Temurin:
  https://docs.minecraftforge.net/en/1.20.x/gettingstarted/
- Adoptium Temurin JDK 17: versão exibida 17.0.21.1+2, com pacotes Linux x64:
  https://adoptium.net/temurin/releases/?arch=x64&os=linux&package=jdk&version=17
- Forge declara Java 17 para Minecraft 1.18–1.20.4:
  https://github.com/MinecraftForge/MinecraftForge/

## Procedimento de retomada

1. Obter Temurin JDK 17 x64 a partir do portal oficial e verificar checksum publicado antes de usar.
2. Confirmar `java -version` e `javac -version` retornando 17; registrar JAVA_HOME.
3. Obter MDK Forge 1.20.1-47.4.32 da página oficial; registrar hash do arquivo baixado.
4. Criar workspace isolado, sem apontar para diretório .minecraft real e sem copiar saves.
5. Usar o Gradle Wrapper fornecido pelo MDK (`./gradlew`), sem depender de Gradle global.
6. Executar build do MDK; arquivar log completo e SHA-256 do JAR.
7. Instalar/testar somente em instância descartável e confirmar inicialização com logs de cliente; depois repetir em servidor dedicado descartável.

## Critério de aceite da TX152

- Ambiente Java 17 x64 confirmado por versão real.
- MDK oficial 1.20.1-47.4.32 identificado e hash registrado.
- Build via Gradle Wrapper concluído.
- JAR gerado e hash registrado.
- Inicialização em instância descartável confirmada por log.

## Responsáveis funcionais e próximo passo

- TOOLSMITH/DEVOPS: preparar ambiente isolado e registrar ferramentas.
- FORGE: executar build MDK e arquivar saída.
- SENTINEL: validar build e inicialização por logs.
- ARGUS: auditoria independente do isolamento e integridade.
- JARVIS: manter o bloqueio visível e não promover o resultado a Gate 2 aprovado.

## Separação de evidências

- Laboratório Java: diagnóstico de ferramentas acima, observado nesta execução.
- Forge: NÃO executado.
- Cliente Minecraft: NÃO executado.
- Servidor dedicado: NÃO executado.
- Persistência/saves reais: NÃO acessados.
- JAR DBU: NÃO produzido.

Nenhum código foi integrado à branch principal, nenhum PR foi aberto e nada foi publicado ou monetizado.
