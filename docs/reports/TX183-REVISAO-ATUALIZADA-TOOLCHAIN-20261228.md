# TX183 — Revisão atualizada da toolchain e correção da proposta TX182

Data: 2026-12-28
Branch: `lab/tx176-align-wrapper-8.8-20261228`
Escopo: corrigir a recomendação de versão da TX182 com pesquisa pública atual e inspecionar todos os plugins declarados. Nenhum arquivo executável foi alterado nesta rodada.

## 1. Estado lido diretamente do GitHub

Branch de laboratório, arquivos recuperados nesta rodada:
- `mod/build.gradle`: ForgeGradle dinâmico `[7.0,8)`; Renamer dinâmico `1.1.8+`; Java Toolchain 17.
- `mod/settings.gradle`: Foojay Resolver Convention 1.0.0.
- `mod/gradle.properties`: Minecraft 1.20.1; Forge 47.4.32; mappings official.
- `mod/gradle/wrapper/gradle-wrapper.properties`: Gradle 8.8-bin.

Último relatório lido: TX182. Blob SHA do relatório: `35cbb12a22fb3b58122e04f1453f36099434c38f`.

## 2. Correção importante da TX182

TX182 chamou Gradle 9.3.1 de "patch mais recente da linha 9.3". Isso não significa que seja a versão atual mais recente do Gradle. A pesquisa oficial desta rodada encontrou Gradle **9.9.4**, lançado em **10/12/2026**, como release latest/supported em 28/12/2026:
- https://gradle.org/releases/
- https://docs.gradle.org/current/release-notes.html

A matriz oficial atual lista Java 17 como runtime suportado por Gradle 9.9.4:
- https://docs.gradle.org/current/userguide/compatibility.html

O requisito mínimo do ForgeGradle 7 continua sendo Gradle 9.3.0, confirmado pelo código oficial:
- https://github.com/MinecraftForge/ForgeGradle/blob/FG_7.0/runtime-environment-check/src/main/java/net/minecraftforge/gradle/internal/ForgeGradlePluginEntry.java

Portanto:
- 9.3.1 satisfaz o piso, mas não é o Gradle latest.
- 9.9.4 satisfaz o piso e é a versão latest/supported encontrada nesta consulta.
- Nenhuma das duas foi executada contra o projeto DBU nesta rodada; a compatibilidade real do conjunto continua PENDENTE.

## 3. Auditoria dos plugins atualmente declarados

| Plugin | Configuração no DBU | Evidência pública atual | Conclusão |
|---|---|---|---|
| ForgeGradle | `[7.0,8)` | 7.0.42 latest; FG_7 requer Gradle >=9.3.0 | Fixar versão antes do ensaio; resolução atual não foi executada |
| Renamer | `1.1.8+` | Plugin Portal lista 1.2.0 latest, criado 22/11/2026; 1.1.8 disponível | Range dinâmico pode resolver 1.2.0; compatibilidade com FG/Gradle precisa de build |
| Foojay convention | 1.0.0 | Plugin Portal informa Java 17+; documentação do projeto informa Gradle 7.6+ | Requisitos nominais compatíveis com Gradle 9.9.4/JDK17 |
| Java Toolchain | 17 | Gradle 9.9.4 suporta Java 17 como runtime e toolchain | Compatibilidade nominal; JDK17 do executor ainda não comprovado |

Fontes:
- https://files.minecraftforge.net/net/minecraftforge/forgegradle/index.html
- https://plugins.gradle.org/plugin/net.minecraftforge.renamer
- https://plugins.gradle.org/plugin/net.minecraftforge.renamer/1.1.8
- https://plugins.gradle.org/plugin/org.gradle.toolchains.foojay-resolver-convention
- https://github.com/gradle/foojay-toolchains
- https://docs.gradle.org/current/userguide/compatibility.html

## 4. Decisão recomendada para o próximo ensaio

Não atualizar o Wrapper isoladamente nem afirmar compatibilidade por inferência.

Candidato para ensaio isolado:
- JDK 17.
- Gradle 9.9.4 (latest/supported em 28/12/2026).
- ForgeGradle fixado explicitamente em 7.0.42.
- Renamer fixado explicitamente em 1.2.0 (latest) OU manter 1.1.8 para ensaio de menor delta; CODEX/JUSTICE devem escolher e registrar a justificativa.
- Foojay convention 1.0.0, nominalmente compatível.

A seleção acima é uma matriz candidata, não um parecer final. A prova é executar resolução de plugins, configuração Gradle e build em checkout descartável, sem acessar saves reais. Se houver falha, PHOENIX deve capturar o erro reproduzível e abrir teste de falha antes da correção.

## 5. Evidências e limites desta rodada

- Pesquisa pública atual executada em 28/12/2026.
- Último relatório TX182 recuperado e lido diretamente no GitHub.
- `build.gradle`, `settings.gradle`, `gradle.properties` e Wrapper properties recuperados diretamente da branch.
- Issues abertas do repositório consultadas; #38 continua sendo handoff prioritário do alfa experimental.
- Nenhum checkout local, JDK17, Wrapper novo, build, GameTest, cliente Minecraft ou servidor foi executado nesta rodada.
- Nenhum JAR foi produzido.
- Nenhum código executável ou configuração de build foi alterado.
- Nenhuma alteração em main, merge, publicação, monetização ou gastos.

## 6. Próximos responsáveis e aceite

1. CODEX + JUSTICE: escolher versão explícita do Renamer e ForgeGradle; aceite: matriz fechada sem ranges dinâmicos.
2. SANDBOX/DEVOPS: obter executor descartável com JDK17; aceite: `java -version` mostra 17 e checkout isolado.
3. TOOLSMITH: preparar Wrapper Gradle 9.9.4 com Wrapper JAR oficial e SHA-256 da distribuição oficial; aceite: hashes independentes conferidos.
4. FORGE: executar `./gradlew --version`, configuração e `./gradlew clean build`; aceite: resolução e build reproduzíveis.
5. SENTINEL: executar as seis SelfTests e GameTests; aceite: todas passam.
6. OMEGA: regressão independente; aceite: sem regressões.
7. ARGUS: auditoria de logs, JAR e SHA-256; aceite: evidência independente.

Gate 2 permanece **NÃO APROVADO**.

## 7. Governança

A lista fornecida pelo fundador enumera 12 setores e 58 funções, apesar da meta declarada de 14 setores e 60 funções. ATHENA deve reconciliar os dois setores e as duas funções ausentes antes de certificar cobertura.