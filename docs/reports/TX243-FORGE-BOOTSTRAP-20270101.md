# TX243 — Bootstrap Forge isolado

Data: 2027-01-01  
Setores: Engenharia, Infraestrutura, Licenciamento, Qualidade  
Frente: B — bootstrap executável, sem integração oficial.

## Escopo
Criar a menor estrutura autoral para um mod Forge 1.20.1 com Java 17, em branch experimental isolada. Nenhuma lógica de gameplay, textura, save, integração com main ou publicação.

## Arquivos criados
- settings.gradle
- build.gradle
- gradle.properties
- src/main/java/com/envisiongames/dbu/DragonBallUltimate.java
- src/main/resources/META-INF/mods.toml
- .github/workflows/tx243-forge-bootstrap.yml

## Decisões técnicas
- Minecraft 1.20.1 / Forge 47.4.32.
- Java toolchain 17 e bytecode release 17.
- Gradle 8.8 provisionado pelo workflow; wrapper ainda não foi adicionado.
- Mod ID: dbu.
- Nenhuma dependência ou código de DMZ/DBC.
- A classe de entrada não implementa gameplay.

## Limites da evidência
Os arquivos foram gravados no GitHub. Isso não equivale a compilação local nem a JAR validado. O resultado de build só será aceito após a execução do workflow TX243 e leitura dos logs/artifacts. A inicialização em servidor dedicado continua pendente mesmo se a compilação passar.

## Critérios de aceite
1. Workflow TX243 verde.
2. Build gera JAR e seu SHA-256 é registrado.
3. Servidor descartável inicia com o mod e encerra limpo.
4. Cliente descartável inicia separadamente.
5. SENTINEL executa testes; OMEGA repete regressão; ARGUS audita os artefatos.

## Governança
Branch isolada: lab/tx243-forge-bootstrap-20270101.  
main e saves reais intocados. Nenhum merge, publicação, monetização ou alteração da instalação principal.
