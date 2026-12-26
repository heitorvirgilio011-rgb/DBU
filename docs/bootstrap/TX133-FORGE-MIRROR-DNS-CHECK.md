# DBU TX133 — Verificação de espelho MDK e bloqueio de rede

Data: 2026-12-26
Frente: B — bootstrap Forge 1.20.1 / Java 17
Base Git: a5d554b5ca18eb7cdc625bcc57b3eeb26d97312b
Branch: lab/tx133-forge-mirror-dns-check-20261226

## Objetivo delimitado
Encontrar uma distribuição verificável do MDK Forge 1.20.1-47.4.32 e testar se o ambiente desta execução consegue alcançá-la. Não gerar projeto nem declarar build sem o pacote.

## Fonte pública atualizada
A página oficial do Forge lista 1.20.1-47.4.32 como Latest e Recommended, publicada em 2026-12-18:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

SHA-1 MDK publicado pela página oficial:
bddc4cafd9e0d28d504e59a77e2eb092d7516502

O índice do espelho da Universidade de Lanzhou lista o arquivo:
https://mirror.lzu.edu.cn/bmclapi/net/minecraftforge/forge/1.20.1-47.4.32/
Arquivo: forge-1.20.1-47.4.32-mdk.zip
Tamanho listado: 94.7 KiB
Data listada: 2026-12-19 06:41

O espelho é evidência de disponibilidade listada, não uma validação criptográfica independente do conteúdo baixado.

## Verificação local executada
Comando:
```sh
java -version
javac -version
command -v java
command -v javac
command -v gradle
command -v git
python3 --version
curl -I -L --max-time 12 'https://mirror.lzu.edu.cn/bmclapi/net/minecraftforge/forge/1.20.1-47.4.32/forge-1.20.1-47.4.32-mdk.zip'
```

Saída observada:
```text
openjdk version "21.0.12.1" 2026-08-18
javac 21.0.12.1
/usr/bin/java
/usr/bin/javac
/usr/bin/git
Python 3.13.5
curl: (6) Could not resolve host: mirror.lzu.edu.cn
```

Não há JDK 17 nem Gradle disponível no PATH. A resolução DNS do espelho falhou. A tentativa de download via ferramenta de container também falhou.

## Resultado
- Encontrada uma listagem pública que contém o MDK desejado.
- Não foi possível baixar o MDK neste ambiente devido à falha de DNS.
- Não foi possível conferir o SHA-1 do arquivo baixado, pois nenhum arquivo foi recebido.
- Nenhum projeto Forge foi gerado.
- Nenhum build ou teste de inicialização foi executado.
- Nenhum JAR foi produzido.

## Próximo responsável e condição de retomada
FORGE/TOOLSMITH: retomar quando houver conectividade DNS/HTTPS funcional para mirror.lzu.edu.cn ou maven.minecraftforge.net, ou quando o fundador disponibilizar o MDK obtido da página oficial Forge.

Após receber o arquivo:
1. Calcular SHA-1 e comparar com bddc4cafd9e0d28d504e59a77e2eb092d7516502.
2. Extrair em diretório de laboratório isolado.
3. Verificar Gradle Wrapper e sua distribuição.
4. Obter JDK 17 de fonte confiável e confirmar java -version/javac -version.
5. Executar o wrapper, registrar log completo e produzir o JAR.
6. Calcular SHA-256 do JAR.
7. Só então iniciar instância Minecraft descartável e guardar latest.log.

## Separação de evidências
- Laboratório local: Java 21, javac 21, ausência de Gradle e falha DNS comprovados.
- Forge: nenhum build executado.
- Jogo: nenhum cliente/mundo iniciado.
- Servidor: nenhum servidor iniciado.

## Guardrails
Sem alteração em main, sem merge, sem alteração do DBUltimate legado ou saves reais, sem publicação, sem monetização, sem código DMZ/DBC e sem alteração de texturas.
