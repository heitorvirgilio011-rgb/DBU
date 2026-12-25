# TX116 — Bootstrap Forge: integridade e critérios de retomada

**Data:** 25/12/2026  
**Escopo:** documentação técnica isolada; não é implementação Forge nem aprovação de Gate 2.  
**Branch:** `lab/tx116-bootstrap-integrity-20261225`  
**Base:** `main` (HEAD observado em TX110: `a5d554b5ca18eb7cdc625bcc57b3eeb26d97312b`).

## 1. Estado confirmado antes da rodada

- `STATUS-ATUAL.md` mantém DBU 2.0 como repositório de coordenação/documentação, sem `src/`, `build.gradle`, Gradle Wrapper ou JAR.
- TX113/TX114/TX115 registram Java 21.0.12.1 disponível; JDK 17, Gradle e MDK ausentes no runtime anterior.
- TX114 registrou tentativa de download do MDK com `curl` exit 6: DNS não resolveu `maven.minecraftforge.net`.
- TX115 adicionou um utilitário Python de aquisição segura e quatro testes locais. Os testes usam fixtures; não comprovam download real.
- Nenhum build Forge, JAR, inicialização Minecraft ou teste de servidor foi executado.
- Gate 2 permanece **PENDING**.

## 2. Referência Forge fixada

Página oficial de downloads Minecraft 1.20.1:
https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

Na consulta de 25/12/2026, Forge 1.20.1-47.4.32 aparece como Latest e Recommended, publicado em 18/12/2026.

MDK SHA-1 publicado:
`bddc4cafd9e0d28d504e59a77e2eb092d7516502`

O hash acima é referência esperada publicada pelo Forge; **não** é hash calculado de um arquivo obtido nesta rodada. A aquisição ainda precisa ocorrer e ser verificada localmente.

## 3. Regras de confiança do Gradle Wrapper

Referências oficiais:
- https://docs.gradle.org/current/userguide/gradle_wrapper.html
- https://docs.gradle.org/current/userguide/securing_build_tool.html

Antes de executar qualquer Wrapper recebido:

1. Inspecionar `gradle/wrapper/gradle-wrapper.properties`.
2. Exigir `distributionUrl` HTTPS, host oficial `services.gradle.org`, versão exata e distribuição `-bin.zip`; não aceitar alias flutuante nem URL com redirecionamento inesperado.
3. Exigir `distributionSha256Sum` obtido independentemente da página oficial de checksums do Gradle: https://gradle.org/release-checksums/
4. Conferir o SHA-256 do `gradle-wrapper.jar` contra a publicação oficial do Gradle.
5. Ler `settings.gradle(.kts)`, `build.gradle(.kts)`, `buildSrc/` e plugins/scripts antes de executar tarefas.
6. Se qualquer verificação falhar, não executar o Wrapper desconhecido. Preparar um ambiente descartável e regenerar o Wrapper somente a partir de uma instalação Gradle confiável.

## 4. Sequência operacional de retomada

| Ordem | Responsável funcional | Evidência obrigatória | Aceite |
|---|---|---|---|
| 1 | DEVOPS | `java -version`, `javac -version`, caminhos e checksum do JDK | Runtime e compilador 17 selecionados |
| 2 | FORGE | MDK obtido do endpoint oficial + SHA-1 calculado | Igual ao SHA-1 publicado acima |
| 3 | SANDBOX | Inventário de arquivos extraídos e isolamento do diretório | Nenhuma escrita no legado/instalação principal |
| 4 | CODEX | Revisão de scripts e plugins Gradle | Nenhuma tarefa/plugin inesperado |
| 5 | DEVOPS | Wrapper e distribuição Gradle verificados | URL fixa + checksums válidos |
| 6 | FORGE | Log integral de `./gradlew build` | Exit 0 e JAR não vazio |
| 7 | SENTINEL | Hash do JAR e checklist de inicialização | SHA-256 registrado; teste em instância descartável |
| 8 | OMEGA / ARGUS | Reexecução independente e auditoria | Resultados reproduzidos, divergências registradas |

## 5. Limites de evidência

- Download anunciado/publicado não equivale a arquivo baixado.
- SHA-1 esperado não equivale a verificação do artefato.
- `javac --release 17` executado em JDK 21 não equivale a executar com JVM 17.
- `gradlew build` não equivale a inicializar Minecraft.
- Inicialização de cliente não equivale a teste de servidor dedicado ou multiplayer.
- Nenhum PASS de laboratório Python substitui evidência Forge/Java.

## 6. Segurança e governança

- Usar somente laboratório novo e descartável.
- Não executar arquivos do legado DBUltimate.
- Não copiar código/ativos DMZ ou DBC.
- Não modificar saves, instalações, resource packs ou texturas do fundador.
- Não fazer merge desta branch sem parecer técnico e aprovação estratégica explícita do fundador.
- Nenhuma publicação ou monetização.

## 7. Próxima ação

A retomada técnica depende de um ambiente que disponibilize JDK 17 e conectividade DNS/HTTPS ao endpoint oficial do Forge e aos serviços de distribuição Gradle. Até isso existir, o estado correto é **BLOCKED / NOT RUN**, não PASS.

**Status TX116:** checklist de integridade documentado; aquisição MDK, build Forge, JAR e inicialização Minecraft ainda não executados.
