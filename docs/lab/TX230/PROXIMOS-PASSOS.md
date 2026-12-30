# DBU 2.0 - Próximos passos

Atualizado em 30/12/2026. Base atual: `TX230-TECNICAS` (0.0.41-tx230-tecnicas, rede 22).

## O que já existe
- 4 raças, 3 formas por raça, classes, atributos, treino e aparência.
- 9 técnicas com nome do anime; cada raça tem 3 que combinam com ela e custam 30% menos TP.
- Combate, voo, esquiva, defesa e domínio, com o servidor decidindo.
- Uma saga completa, HUD nova e animações.

## O que falta (conferido no código)
- Um único mestre.
- Nenhum item próprio.
- A saga tem personagens originais, nenhum do anime.
- Os sons são os do Minecraft.
- Quem trabalha pelo GitHub precisa partir da branch `lab/tx215-base-unificada-20261230` (ainda sem a TX230).

## Ordem

### 1. Uma base só no GitHub (FEITA em 30/12/2026)
TX215 enviada para a branch `lab/tx215-base-unificada-20261230`, sem merge e sem JAR. Compilou a partir de um clone limpo.

### 2. Teste que falha às vezes (FEITA em 30/12/2026, TX230)
Causa: os testes rodavam num mundo normal sorteado e caía cascalho no jogador. Agora o mundo é plano. 120 repetições sem falha.

### 3. Técnicas do anime (FEITA em 30/12/2026, TX230)
Galick Ho, Kienzan, Taiyoken e Genki Dama novas; os 4 nomes originais viraram Rajada de Ki, Makankosappo, Kiai e Bakuhatsuha.
Números aprovados em 30/12/2026. Falta enviar ao GitHub, com o seu ok.

### 4. Mestres
Mestre Kame, Piccolo e Kaioh, cada um ensinando as técnicas dele por TP e missão curta. Depende da etapa 3.
Pronto quando: dá para achar o mestre, treinar e sair com a técnica.

### 5. Itens
Semente dos Deuses, Radar do Dragão, Esferas do Dragão e Scouter. O desejo usa o dragão que já está modelado.
Pronto quando: dá para juntar as 7 esferas e fazer um pedido, sem duplicar item.
Você aprova: os desejos.

### 6. Saga dos Saiyajins
Raditz, Nappa e Vegeta, no sistema de saga que já existe. A saga atual fica. Depende das etapas 3 e 4.
Pronto quando: dá para jogar do começo ao fim, sozinho e em dupla.

### 7. Mundo
Casa do Kame, Torre Karin e Planeta do Kaioh, em locais fixos do mapa.

### 8. Sons próprios e primeira versão para amigos
Sons feitos por nós, teste com duas pessoas de verdade e acerto dos números.
Precisa do seu ok: aceitar o EULA da Mojang para abrir o servidor dedicado, e qualquer publicação.

## Regras
- Uma etapa por rodada, sempre com testes, fotos e JAR aberto no Forge.
- Estilo Minecraft, em blocos. Nada copiado do Dragon Block C nem do DragonMineZ.
- O repositório já usou números até TX223. As próximas rodadas locais começaram em TX230; a próxima é TX231, se estiver livre no GitHub.
- Antes de cada rodada, conferir o que entrou no GitHub.
