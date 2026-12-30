# DBU 2.0 - Próximos passos

Atualizado em 30/12/2026. Base atual: `TX215-GITHUB` (0.0.40-tx215-animacoes).

## O que já existe
- 4 raças, 3 formas por raça, classes, atributos, treino e aparência.
- Combate, voo, esquiva, defesa e domínio, com o servidor decidindo.
- Uma saga completa, HUD nova e animações.

## O que falta (conferido no código)
- Só 5 técnicas, e só o Kamehameha tem nome do anime.
- Um único mestre.
- Nenhum item próprio.
- A saga tem personagens originais, nenhum do anime.
- Os sons são os do Minecraft.
- O GitHub ainda tem o mod na versão 0.0.28. Quem trabalha por lá parte de código velho.

## Ordem

### 1. Uma base só no GitHub
Enviar a TX215 para uma branch nova, sem merge e sem JAR.
Pronto quando: a branch compila sozinha a partir de um clone limpo.
Precisa do seu ok, porque o repositório é público.

### 2. Teste que falha às vezes
`outroJogadorVeAPose` falhou uma vez na TX211 e ninguém achou a causa. Repetir só esse teste muitas vezes e corrigir.
Pronto quando: 50 repetições seguidas sem falha.

### 3. Técnicas do anime
Trocar os 4 nomes originais e criar técnicas novas (proposta: Galick Ho, Makankosappo, Kienzan, Taiyoken, Genki Dama), cada uma com modelo em blocos, custo, recarga e fraqueza.
Pronto quando: cada raça tem pelo menos 3 técnicas que combinam com ela, com fotos e testes.
Você aprova: a lista de técnicas.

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
- O repositório já usou números até TX223. As próximas rodadas locais começam em TX230.
- Antes de cada rodada, conferir o que entrou no GitHub.
