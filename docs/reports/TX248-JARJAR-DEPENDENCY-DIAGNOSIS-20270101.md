# TX248 — Diagnóstico da dependência JarJarFileSystems

Data: 2027-01-01
Branch: `lab/tx243-forge-bootstrap-20270101`
Base investigada: TX247 / commit `4070c3b6a97e5cade545a1ca6f3dc67aee1195d8`

## Resultado real da execução TX247

Run: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53152921685
Job: `164595954690`
Conclusão: `failure`.

O probe HTTP foi concluído e mostrou:
- Forge Maven: POM do Forge 1.20.1-47.4.32 = 200.
- Forge Maven: POM de fmlcore 1.20.1-47.4.32 = 200.
- Forge Maven: POM de fmlloader 1.20.1-47.4.32 = 200.
- Maven Central: POM de Mixin 0.8.5 = 404.
- SpongePowered Maven: POM de Mixin 0.8.5 = 200.
- Forge Maven: POM de srgutils 0.4.15 = 200.

A falha efetiva do Gradle, após 7m37s, foi diferente da hipótese inicial:
`Could not find net.minecraftforge:JarJarFileSystems:0.3.19`
O Gradle procurou o .module, .pom e .jar no Forge Maven. A etapa de coleta confirmou que nenhum JAR foi gerado; o upload falhou corretamente por ausência de arquivo.

## Correções/experimentos nesta rodada

1. Acrescentados ao probe os POMs de JarJarFileSystems 0.3.19 no Forge Maven e no Maven NeoForged, além do JAR no Maven NeoForged.
2. Corrigida a formatação do printf da sonda para que cada resposta HTTP seja registrada em linha separada.
3. Não foi adicionado repositório de terceiros à resolução Gradle nesta rodada: primeiro será observada a disponibilidade do artefato no endpoint oficial NeoForged a partir do runner GitHub Actions.
4. Nenhuma versão de Forge ou dependência foi alterada.

Commits:
- `b520afbe512061d7c6189426f90241261b53f363` — ampliação da sonda JarJar.
- `f53d9ae7596912c0c70340a576805c6ae5161c18` — correção de formatação.

## Referências públicas consultadas em 2027-01-01

- Forge 1.20.1 / 47.4.32, MDK e versão recomendada: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- Documentação ForgeGradle de dependências: https://docs.minecraftforge.net/en/fg-6.x/dependencies/
- Índice NeoForged contém JarJarFileSystems 0.3.19 e seus arquivos: https://maven.neoforged.net/releases/net/minecraftforge/JarJarFileSystems/0.3.19/

A listagem pública do Maven NeoForged confirma a existência do artefato nessa versão, mas ainda não comprova que o runner o alcança nem que o Gradle o resolverá com a configuração atual.

## Responsáveis funcionais e aceite

- CODEX: avaliar o repositório de dependências apropriado sem introduzir resolução ambígua.
- FORGE: executar novamente a compilação após confirmação do endpoint.
- DEVOPS: preservar sonda e logs separados.
- JUSTICE: validar procedência/licença do artefato.
- PHOENIX: reproduzir e corrigir a falha com teste anterior à correção.
- SENTINEL: confirmar teste de compilação.
- OMEGA: regressão independente, ainda aguardando.
- ARGUS: auditoria independente, ainda aguardando.

Critério de aceite: resposta HTTP positiva para o artefato na origem escolhida, Gradle resolve JarJarFileSystems sem coordenada substituída, build termina com sucesso, JAR e SHA-256 são preservados. Servidor e cliente continuam sendo validações separadas.

## Governança

Somente branch de laboratório. Sem alteração em main, saves reais ou instalação principal. Sem merge, publicação ou monetização. Sem código copiado de DMZ/DBC. Gate 2 permanece aberto. Nenhum JAR foi produzido nesta rodada.
