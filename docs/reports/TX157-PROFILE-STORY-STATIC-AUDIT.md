# TX157 — auditoria estática do código compartilhado e retomada do Gate 2 (27/12/2026)

## Escopo e método
Leitura somente via GitHub API da branch `lab/tx155-codigo-mod-20261227`, commit `a7959ad2189587ff7d22974c796dd044ecc0332f`. Foram examinados o relatório de compartilhamento, build.gradle, ProfileStore, PlayerProfile, PropertyProfileStore, Saga, DbuNet e SagaGameTests. Nenhuma compilação ou execução de Minecraft foi alegada nesta rodada.

## Mudança relevante desde TX156
O código experimental completo agora está disponível publicamente na branch TX155, por decisão registrada pelo fundador em 27/12. A branch contém `mod/` com código Forge, seis suítes de regras e GameTests. O JAR e mundos salvos não estão no repositório. Licença declarada no relatório: All Rights Reserved; não reutilizar fora do DBU.

## Evidências estáticas observadas
- `ProfileStore` separa os dados experimentais na chave NBT `dbu2_experimental_v1`; identifica estados ABSENT/VALID/PROTECTED e bloqueia escrita quando encontra estrutura incompatível ou versão inválida/futura.
- `PlayerProfile.restore` valida raça, limites de TP/Ki/maestria, relógios, coordenadas e coerência entre estágio da missão e flags.
- `PropertyProfileStore` é explicitamente simulador CLI; grava em arquivo temporário e tenta substituição atômica. O adaptador Forge usa NBT.
- `Saga` mantém progresso por UUID em memória durante a sessão e grava progresso/objetivos no NBT do jogador. A lógica paga recompensas ao avançar nós; revisitar escolhas já pagas é tratado no contrato de história.
- `SagaGameTests` inclui cenários de replay de ramo sem pagamento duplicado, retomada do meio da saga após simulação de logout/reentrada, preservação de estado de versão futura e propriedade de chefes por jogador.
- `DbuNet` usa canal com versão explícita, mensagens direcionadas e validação/limitação de pedidos no servidor; isso é leitura estática, não prova de multiplayer.

## Limites e bloqueios
- O executor atual continua com OpenJDK/Javac 21.0.12.1; não há JDK 17 instalado nem Gradle global.
- `git ls-remote` falhou com `Could not resolve host: github.com`; checkout local ausente. O wrapper do projeto não pode ser executado sem obter os arquivos binários/checkout e dependências.
- Build, JAR, GameTests e cliente Forge nesta execução: NOT RUN. Os PASS reportados no TX155 são evidência do computador do fundador, não reprodução independente.
- Servidor dedicado e dois clientes: NOT RUN.
- Não foi feita auditoria de licenças de cada dependência, revisão linha a linha de todas as 175 fontes do mod, nem teste de crash/restart em ambiente real.

## Parecer
A disponibilidade do código remove o bloqueio anterior de “código completo não público”. O bloqueio imediato mudou para ambiente de execução: JDK 17 + checkout/dependências acessíveis. A inspeção estática indica proteções importantes de persistência e testes de saga, mas não permite aprovar Gate 1 ou Gate 2. Gate 2 segue PENDING; o ciclo Saiyajin integrado com menu/HUD, missão/recompensa, persistência/relog e sincronização precisa de evidência reproduzível em Forge.

## Próximos responsáveis e aceite
- SANDBOX/DEVOPS/TOOLSMITH: disponibilizar JDK 17 e checkout completo TX155 no executor, ou habilitar rede/DNS e dependências.
- FORGE: executar `cd mod && ./gradlew build`, anexar stdout/stderr, JAR, tamanho e SHA-256.
- OMEGA: repetir build/testes em ambiente limpo e verificar recuperação após reinício.
- ARGUS: auditar separadamente a evidência e o escopo de testes.
- CODEX/VAULT/SYNAPSE: mapear contratos de perfil, persistência e rede contra o Gate 2.
- Fundador: aprovar qualquer integração posterior; esta branch permanece laboratório.

Critério de aceite da próxima etapa: build independente reproduzível em Java 17, logs completos, artefato identificado por SHA-256 e GameTests reproduzidos; depois smoke test em cliente descartável. Nenhum merge, instalação real, save real, publicação ou monetização.
