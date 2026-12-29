# TX193 — Diagnóstico do executor para o alfa Forge (Frente B)

Data: 2026-12-28
Base: `lab/tx155-codigo-mod-20261227`
Branch: `lab/tx193-forge-alfa-executor-diagnostic-20261228`
Escopo: destravar a primeira validação executável do projeto Forge 1.20.1/Java 17 sem alterar código de produto, baseline ou instalação do fundador.

## 1. Seleção da rodada

A Frente B foi priorizada conforme o adendo estratégico de 24/12. Antes de implementar personagem/HUD/combate, a dependência imediata é obter um build reproduzível do checkout completo TX155. Alterar dependências ou começar funcionalidades sem essa prova aumentaria o risco de mascarar falhas de ambiente.

## 2. Evidências verificadas nesta rodada

### Repositório DBU
- Branch de código consultada: `lab/tx155-codigo-mod-20261227`.
- `mod/build.gradle`: Java toolchain 17; Minecraft 1.20.1; Forge configurado por propriedades; ForgeGradle dinâmico `[7.0,8)`; Renamer dinâmico `1.1.8+`.
- `mod/gradle/wrapper/gradle-wrapper.properties`: Wrapper aponta para Gradle 9.8.2.
- O build.gradle conecta seis suites JavaExec ao ciclo `check`: Core, Combat, Customization, Form, Story e Progression.
- Não foi alterado nenhum desses arquivos nesta rodada.

### Fontes públicas consultadas em 28/12/2026
- Forge oficial para Minecraft 1.20.1 lista 47.4.32 como Latest e Recommended, com publicação em 18/12/2026: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- A página oficial do Forge informa Java 17 para Minecraft 1.18–1.20.4: https://github.com/MinecraftForge/MinecraftForge
- A matriz atual do Gradle informa que Java 17 pode executar Gradle 7.3 ou superior e que a versão atual documentada 9.9.4 requer JVM entre 17 e 27: https://docs.gradle.org/current/userguide/compatibility.html

Conclusão de baseline: Forge 47.4.32 + Java 17 continua coerente. Gradle 9.8.2 é mantido para reprodução do projeto TX155; não há evidência de que atualizar para 9.9.4 resolva qualquer falha.

## 3. Diagnóstico concreto do bloqueio

O acesso disponível nesta rodada permite consultar e registrar arquivos/refs GitHub e consultar documentação pública. Não há executor de shell/checkout local, JDK 17 configurado ou acesso a um runner de build nesta sessão. Portanto, não é tecnicamente possível executar `./gradlew`, iniciar cliente Forge ou produzir um JAR aqui.

Estado separado por camada:
- Inspeção de configuração GitHub: PASS.
- Conferência de versões públicas Forge/Java/Gradle: PASS.
- Build do checkout TX155 nesta rodada: NOT RUN — executor indisponível.
- Inicialização de cliente/servidor: NOT RUN.
- JAR e SHA-256: NÃO PRODUZIDOS.
- Teste em jogo ou servidor: NÃO EXECUTADO.

Isto não é uma falha de compilação do DBU; é ausência do executor necessário para determinar se compila.

## 4. Procedimento exato para o executor local descartável

No checkout da branch `lab/tx155-codigo-mod-20261227`, dentro de `mod/`:

```bash
java -version
./gradlew --version
./gradlew clean build --no-daemon --stacktrace
```

No Windows, usar `gradlew.bat` no lugar de `./gradlew`.

Aceite mínimo:
1. Java reporta JDK 17.
2. Gradle Wrapper reporta 9.8.2.
3. `clean build` termina com código de saída 0.
4. As seis suites ligadas a `check` aparecem como executadas e PASS.
5. O JAR é listado com tamanho e SHA-256.
6. Repetir em checkout limpo, sem depender de cache anterior.

Só depois: iniciar cliente Forge e servidor descartáveis, com diretórios de jogo/saves temporários; registrar logs integrais. Não apontar o ambiente para saves reais.

## 5. Próximo responsável e critério de aceite

- SANDBOX/DEVOPS: disponibilizar runner gratuito ou checkout local com JDK 17 e rede para Maven/Gradle/Minecraft.
- FORGE: executar os comandos acima e anexar log + exit code + versões resolvidas + SHA-256.
- SENTINEL: conferir suites e logs.
- OMEGA: repetir regressão independentemente.
- ARGUS: auditar origem do JAR, hash, ausência de acesso a saves reais e reprodutibilidade.
- CODEX: revisar somente após evidência do build.

Critério de saída desta dependência: build independente PASS, suites PASS e artefato com hash verificável. Até lá, não iniciar integração de novas funcionalidades ao projeto oficial; o trabalho experimental pode continuar em branch isolada.

## 6. Proteções

Branch isolada criada a partir de TX155. Nenhuma alteração em `main`, nenhum merge/PR, nenhum save real, instalação principal ou servidor real acessado. Nenhum código/asset de DMZ/DBC usado. Nenhuma textura criada ou alterada. Sem publicação, monetização ou gastos.

## Estado

**Frente B: BLOQUEADA POR AUSÊNCIA DE EXECUTOR, NÃO POR ERRO DE COMPILAÇÃO COMPROVADO.**
**Gate 2: PENDENTE.**
