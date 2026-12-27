# DBU TX145 — Caminho alternativo de aquisição JDK 17

Data: 2026-12-27
Frente: B — bootstrap Forge 1.20.1 / Java 17.
Setores/funções: Infraestrutura (TOOLSMITH/SANDBOX), Licenciamento (JUSTICE), Administração (JARVIS), Engenharia (FORGE).

## Leitura do último registro
TX144 foi recuperada do GitHub antes desta rodada. Ela confirma que o probe SQLite de reinício foi executado, mas não valida Java/Forge. TX143 registrou Java 21 no executor, sem JDK 17, MDK ou Gradle.

## Descoberta pública desta rodada
A documentação oficial Microsoft Learn lista Microsoft Build of OpenJDK 17.0.21.1-1 LTS para Linux x64 em TAR.GZ, com arquivos SHA-256 e assinatura .sig. A página informa atualização em 2026-11-27 e recomenda verificar SHA-256 dos arquivos compactados.

Recursos oficiais:
- Página de download: https://learn.microsoft.com/en-us/java/openjdk/download
- Arquivo Linux x64: https://aka.ms/download-jdk/microsoft-jdk-17.0.21.1-1-linux-x64.tar.gz
- SHA-256: https://aka.ms/download-jdk/microsoft-jdk-17.0.21.1-1-linux-x64.tar.gz.sha256sum.txt
- Assinatura: https://aka.ms/download-jdk/microsoft-jdk-17.0.21.1-1-linux-x64.tar.gz.sig
- Chave pública para verificar .sig: link público identificado na mesma página Microsoft Learn.

## Verificação local tentada
Executor observado: Debian 13 (trixie), x86_64.
- java -version: OpenJDK 21.0.12.1
- javac -version: 21.0.12.1
- gradle: ausente
- apt-cache policy openjdk-17-jdk: nenhum candidato retornado (índices de pacote não disponíveis neste ambiente).
- Tentativa de baixar o arquivo SHA-256 oficial via curl falhou com erro DNS: Could not resolve host: aka.ms. Repetido com retry; nenhuma transferência concluída.
- Não foi baixado nem executado JDK. Não houve instalação, compilação ou teste Forge.

## Decisão
Microsoft Build of OpenJDK é uma alternativa oficial documentada ao Temurin, com checksum e assinatura disponíveis no mesmo domínio de documentação. Não considerar o artefato autenticado até baixar o arquivo, comparar SHA-256 com o arquivo publicado e verificar a assinatura .sig usando a chave pública obtida da página oficial. O incidente Adoptium não é motivo para inferir comprometimento de outros fornecedores.

## Próximo responsável e critério de aceite
- TOOLSMITH/SANDBOX: repetir aquisição em executor com DNS/rede funcional.
- JUSTICE: verificar checksum e assinatura Microsoft antes da extração.
- FORGE/DEVOPS: obter MDK Forge 1.20.1-47.4.32 e executar ./gradlew --version e ./gradlew build com JAVA_HOME apontando ao JDK 17.
- SENTINEL: registrar resultado e SHA-256 do JAR.
Aceite: JDK 17 autenticado, MDK verificado por hash, Gradle executado e build concluído. Inicialização cliente/servidor permanece como etapa separada.

## Segurança e escopo
Somente laboratório isolado. Não alterar main, projeto oficial, instalação Minecraft principal, DBUltimate legado ou saves reais. Não publicar, monetizar ou integrar sem aprovação estratégica do fundador.