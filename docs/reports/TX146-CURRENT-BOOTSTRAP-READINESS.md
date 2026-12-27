# DBU TX146 — Estado atual do bootstrap e decisão de aquisição

Data: 2026-12-27
Frente: B — bootstrap Forge 1.20.1 / Java 17.
Setores/funções: Infraestrutura (TOOLSMITH/SANDBOX), Engenharia (FORGE/DEVOPS), Licenciamento (JUSTICE), Administração (JARVIS/ATHENA).

## Leitura do último registro
TX145 foi recuperada diretamente do GitHub antes desta rodada. A branch consultada existe e o relatório descreve uma tentativa de download que falhou por DNS. README.md da main foi lido: ele informa que o código principal do mod ainda não foi importado e manda consultar a issue #1 antes de propor alterações. Nenhuma alteração foi feita na main.

## Consulta pública atual — 2026-12-27
- Forge oficial lista 1.20.1-47.4.32 como Latest e Recommended, publicada em 2026-12-18.
- MDK oficial: SHA-1 bddc4cafd9e0d28d504e59a77e2eb092d7516502; MD5 e2374a80e9ecc5c964083f7eddb183f6.
- Microsoft Learn lista Microsoft Build of OpenJDK 17.0.21.1-1 LTS para Linux x64 em TAR.GZ, com SHA-256 e assinatura .sig; a documentação recomenda conferir SHA-256.
- A atualização pública Adoptium disponível nesta consulta diz que a API foi restaurada em 2026-12-25 e que as verificações até então não encontraram adulteração dos binários Temurin; a investigação continua. Isso não dispensa validação de artefato individual.

Fontes:
- https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- https://learn.microsoft.com/pt-br/java/openjdk/download
- https://thehackernews.com/2026/12/leaked-adoptium-key-used-to-sign.html

## Verificação do executor nesta rodada
Executado no ambiente Debian GNU/Linux 13.3, x86_64:
- java -version: OpenJDK 21.0.12.1 (2026-08-18)
- javac -version: 21.0.12.1
- gradle --version: comando ausente
- getent hosts aka.ms learn.microsoft.com files.minecraftforge.net: nenhum endereço retornado
- disco raiz: 32 GB total, aproximadamente 30 GB disponíveis

Conclusão: o executor atual não possui JDK 17 nem Gradle global e não resolve DNS para os hosts consultados. O download/autenticação do JDK e MDK não pôde ser realizado nesta rodada. Não houve build, JAR, inicialização cliente ou teste servidor.

## Decisão e correção de rumo
Não repetir tentativas de download neste mesmo executor enquanto a resolução DNS estiver indisponível. Não instalar pacote ou executar binário não verificado. A alternativa Microsoft OpenJDK 17 é uma distribuição documentada, mas continua pendente de download, comparação SHA-256 e verificação .sig com chave pública obtida da documentação oficial.

## Próxima ação / aceite
1. TOOLSMITH: obter executor com DNS/rede funcional ou corrigir DNS do laboratório.
2. JUSTICE: baixar JDK 17 Microsoft Linux x64, validar SHA-256 e assinatura .sig antes de extrair.
3. FORGE: baixar MDK 47.4.32 e comparar hash oficial.
4. DEVOPS: executar ./gradlew --version e ./gradlew build com JAVA_HOME no JDK 17.
5. SENTINEL: registrar logs completos e SHA-256 do JAR.
6. Testar inicialização cliente e servidor separadamente em instância descartável.

Aceite do bootstrap: JDK 17 autenticado + MDK verificado + Gradle build concluído + JAR com SHA-256. Cliente/servidor exigem evidências próprias.

## Governança e segurança
A contagem do organograma fornecido continua sendo 12 setores e 58 funções (soma das quantidades listadas), apesar da meta de 14 setores e 60 funções. ATHENA deve registrar a divergência e solicitar definição estratégica; não inventar duas funções ou dois setores.
Escopo exclusivamente laboratorial. Não alterar main, não importar código legado, não tocar saves reais, não copiar DMZ/DBC, não publicar nem monetizar. Merge/integracão somente após parecer e aprovação do fundador.
