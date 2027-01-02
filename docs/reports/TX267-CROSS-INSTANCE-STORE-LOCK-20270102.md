# TX267 — Concorrência entre instâncias do armazenamento de personagem

Data: 2027-01-02
Branch: `lab/tx267-cross-instance-store-lock-20270102`
Base: TX266 atomic character store

## Setor e objetivo
- Engenharia / VAULT: fechar a condição de corrida entre instâncias distintas do store.
- Qualidade / SENTINEL: adicionar regressão concorrente reproduzível.
- Correção / PHOENIX: corrigir a falha estrutural identificada no TX266.
- CODEX: manter o formato de snapshot e o contrato de revisão existentes.

## Problema encontrado
TX266 sincronizava os métodos com `synchronized` por instância Java. Duas instâncias de `CharacterStateFileStore` apontando para o mesmo caminho possuíam monitores diferentes. A sequência read-check-write poderia, portanto, aceitar duas gravações concorrentes baseadas na mesma revisão.

## Alteração
- Adicionado bloqueio JVM por faixas de `ReentrantLock` indexadas pelo caminho normalizado.
- Adicionado sidecar `.lock` com `FileChannel.lock()` para serializar processos distintos que respeitem o mesmo protocolo.
- Leitura e gravação usam o mesmo bloqueio exclusivo.
- A verificação de revisão e a substituição atômica ocorrem dentro da seção crítica.
- Mantido o requisito de `ATOMIC_MOVE`; sem fallback não atômico.
- Snapshot binário, checksum e esquema não foram alterados.

## Regressão adicionada
Dois objetos store independentes tentam gravar a revisão 1 a partir da revisão 0, sincronizados por barreira. Critério: exatamente um commit aceito, um conflito de revisão e estado final na revisão 1.

## Limites
- O bloqueio entre processos depende de sistema de arquivos que implemente corretamente locks consultivos; não é coordenação distribuída para NFS/armazenamento remoto.
- O sidecar lock deve permanecer no diretório; não remover enquanto o servidor estiver ativo.
- Não resolve corrupção de dispositivo, durabilidade do diretório após falha física, backup ou migração.
- Ainda não é integração Forge nem persistência de produção.
- A regressão concorrente só será considerada aprovada após CI TX267 verde.

## Evidências
- TX266 anterior: run 53298348021, success.
- TX267: commits de implementação e teste registrados nesta branch.
- CI TX267: disparado por push; resultado será consultado separadamente.

## Próximo responsável e aceite
- OMEGA: repetir a regressão em execução independente.
- ARGUS: revisar isolamento, lock sidecar e limites de filesystem.
- CODEX/VAULT: aprovar desenho antes de qualquer integração Forge.
- Aceite: CI verde com marcador `TX267_LOCKED_STORE_TEST=PASS`, exatamente um escritor aceito e um conflito.

Status: **implementação commitada; validação CI e auditorias independentes pendentes**.
