# TX155 — Código do mod experimental compartilhado (27/12/2026)

Issue: #38. Branch: `lab/tx155-codigo-mod-20261227`, criada a partir da `main`. Sem merge.

Por decisão do fundador em 27/12/2026, o código do mod passa a ficar neste repositório público. Isso substitui a decisão registrada no relatório da TX153.

## O que está aqui

- `mod/`: projeto Forge completo do `dbuexperimental` 0.0.28-tx153-bootstrap (Minecraft 1.20.1, Forge 47.4.32, Java 17), com 175 arquivos. O código é o mesmo da TX153, sem alterações.
- `mod/src/main/java`: `core` são as regras puras, sem Forge; `forge` é a ligação com o jogo.
- `mod/src/test/java`: seis suítes de regras, que rodam dentro do `build`.
- `mod/README.txt`, `changelog.txt`, `CREDITS.txt` e `LICENSE.txt` vêm do MDK do Forge e não descrevem o mod.

Não estão aqui: o JAR compilado, mundos salvos e arquivos temporários.

## Como compilar

    cd mod
    ./gradlew build
    ./gradlew runGameTestServer

A primeira compilação baixa e prepara o Minecraft e pode levar mais de 10 minutos.

## Verificações desta cópia

| Verificação | Status |
|---|---|
| `build` com as seis suítes de regras (Windows, JDK 17, cache do Gradle já pronto) | PASS |
| GameTests no Forge 47.4.32 | PASS, 60 de 60 |
| Busca por senhas, chaves e dados pessoais | PASS, nada encontrado |
| Compilar sem cache, em Linux ou só com JDK 21 | NOT RUN |
| Abrir o cliente a partir desta cópia | NOT RUN |
| Servidor dedicado e dois jogadores | NOT RUN |

## Limites

- Licença declarada: All Rights Reserved. O código estar público não autoriza reuso por terceiros.
- É protótipo de laboratório. Nenhum Gate foi declarado aprovado.
