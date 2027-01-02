# TX264 — Contrato de estado Saiyajin v1

Data: 2027-01-02  
Setores: Engenharia, Game Design, Qualidade, Infraestrutura e Administração  
Frente: A (contratos/backend), mantendo o resultado TX263 da Frente B como dependência de runtime.

## Registro anterior consultado

Foi lido `docs/reports/TX263-TX261-RUNTIME-VALIDATION-20270102.md` e o workflow `.github/workflows/tx262-tx261-server-smoke.yml` na branch `lab/tx262-tx261-server-smoke-20270102`.

TX263 reporta smoke PASS em servidor Forge dedicado, com bootstrap carregado, servidor READY e encerramento limpo. Isso não cobre cliente, gameplay nem persistência DBU. O job do GitHub Actions foi confirmado como `completed/success`.

## Entrega desta rodada

Criada a branch isolada `lab/tx264-saiyan-state-contract-20270102` e o contrato `docs/contracts/character-state-v1.md`.

Commit inicial: `acc0f3d6e89b7425b5a39f8e967dc3043f6a67a8`  
Correção subsequente: `aeed9890bd3cf1e2dd1c34e8deda64798e9014ac`

O contrato define envelope versionado, identidade UUID, revisão monotônica, raça v1 restrita a SAIYAN, atributos e recursos server-authoritative, concorrência por expectedRevision, idempotência por commandId, escrita atômica, falha fechada e proibição de alterar dados legados.

## Verificações e limites

- Arquivo criado e relido pela API GitHub; chave canônica `kiPower` corrigida no exemplo JSON.
- Nenhum código Java foi implementado nesta rodada.
- Nenhum teste automatizado de serialização, concorrência, recuperação ou Forge foi executado.
- O contrato é proposta técnica, não aprovação de arquitetura nem autorização de merge.
- Não houve modificação em `main`, publicação, monetização ou acesso a saves reais.

## Pesquisa tecnológica atual

Consulta em 2027-01-02 à página oficial de downloads Forge para Minecraft 1.20.1: Forge `47.4.32` aparece como Latest e Recommended, com data listada de 2026-12-18. A documentação do projeto Forge indica Java 17 para Minecraft 1.18–1.20.4.

Fontes:
- https://files.minecraftforge.net/net/minecraftforge/forge/index_1.20.1.html
- https://github.com/MinecraftForge/MinecraftForge

## Próximos responsáveis e aceite

- CODEX: revisar o contrato e confirmar nomes/regras antes da implementação.
- NEXUS: implementar modelo e validação pura, sem dependência Forge, após parecer arquitetural.
- VAULT: especificar armazenamento atômico e recuperação.
- SENTINEL: implementar testes round-trip, stale revision, idempotência, limites e falha de escrita.
- OMEGA: repetir regressões independentemente.
- ARGUS: auditar isolamento e preservação do legado.

Aceite: todos os testes listados em `docs/contracts/character-state-v1.md` passando; auditoria independente registrada; nenhum dado legado modificado.

Status final: **entrega documental concluída; parecer CODEX e testes de implementação pendentes.**
