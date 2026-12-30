# TX215 - Animações vindas do GitHub

Base: TX214-CABELOS (tudo dela continua). Versão 0.0.40-tx215-animacoes. Rede continua na 21.
Origem: commit c28a319, branch `lab/tx211-animacao-fluida-20261230`. Lá o mod ainda é o 0.0.28, então só as mudanças foram trazidas.

## Entrou
- Corpo inclina ao correr; pose de esquiva; braços ao agachar; corpo vira na curva do voo; balanço ao carregar Ki.
- Golpes, piscada e giro da prévia mais suaves.

## Corrigido na fusão
- A pose de esquiva ligava a 0,42 de velocidade, mas correr pulando chega a 0,607 (medido). O limite passou para 0,75; a esquiva sai a 0,95.
- Esquiva de lado não tomba mais o corpo para a frente ou para trás.
- Teleporte não conta como esquiva.

## Testes
- Personalização: 2092 verificações, 0 falhas. Jogo: 72 de 72. JAR aberto no Forge 47.4.32, sem falha.
- Fotos: `-Pmundo=tx84 -Proteiro=poses`.
- Não testado: a pose vista por outro jogador pela rede.
