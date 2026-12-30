# TX210 — diagnóstico e experimento OpenAL headless

Data: 2026-12-30 (UTC)
Branch: `lab/tx210-headless-openal-null-20261230`
Base: `2ddc632327d7a54c20064e584c536d72e588d700`

## Evidência da TX209
Run #20 (52761335908) concluiu com falha apenas na etapa de cliente gráfico. O log do job (ID 163302557911) mostra:
- Java Temurin 17.0.21 confirmado no runner e no ambiente Gradle.
- Compilação, verificações, isolamento de diretórios e smoke do servidor Forge concluíram com sucesso.
- O cliente carregou o ResourceManager e aplicou a configuração do mod.
- A inicialização de áudio falhou porque o runner não possui dispositivo ALSA: `Failed to open OpenAL device`.
- O processo foi encerrado pelo limite de tempo (exit 137 após SIGINT/kill-after), não por uma exceção fatal comprovada do mod.
- O teste TX206 incorretamente exigia o marcador de áudio como critério rígido e não diferenciava falta de hardware de falha do cliente.

## Alteração controlada
O workflow usa `ALSOFT_DRIVERS=null` para selecionar o backend nulo do OpenAL Soft em ambiente sem hardware de áudio. A janela foi reduzida para 90s, com TERM e kill-after 10s. O teste exige inicialização do ResourceManager e marcador de som, rejeita assinatura de crash e preserva o log `tx210-client-smoke.log`.

Referência OpenAL Soft: https://github.com/kcat/openal-soft/blob/master/docs/env-vars.txt
O valor de backend nulo é uma hipótese de compatibilidade do runner, ainda não validada pela execução TX210.

## Critérios de aceite
1. CI conclui build, suítes e smoke do servidor.
2. Cliente sob Xvfb inicializa ResourceManager.
3. OpenAL Soft inicia com backend nulo, sem erro de dispositivo.
4. Sem crash fatal; saída por timeout controlado é documentada, não tratada como encerramento gracioso.
5. OMEGA repete regressão e ARGUS audita os logs independentemente.

## Responsáveis funcionais
DEVOPS/FORGE: workflow e execução; PHOENIX: correção caso a hipótese falhe; OMEGA: regressão; ARGUS: auditoria.

## Guardrails
Somente laboratório isolado. Sem merge em main, publicação, monetização, alteração de saves reais ou texturas do fundador. Não declarar cliente jogável nem Gate 2 aprovado até existir evidência de sessão/tela principal e auditoria independente.


## Nota de acionamento CI (11:34 UTC)
- A primeira atualização não disparou execução porque o filtro de branches ainda não incluía TX210.
- O filtro foi corrigido no commit `eca93eb98d90676e0112200a511df653996750cf` para incluir `lab/tx210-headless-openal-null-20261230`.
- Após a correção, a consulta à coleção GitHub Actions por branch/evento ainda retornou `total_count: 0`; não há execução TX210 confirmada neste momento.
- A configuração foi relida e confirma `ALSOFT_DRIVERS=null` e o filtro de branch. A hipótese ainda aguarda uma execução real. Não classificar a tentativa como aprovada.
