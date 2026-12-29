# TX194 — Contrato de reprodutibilidade do build (Frente B)

Data: 2026-12-29
Base: `8d2647a344ea3990f43237fc1840bb68c0b407fe` (TX193)
Branch: `lab/tx194-build-reproducibility-contract-20261229`
Setores: Engenharia / Infraestrutura / Licenciamento / Qualidade
Escopo: identificar e registrar risco verificável de resolução variável de plugins, sem alterar o build de produto.

## 1. Evidência nova obtida

Foi feita leitura direta de `mod/build.gradle` na branch `lab/tx155-codigo-mod-20261227`. O arquivo contém:

```groovy
id 'net.minecraftforge.gradle' version '[7.0,8)'
id 'net.minecraftforge.renamer' version '1.1.8+'
```

A leitura confirma dois seletores de versão dinâmicos:
- ForgeGradle: qualquer versão no intervalo `[7.0,8)`.
- Renamer: versão `1.1.8` ou superior.

Isto não prova incompatibilidade nem falha de compilação. Porém, uma nova resolução em outro dia pode escolher versões diferentes sem alteração do commit do DBU. Portanto, o build ainda não tem reprodutibilidade completa de plugins demonstrada.

Também foi relido `mod/gradle/wrapper/gradle-wrapper.properties`: Wrapper fixado em Gradle 9.8.2. O alvo Java 17 permanece coerente com Minecraft 1.20.1/Forge 47.4.32.

## 2. Decisão técnica

Não substituir os seletores dinâmicos às cegas: ainda não há log de uma compilação bem-sucedida que revele quais versões foram efetivamente resolvidas e testadas.

A correção deve seguir esta ordem:
1. Obter primeiro um build limpo com JDK 17.
2. Registrar no log as versões efetivamente resolvidas de ForgeGradle e Renamer.
3. Repetir o build em checkout limpo.
4. Só então propor pinagem exata das duas versões, em branch experimental separada.
5. Repetir as seis suítes `check` e o build após pinagem.
6. Solicitar parecer CODEX e auditoria independente ARGUS antes de qualquer proposta estratégica ao fundador.

## 3. Contrato mínimo de build reproduzível

Um build só poderá ser chamado reproduzível quando houver:
- commit de origem e branch registrados;
- JDK 17 identificado;
- Wrapper Gradle 9.8.2 identificado;
- Minecraft 1.20.1 e Forge 47.4.32 confirmados;
- versões exatas dos plugins registradas e fixadas;
- dependências externas resolvidas identificáveis;
- `clean build` com exit code 0;
- seis suítes JavaExec conectadas a `check` executadas com sucesso;
- JAR com tamanho e SHA-256;
- repetição em checkout limpo com resultado equivalente.

## 4. Separação de evidências

- GitHub: leitura dos arquivos de build concluída.
- Fontes públicas: Forge 1.20.1-47.4.32 aparece como Latest e Recommended; Forge informa Java 17 para Minecraft 1.18–1.20.4.
- Gradle: documentação oficial confirma Java 17 como runtime suportado para Gradle 9.x.
- Shell/Gradle: NOT RUN nesta rodada; executor de compilação não está disponível nesta sessão.
- Forge cliente/servidor: NOT RUN.
- JAR/hash: não produzidos.
- Testes reais: não executados.

## 5. Responsáveis e aceite

- SANDBOX/DEVOPS: conseguir executor gratuito e isolado com JDK 17 e acesso a repositórios Maven/Gradle.
- FORGE: executar build e coletar versões efetivamente resolvidas.
- CODEX: decidir pinagem exata após evidência de build.
- JUSTICE/COPYRIGHT: conferir licenças e procedência das dependências antes de empacotar.
- SENTINEL: conferir seis suítes e logs.
- OMEGA: repetir regressão independentemente.
- ARGUS: auditar proveniência do artefato, hash e reprodutibilidade.
- Fundador: aprovar qualquer mudança estratégica ou integração oficial.

Critério de aceite: build repetível com plugins fixados, seis suítes PASS, JAR/hash verificáveis e auditoria independente.

## 6. Proteções

Branch isolada criada a partir de TX193. Nenhum arquivo de produto alterado; nenhum workflow foi criado ou acionado; nenhum runner pago foi solicitado; nenhuma alteração em main, nenhum merge/PR, nenhum save real, instalação principal ou servidor real acessado. Sem código/asset de DMZ/DBC. Sem texturas criadas/alteradas, publicação ou monetização.

## Estado

**TX194: contrato de reprodutibilidade documentado e risco confirmado por inspeção estática.**
**Build: NOT RUN — executor ausente.**
**Gate 2: PENDENTE.**
