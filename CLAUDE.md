# CLAUDE.md — Dragon Ball Ultimate 2.0

Atualizado em 25/12/2026. Leia este arquivo antes de qualquer análise ou alteração.

## Fonte de verdade e identidade do projeto
- Este repositório `heitorvirgilio011-rgb/DBU` é o espaço de coordenação/documentação do **DBU 2.0 autoral**.
- O arquivo **STATUS-ATUAL.md** registra o último estado verificado para sincronização de ferramentas que leem arquivos, mas não issues/comentários.
- A issue **#30** é a fonte oficial vigente de planejamento, gates, decisões estruturais e cronograma: https://github.com/heitorvirgilio011-rgb/DBU/issues/30
- Issues #27 (modelagem/direção visual), #32 (arquitetura), #35 (roadmap), #37 (sprint visual) e demais issues relacionadas complementam #30; em conflito, sinalize a divergência e não escolha silenciosamente.
- Não confundir este projeto com o repositório privado `DBUltimate`, que contém histórico/infraestrutura da linha antiga 1.5.x. Não importar código, assets, branches ou saves da linha antiga para DBU 2.0.

## Objetivo técnico
- Minecraft Java 1.20.1, Forge, Java 17. Validar versões exatas de Forge/Gradle/dependências antes de fixá-las.
- Código, arquitetura, contratos, testes e CI próprios, sem copiar/portar fonte do Dragon Mine Z, DBC ou DBU antigo.
- DMZ é exclusivamente laboratório de estudo separado. Registrar commit, arquivos/linhas, hipótese, método, resultado, licença e limites. Traduzir aprendizados em requisitos/contratos autorais; nunca transplantar código ou assets.
- Preservar saves e legado. Testes destrutivos somente em cópias/mundos descartáveis. Não apagar, sobrescrever ou mesclar histórico.

## Governança
- Fundador: autoridade final sobre escopo, direção artística, aprovação de gates, merges e releases.
- JARVIS: coordenação estratégica, planejamento, riscos e handoffs.
- CODEX: arquitetura técnica, contratos, implementação e integração.
- Especialistas atuam apenas nos domínios definidos nas issues oficiais. EDITH = Ki; ATLAS = combate; ORACLE = raças/atributos/progressão/transformações; SAGA = missões; FRIDAY = UX/HUD/editor; ECHO/ARQUITETUS = apoio técnico de modelagem; VISION = animações/VFX; FORGE = build; SENTINEL = QA; RADAR = pesquisa. Confirmar redistribuições mais recentes nas issues.
- Um comentário ou handoff no GitHub não inicia automaticamente outros chats/agentes. Claude deve registrar suas próprias conclusões e links de evidência no GitHub.

## Estado conhecido em 25/12/2026
- O README de `main` ainda descreve o repositório como coordenação e afirma que o código principal do mod não foi importado. Não há JAR DBU 2.0 comprovado neste repositório.
- A branch main possui documentação mínima; existem branches históricas de especialistas. Não presumir que qualquer branch foi aprovada ou integrada.
- A issue #30 recebeu atualização em 25/12/2026 com estudo DMZ-LAB de combate corpo a corpo: inspeção estática de código no commit DMZ `a49f3856a7b2541e939ac814f1fae9267b95f298`; sem alteração de fonte DBU/DMZ, sem build Forge, sem teste in-game/multiplayer. Hipóteses identificadas continuam não confirmadas.
- Relatórios recentes do ARQUITETUS (R051–R053) são experimentos educacionais isolados; editor Blockbench não localizado no PATH e validação visual/Forge não executada. Modelos de laboratório não são arte final aprovada; fundador é o autor/aprovador artístico e das texturas.
- Não declarar Gate 2 PASS, build funcional, JAR, teste em Minecraft ou integração sem evidência reproduzível e aprovação exigida.

## Regras de trabalho para Claude
1. Antes de agir, leia a issue #30 e consulte os comentários mais recentes; depois confira issues/PRs/branches relevantes ao escopo.
2. Declare repositório, branch, commit-base e arquivos que pretende tocar. Prefira branch isolada e PR pequeno; nunca faça commit direto em main sem autorização explícita.
3. Trabalhe em laboratório isolado para experimentos. Não faça merge, release, migração de save ou alteração destrutiva. Peça aprovação antes de cruzar gates ou ampliar escopo.
4. Não invente resultados. Rotule cada verificação como PASS, FAIL, BLOCKED ou NOT RUN; diferencie análise estática, teste unitário, build, execução em Minecraft, servidor dedicado e multiplayer.
5. Toda proposta técnica deve incluir motivação, contrato/API, dependências, riscos, testes reproduzíveis, rollback e evidência.
6. Backend deve ser autoral e server-authoritative: servidor valida Ki, dano, custos, cooldowns, progressão, recompensas, alvos e estado persistente. Planejar concorrência, segurança de pacotes, migração e save/relog.
7. Não enviar código privado, credenciais, dados pessoais, saves ou assets protegidos a serviços externos. Zero gastos: não contratar planos, créditos ou serviços pagos.
8. Preservar a direção visual aprovada: modelos Minecraft/blocky autorais; menus/HUD inspirados na experiência do DMZ sem copiar; resource pack HD externo e opcional, sob controle do fundador.
9. Ao concluir, publique relatório em issue apropriada com commit/PR, arquivos, testes, logs, limitações e próximo passo. Não alegue comunicação direta com outros chats.

## Primeira ação recomendada
Faça uma auditoria somente leitura do estado atual das issues #30/#32/#35/#37, branches e PRs. Entregue uma matriz de Gate 2 com requisito, evidência disponível, lacuna, teste reproduzível, responsável sugerido e status. Não implemente nem integre até que o fundador aprove o escopo técnico específico.
