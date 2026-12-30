# TX223 — Triagem da falha da CI após TX222

**Data:** 30/12/2026  
**Setores:** Engenharia / Infraestrutura / Qualidade  
**Responsáveis funcionais:** JARVIS (integração), FORGE (compilação), DEVOPS (CI), SENTINEL (testes), PHOENIX (correção), ARGUS (auditoria).  
**Branch:** `lab/tx202-wrapper-version-reconciliation-20261229`  
**HEAD de entrada:** `6dce051f006ec05fa1a47c494a6b9decb30a877b`

## Resultado verificado

A execução TX222 / Run #17 terminou em **failure**, não em sucesso:

- Run ID: `52703726469`
- Commit testado: `f119a60896ce45d9258e7746a190810052bc42f4`
- Job: `forge-build`, ID `163109057922`
- Início: 2026-12-30 07:32:02 UTC
- Fim: 2026-12-30 07:34:00 UTC
- Passaram: setup, checkout, JDK 17, validação do wrapper, checksum/URL do Gradle 9.8.2 e coleta de diagnóstico Java.
- Falhou: etapa 8, **Compile and run all configured verification suites**.
- Foram ignoradas por consequência: etapa 9 (validação TX218/TX219 do isolamento do cliente) e etapa 10 (inicialização do servidor Forge descartável).
- A etapa de checksum terminou em failure; upload do artefato terminou em success.

## Evidência de artefato e lacuna

O artefato `tx205-forge-build-evidence`, ID `18221510897`, foi baixado e inspecionado. O ZIP contém apenas `tx205-evidence/jar-sha256.txt`, com zero bytes. Não contém logs de build, log do servidor nem JARs.

Digest publicado pela API de artefatos: `sha256:280e207d3cbd1bd8a3b8d21c92a79841379ee9671d4f724b68ae44597d19e262`.

Assim, a API de execução confirma a etapa que falhou, mas o artefato não contém a saída necessária para identificar a primeira mensagem de erro. Não se atribui a falha ao ajuste de caminho TX222 nem a Java/Forge sem o log da etapa 8.

## Decisão técnica desta rodada

**Não aplicar outra alteração em `mod/build.gradle` e não repetir cegamente a compilação.** A correção TX222 ainda não foi validada; os testes de caminhos e o servidor nem chegaram a executar.

## Retomada — TX224

1. Obter o log completo da etapa 8 no GitHub Actions (Run #17 / job 163109057922), preservando a primeira exceção e o stack trace.
2. Corrigir a coleta de evidências em workflow separado, garantindo que logs já existentes sejam copiados mesmo quando `clean build` falhar; não mascarar o código de saída original.
3. Só depois da causa identificada, executar novamente build e suítes.
4. Se build passar, executar os três casos de caminho (dois caminhos isolados distintos e um caminho sobreposto rejeitado).
5. Em seguida, iniciar e encerrar o servidor Forge descartável e verificar carregamento do mod e encerramento gracioso.
6. Manter cliente gráfico e teste em jogo como pendentes até haver evidência própria.

## Critérios de aceite

- Log de build completo anexado ao artefato, inclusive em caso de falha.
- Build e suítes aprovados.
- Dois caminhos de cliente relativos resolvidos sob `mod/build/`, sem colisão.
- Caminho sob `mod/run/` rejeitado.
- Servidor descartável inicia, carrega o namespace do mod e encerra sem crash.
- Nenhum save pessoal ou instalação principal utilizado.

## Escopo e segurança

Somente registro de diagnóstico na branch experimental. Sem alteração de código nesta rodada, sem merge em `main`, publicação, monetização, cópia de código DMZ/DBC ou acesso a saves reais. Nenhuma textura foi criada ou modificada.
