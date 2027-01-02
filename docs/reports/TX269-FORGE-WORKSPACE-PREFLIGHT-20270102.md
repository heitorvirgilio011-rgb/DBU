# TX269 — Preflight Forge workspace e correção de rastreabilidade

Data: 2027-01-02
Branch: `lab/tx269-forge-workspace-preflight-20270102`
Base: `lab/tx268-forge-gate2-evidence-20270102`

## Setor e objetivo
- Infraestrutura / SANDBOX + FORGE: verificar se há base de projeto Forge e evidência executável suficiente para iniciar o build.
- Administração / JARVIS + ATHENA: reconciliar evidências antes de avançar o Gate 2.
- Qualidade / SENTINEL + ARGUS: corrigir inconsistências de rastreabilidade e manter separados testes Java, build Forge e inicialização de jogo.

## Evidências consultadas nesta rodada

1. Repositório `heitorvirgilio011-rgb/DBU`, branch `main`, README (blob SHA `9b91dc5b9e10b9f41e97557a08735fbb151086c0`):
   - descreve o repositório como coordenação para Minecraft 1.20.1 / Forge;
   - declara que o código principal do mod ainda não foi importado;
   - alerta que o conteúdo não deve ser considerado JAR testado.
   URL: https://github.com/heitorvirgilio011-rgb/DBU/blob/main/README.md

2. TX268, arquivo `docs/reports/TX268-FORGE-GATE2-EVIDENCE-20270102.md` (blob SHA `5f2ef850d6e7b293c9fdb49418fb6de7ab266e26`):
   - confirma que TX267 executou compilação Java isolada, não Gradle/Forge;
   - não há evidência de MDK resolvido, JAR de mod ou inicialização Minecraft;
   - mantém Gate 2 parcial.
   URL: https://github.com/heitorvirgilio011-rgb/DBU/blob/lab/tx268-forge-gate2-evidence-20270102/docs/reports/TX268-FORGE-GATE2-EVIDENCE-20270102.md

3. GitHub Actions run `53304692604`, job `165078141235`:
   - status completed; conclusion success;
   - passos observados: checkout, setup-java, `Compile isolated module`, `Run state and persistence regressions`;
   - não há passo Gradle/Forge nesse job.
   URL: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/53304692604

4. Fonte oficial Forge consultada em 2027-01-02:
   - Minecraft 1.20.1 — Forge 47.4.32 aparece como Latest e Recommended;
   - MDK listado para a mesma versão;
   - publicação listada em 2026-12-18.
   URL: https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html

5. Documentação oficial MinecraftForge:
   - Minecraft 1.18–1.20.4 requer Java 17.
   URL: https://github.com/MinecraftForge/MinecraftForge

## Correção de rastreabilidade
O relatório TX266 citava job id `165058262781` para o run `53304692604`. A consulta direta dos jobs desse run retornou `165078141235` como job `store-regression`. Para rastrear a execução, prevalece o ID retornado pela consulta direta: `165078141235`. O run concluiu com sucesso.

## Diagnóstico
**BLOCKED — build Forge não executado nesta rodada.**

O GitHub confirma o repositório e os relatórios de laboratório, mas o README de `main` declara que o código principal do mod ainda não foi importado. O histórico TX267 comprova apenas compilação/testes Java isolados. Nesta rodada não foi disponibilizado um workspace executável contendo MDK, Gradle wrapper e fontes de mod, nem foi executado um runner Gradle; portanto não há comando de build Forge, JAR, hash de artefato ou log de inicialização para registrar.

Não é correto declarar falha de compilação: o build Forge está **NOT RUN / BLOCKED**, não FAIL.

## Requisitos objetivos para retomar
1. Disponibilizar um workspace experimental separado de `main`, com MDK oficial 1.20.1-47.4.32 e Gradle wrapper.
2. Confirmar `java -version` e `./gradlew --version` (Java 17).
3. Definir `mod_id`, pacote-base e entrypoint autorais, sem reutilizar código de terceiros.
4. Executar `./gradlew build` no workspace isolado.
5. Registrar log integral, commit testado, caminho e SHA-256 do JAR, se produzido.
6. Em execução separada, inicializar servidor descartável e guardar `logs/latest.log`; build verde não substitui teste de inicialização.

## Critério de aceite
- Build Gradle Forge concluído com sucesso em Java 17;
- JAR experimental presente e hash SHA-256 registrado;
- nenhum merge em `main`;
- teste de inicialização documentado separadamente, sem tocar em mundos/saves reais.

## Próximo responsável
FORGE + SANDBOX, com CODEX revisando coordenadas, mod metadata e contrato do entrypoint. DEVOPS prepara CI somente após o workspace e wrapper existirem. SENTINEL valida build; ARGUS audita origem e isolamento.

## Governança
Nenhum save real foi aberto ou modificado. Nenhum código DMZ/DBC foi copiado. Nenhuma publicação, monetização ou integração oficial ocorreu. Texturas permanecem sob controle exclusivo do fundador.

Status: **preflight documental concluído; Gate 2 continua PARCIAL; build Forge BLOCKED / NOT RUN.**
