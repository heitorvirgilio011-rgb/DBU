# TX247 — Sonda de endpoints Maven e correção do diagnóstico

Data: 2027-01-01
Branch: `lab/tx243-forge-bootstrap-20270101`
Commit da sonda: `4070c3b6a97e5cade545a1ca6f3dc67aee1195d8`
Run anterior: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53138916786
Job anterior: `164551982271`

## Escopo desta rodada

Foi adicionada ao workflow experimental uma etapa anterior ao Gradle que consulta por HTTP os POMs exatos de Forge 1.20.1-47.4.32, módulos FML, Mixin 0.8.5 (Maven Central e SpongePowered) e srgutils 0.4.15. A etapa registra o código HTTP e a URL, sem mascarar 404/5xx e sem interromper a coleta dos demais endpoints. A etapa não altera versões nem injeta repositórios especulativos.

## Evidência do run anterior

O log integral do job anterior mostra que o Gradle já consultou:
- Forge Maven: `https://maven.minecraftforge.net/`
- Minecraft Libraries: `https://libraries.minecraft.net/`
- Maven Central: `https://repo.maven.apache.org/maven2/`

O Gradle listou URLs de busca para os artefatos FML no Forge Maven e para Mixin no Forge Maven, Minecraft Libraries e Maven Central. Mesmo assim retornou `Could not find` para os módulos FML, Mixin e srgutils. A etapa de coleta confirmou ausência de `build/libs/*.jar`; o upload falhou porque não havia artefato.

## Correção importante ao TX246

A hipótese de que a ausência de um bloco `repositories {}` em `build.gradle` seja a causa principal **não está demonstrada**. ForgeGradle injeta Forge Maven e Maven Central no ambiente padrão do MDK; a evidência do log confirma que esses repositórios foram efetivamente consultados. Não adicionar um bloco redundante como se fosse uma correção comprovada.

O ponto ainda não resolvido é distinguir entre:
1. POMs/artefatos não publicados ou indisponíveis nas URLs esperadas;
2. resposta HTTP transitória, bloqueio ou falha de rede do runner;
3. metadados/publicação inconsistente entre o artefato Forge e seus módulos transitivos.

## Próximo passo após a sonda

- Se os endpoints retornarem 200 e o Gradle ainda falhar, capturar `--info`/stacktrace e investigar metadados e cache de forma dirigida.
- Se retornarem 404, comparar com o MDK oficial e com a versão efetivamente publicada; não trocar a versão até confirmar o coordenada correto.
- Se retornarem 5xx/000, tratar como indisponibilidade/transporte e repetir sem alterar dependências.
- Só considerar adicionar o repositório SpongePowered se a evidência indicar que Mixin 0.8.5 não está disponível nos repositórios efetivamente usados e se o MDK oficial aplicável o exigir.

## Critérios de aceite

1. A sonda registra status HTTP de todos os seis POMs.
2. O build resolve os módulos Forge e Mixin.
3. `gradle clean build` termina com sucesso.
4. O workflow preserva JAR e SHA-256.
5. Inicialização do servidor descartável permanece teste separado.

## Governança

A alteração está restrita à branch de laboratório. Nenhuma mudança em `main`, saves reais ou legado. Nenhum merge, publicação ou monetização. Sem JAR produzido nesta rodada; Gate 2 permanece aberto até evidência de build e inicialização reais. OMEGA e ARGUS ainda aguardam validação independente.
