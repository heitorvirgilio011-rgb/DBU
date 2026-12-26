# DBU TX123 — Auditoria independente local da proteção de identidade

Data: 2026-12-26 (America/Sao_Paulo)

## Escopo
Rodada limitada a reproduzir a regressão TX122 a partir do pacote TX120 já materializado, comparar o comportamento anterior e posterior à guarda de UUID e registrar lacunas encontradas no repositório. Sem Forge, sem integração oficial e sem acesso a saves reais.

## Evidência executada
Ambiente: OpenJDK/Javac 21.0.12.1, compilação com `javac --release 17 -Xlint:all`.
Bytecode verificado com `javap -verbose`: major version 61 (Java 17).

1. Compilação e execução do conjunto TX120 original: 8/8 PASS.
2. Teste adversarial novo (UUID A já salvo; tentativa de gravar UUID B no mesmo caminho):
   - Antes da guarda: teste RED, falha por sobrescrita de identidade reproduzida.
   - Após aplicar a guarda TX122 exatamente antes da criação de temporários: teste GREEN; UUID divergente rejeitado e perfil A preservado.
3. Regressão após a correção: 8/8 PASS.
4. Teste adversarial após a correção: 1/1 PASS.

## Limites de independência
A reprodução foi feita por uma única execução local do assistente usando o pacote TX120 disponível e uma cópia de trabalho. Isto é uma verificação separada do log TX122, não uma auditoria por outro agente humano/instância independente. O checkout remoto limpo não foi clonado; não se afirma build de checkout remoto. O teste novo e os logs estão versionados nesta branch para revisão externa.

## Lacunas encontradas no GitHub
O relatório TX122 afirma que `lab/tx122-identity-guard-20261226/tests.log` existe, mas a consulta ao caminho retornou 404. A fonte TX122 e o relatório foram recuperados; o log citado não foi localizado. TX123 registra seus próprios logs para evitar depender dessa referência ausente.

## Revisão estática adicional
- A proteção de UUID está antes da criação do arquivo temporário, como esperado.
- O módulo continua sem lock de escritor/processo; duas gravações concorrentes ainda podem intercalar leitura, backup e substituição.
- Não foi executado teste concorrente nem injeção de falha do filesystem nesta rodada.
- O decodificador converte bytes UTF-8 com o construtor String padrão, que substitui sequências malformadas; a validação estrita de UTF-8 é uma melhoria candidata, não um defeito confirmado no fluxo normal.
- Nenhum teste JVM 17 real, Forge, cliente, servidor ou multiplayer.

## Critério de aceite desta rodada
Aceito para a regressão específica de UUID no laboratório: tentativa com UUID diferente falha sem alterar o perfil original; conjunto TX120 permanece verde. Não é aprovação do backend para saves reais.

## Próximos responsáveis funcionais
- VAULT/CODEX: especificar serialização de escritores por perfil (lock JVM + estratégia interprocesso) e validação estrita UTF-8.
- OMEGA: repetir os testes a partir de checkout remoto limpo.
- ARGUS: revisar os arquivos e logs TX123; independência externa continua pendente.
- DEVOPS/FORGE: desbloquear JDK 17 e MDK Forge oficial.
- ATHENA: reconciliar organograma; a lista atual soma 58 funções em 12 setores, não 60 em 14.

## Decisão
TX123 confirma localmente a correção de identidade e preservação da regressão anterior. TX122 permanece aguardando auditoria externa. Gate 2 continua PENDING. Nenhuma alteração em main, saves reais ou instalação principal.
