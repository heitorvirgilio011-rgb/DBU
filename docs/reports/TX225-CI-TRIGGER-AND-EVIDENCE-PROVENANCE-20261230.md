# TX225 — Proveniência do workflow e da evidência CI

**Data:** 2026-12-30  
**Setores:** 02 Engenharia / 06 Qualidade / 09 Infraestrutura  
**Frente:** B — desbloqueio do build experimental Forge  
**Branch:** `lab/tx225-ci-trigger-and-evidence-provenance-20261230`  
**Base:** TX224, diagnóstico do Mavenizer

## Registro anterior consultado

Relatório TX224 e commit `0ee57a31e898a555b77866cc0271eb84cc4c548a`, além do run #17 do workflow TX205.

## Evidência confirmada nesta rodada

- Run #17: https://github.com/heitorvirgilio011-rgb/DBU/actions/runs/52703726469
- Job `forge-build`, ID `163109057922`, terminou `failure`.
- O run #17 foi executado no branch `lab/tx202-wrapper-version-reconciliation-20261229`, commit `f119a60896ce45d9258e7746a190810052bc42f4`.
- O artefato `tx205-forge-build-evidence` tem somente 174 bytes; o manifesto de upload confirma que não havia os logs completos esperados.
- O workflow `.github/workflows/tx205-forge-build.yml` recuperado do branch `lab/tx212-ci-evidence-recovery-20261230` já contém coleta `if: always()`, inclui `tx221-java-resolution.log` e lista explicitamente os arquivos esperados.
- O workflow TX205 declara gatilho `push` para o branch TX212 quando `mod/**` ou o próprio workflow muda. O run #17 não executou essa revisão do workflow: foi executado no branch TX202.
- O commit TX224 não gerou run TX205 em evento `push`; o branch TX224 não consta na lista de branches do gatilho.
- O log do job confirma `HttpTimeoutException` em `mergeMappings`; também registra Mavenizer iniciado com Java 25 enquanto launcher/daemon usaram Java 17. O log não prova causalidade entre JVM 25 e timeout.

## Limites e interpretação

A existência do workflow melhorado na branch TX212 não comprova que ele já foi executado. O artefato de 174 bytes pertence ao run TX202 e não pode ser usado como evidência da qualidade da coleta na branch TX212.

Não foi disparado novo workflow nesta rodada: a integração GitHub disponível permite consultar runs e reexecutar jobs, mas não expõe dispatch manual. Também não foi criado commit artificial em `mod/**` ou no workflow para consumir minutos de CI sem confirmação de orçamento. Nenhum código de runtime, configuração de build, save ou instalação foi alterado.

## Próxima tarefa delimitada — TX226

1. Obter confirmação do fundador/orçamento disponível para uma execução controlada de CI, ou usar o próximo push legítimo já previsto na branch TX212.
2. Verificar o SHA exato do HEAD TX212 e confirmar que o workflow TX205 presente nele é a versão com coleta `if: always()`.
3. Executar uma única tentativa controlada no branch TX212, sem alterar Forge 47.4.32 nem o Java 17 principal.
4. Conferir o artefato: manifesto, logs de build e resolução de JVM devem estar presentes mesmo em falha.
5. Se houver novo timeout, comparar duração, endpoint e processo Mavenizer; não atribuir causalidade à JVM 25 sem experimento isolado.

**Aceite:** run associado ao HEAD TX212, artefato com logs completos e manifesto íntegro; se o build passar, JAR com SHA-256 e etapas de servidor/cliente descartável executadas. Cliente gráfico e gameplay permanecem gates separados.

## Governança

Branch experimental apenas. Sem merge em `main`, publicação, monetização, gastos, alteração de saves reais ou instalação principal. Nenhum código DMZ/DBC utilizado. Texturas continuam exclusivas do fundador.
