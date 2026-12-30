# TX230 - Técnicas do anime

Base: TX215-GITHUB (tudo dela continua). Versão 0.0.41-tx230-tecnicas.
**Rede passou para a 22: servidor e jogadores precisam deste mesmo JAR.** Saves antigos continuam valendo.

## Técnicas novas
| Técnica | Ki | Carga | Recarga | Dano | TP | Como escapar |
|---|---|---|---|---|---|---|
| Galick Ho | 34 | 1,9 s | 11 s | 15 | 250 | bater durante a carga |
| Kienzan | 28 | 1,5 s | 8 s | 11 em cada um da linha | 350 | bater durante a carga |
| Taiyoken | 20 | 0,7 s | 15 s | 1 + cega 3 s | 200 | virar o rosto ou defender |
| Genki Dama | 75 | 5 s | 45 s | 28 em área | 900 | bater durante a carga |

## Nomes trocados (números iguais)
Fagulha Errante -> Rajada de Ki; Lança da Maré Alta -> Makankosappo; Dobre do Sino Fundo -> Kiai; Semente do Meio-Dia -> Bakuhatsuha.

## Combina com a raça: 30% mais barata em TP
- Saiyajin: Galick Ho, Genki Dama, Bakuhatsuha
- Híbrido: Makankosappo, Taiyoken, Galick Ho
- Humano: Kienzan, Taiyoken, Kiai
- Namekuseijin: Makankosappo, Kiai, Bakuhatsuha

Qualquer raça pode aprender todas. O Kamehameha tem o preço normal para todos.

## Também entrou
- Esferas, feixes e anéis em blocos. A espiral dos feixes e as pontas de luz continuam em fitas lisas.
- Poses de carga da Genki Dama, do Kienzan e do Taiyoken.
- Tela de técnicas com rolagem (roda do mouse ou Subir/Descer).
- Animações do commit bf3004f do GitHub; a esquiva de lado inclina para o lado certo.
- Corrigido: com lentidão, o efeito de uma técnica podia sumir da tela.

## Teste que falhava às vezes
Os testes rodavam num mundo normal sorteado, em cavernas; às vezes caía cascalho no jogador e o soco era recusado. Agora usam um mundo plano e limpo.
120 repetições seguidas, 0 falhas. A falha antiga da TX211 ([1, 2, 3, 1]) não se repetiu, então a causa exata daquela vez não foi confirmada.

## Testes
- Personalização: 2092 verificações, 0 falhas. Jogo: 76 de 76. JAR aberto no Forge 47.4.32.
- Fotos: `-Pmundo=hud -Proteiro=ki` (`-Pcena=8` começa na oitava).
- Não testado: as técnicas novas entre dois jogadores de verdade.
