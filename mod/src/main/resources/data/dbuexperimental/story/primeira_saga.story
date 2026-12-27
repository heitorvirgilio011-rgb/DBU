# Primeira saga: A Última Medida. Formato explicado em INTEGRACAO.md.
# IDs de nós, opções, objetivos e recompensas são gravados no save: não renomeie sem migração.
formato: 1
historia: a_ultima_medida
versao: 1
titulo: A Última Medida
inicio: poco_baixo
variavel: livro = 0
variavel: bento = 0
variavel: preamar = 0

[capitulo poco_baixo]
titulo: O poço baixo
lugar: vale_do_sal_manso
texto: O Batedor caiu, mas deixou uma vara marcada com a altura do seu poço.
texto: Bento: Ele não veio lutar. Veio medir. Lutar foi o que sobrou quando você apareceu.
cena: sino_sem_mao | falar_com_bento
objetivo: medir_poco | Use a vara do Batedor no poço do Vale.
objetivo: comparar_marcas | Compare a medida com três marcas antigas nos terraços.
objetivo: falar_com_bento | Conte a Bento o que as marcas mostram.
recompensa: poco_baixo_tp | tp | 150
recompensa: poco_baixo_vara | item | dbuexperimental:vara_de_nivel | 1
ir: estaleiro_seco

[capitulo estaleiro_seco]
titulo: Barcos sem mar
lugar: estaleiro_seco
chefe: orcal_guarda_nivel
texto: No Estaleiro, os cascos navegavam sobre a maré de Ki. Hoje descansam na areia.
texto: Jussa Breu: Fecharam a comporta numa terça. Na quarta eu já era capitã de um telhado.
objetivo: encontrar_jussa | Encontre Jussa Breu no casco virado.
objetivo: soltar_ancoras | Solte três âncoras para abrir o caminho até a comporta.
objetivo: derrotar_orcal | Derrote Orcal, o Guarda-Nível.
recompensa: estaleiro_tp | tp | 200
ir: comporta_pequena

[decisao comporta_pequena]
titulo: A comporta pequena
texto: Orcal larga a alavanca. A comporta ainda está fechada, e um cano leva a maré para longe.
opcao: quebrar | enchente | Quebrar a comporta agora. O Estaleiro já esperou demais.
opcao: seguir | casa_dos_pesos | Deixar fechada e descobrir para onde a maré está indo.
efeito: livro = 1

[capitulo enchente]
titulo: A enchente
lugar: estaleiro_seco
chefe: casco_bravo
texto: A maré volta de uma vez. Os barcos sobem, os telhados também.
objetivo: retirar_moradores | Leve cinco moradores para o convés alto.
objetivo: derrotar_casco | Derrube o Casco Bravo, um barco que a maré acordou sem piloto.
recompensa: enchente_tp | tp | 250
recompensa: enchente_botas | item | dbuexperimental:botas_de_conves | 1
ir: mata_avessa

[capitulo casa_dos_pesos]
titulo: A Casa dos Pesos
lugar: casa_dos_pesos
chefe: aferidores_gemeos
texto: O cano termina em uma casa onde cada sala pesa mais que a anterior.
texto: Na última prateleira, o Livro das Medidas lista todos os poços. Faltam quarenta e uma marés.
objetivo: vencer_salas | Atravesse três salas de peso crescente.
objetivo: ler_livro | Encontre o Livro das Medidas.
objetivo: derrotar_aferidores | Vença Par e Ímpar, os Aferidores.
recompensa: pesos_tp | tp | 250
recompensa: pesos_cinta | item | dbuexperimental:cinta_de_lastro | 1
ir: mata_avessa

[capitulo mata_avessa]
titulo: A Mata Avessa
lugar: mata_avessa
chefe: raiz_surda
texto: Aqui as raízes crescem para o céu, à procura de uma maré que não sobe mais.
texto: A Raiz Surda bebe o seu Ki. Enquanto você tiver Ki, nenhum golpe a fere.
cena: primeira_preamar | resistir_raiz
objetivo: subir_raizes | Suba pelas raízes até a clareira suspensa.
objetivo: resistir_raiz | Resista à Raiz Surda até seu Ki acabar.
objetivo: derrotar_raiz | Vença a Raiz Surda em Preamar.
efeito: preamar = 1
recompensa: mata_tp | tp | 300
ir: chave_de_bento

[decisao chave_de_bento]
titulo: A chave de Bento
texto: Presa na raiz há uma placa com duas assinaturas: Ilvane Torr e Bento Urzal.
texto: Bento: Eu desenhei a primeira comporta. A chave da maior ainda está comigo.
opcao: caminhar_junto | duas_maos | Pedir que ele venha e conserte o que ajudou a fazer.
efeito: bento = 1
opcao: ir_sem_ele | travessia_sem_guia | Pegar a chave e seguir sem ele.

[capitulo duas_maos]
titulo: Duas mãos no mesmo sino
lugar: vale_do_sal_manso
chefe: badalo_partido
texto: Antes de partir, Bento quer contar a verdade ao Vale. Nem todos vão querer ouvir.
objetivo: reunir_vale | Convide quatro moradores a ouvir Bento.
objetivo: afinar_sino | Afine o sino do poço com Bento, no ritmo dele.
objetivo: derrotar_badalo | Contenha o Badalo Partido, o som que sobrou da primeira comporta.
recompensa: duas_maos_tp | tp | 250
recompensa: duas_maos_diapasao | item | dbuexperimental:diapasao_de_bento | 1
ir: comporta_mae

[capitulo travessia_sem_guia]
titulo: Travessia sem guia
lugar: estaleiro_seco
chefe: sevo_aldra
texto: Sem Bento, ninguém sabe ler as marcas do caminho. Os Batedores sabem.
objetivo: seguir_marcas | Siga cinco marcas deixadas pelos Batedores.
objetivo: derrotar_sevo | Vença Sevo Aldra, chefe dos Batedores.
recompensa: travessia_tp | tp | 250
recompensa: travessia_capa | item | dbuexperimental:capa_de_batedor | 1
ir: comporta_mae

[capitulo comporta_mae]
titulo: A Comporta-Mãe
lugar: comporta_mae
chefe: ilvane_torr
texto: Atrás do muro está toda a maré que falta ao mundo. Na frente, uma mulher com uma régua.
texto: Ilvane: Quarenta e uma. Eu não roubei a maré. Eu a contei, que é o que ninguém quis fazer.
objetivo: subir_muro | Suba o muro enquanto os níveis mudam.
objetivo: derrotar_ilvane | Vença Ilvane Torr, a Medideira.
recompensa: comporta_tp | tp | 400
ir: ultima_medida

[decisao ultima_medida]
titulo: A última medida
texto: Ilvane entrega a régua. A chave está na sua mão, e a maré espera.
opcao: abrir | mare_solta | Abrir tudo de uma vez.
opcao: guardar | nova_medideira | Ficar no muro e assumir a contagem.
opcao: repartir | mil_comportas | Trocar o muro por muitas comportas pequenas, uma por povo.
se: livro == 1 & bento == 1
dica: Exige o Livro das Medidas e alguém que saiba construir comportas.
opcao: adormecer | longo_silencio | Fazer a maré dormir até que ela se refaça.
se: bento == 0
dica: Bento jamais deixaria o Vale em silêncio.

[final mare_solta]
titulo: Maré solta
texto: Os poços transbordam. Os barcos navegam. Metade do Estaleiro muda de lugar.
texto: Ninguém sabe quantas marés restam, porque ninguém mais está contando.
recompensa: final_mare_tp | tp | 400
recompensa: final_mare_reliquia | item | dbuexperimental:lasca_da_comporta | 1

[final nova_medideira]
titulo: Quem conta agora é você
texto: Você abre a comporta um palmo por dia. Alguns agradecem. Outros mandam Batedores.
texto: Na régua de Ilvane, a primeira marca com a sua letra.
recompensa: final_medideira_tp | tp | 400
recompensa: final_medideira_reliquia | item | dbuexperimental:regua_de_ilvane | 1

[final mil_comportas]
titulo: Mil comportas pequenas
texto: Bento desenha, Ilvane calcula, Jussa reclama dos dois. Cada povo guarda a chave do próprio poço.
texto: Dá mais trabalho. Dá mais briga. E a medida, pela primeira vez, sobe um dedo.
recompensa: final_mil_tp | tp | 400
recompensa: final_mil_reliquia | item | dbuexperimental:chave_repartida | 1

[final longo_silencio]
titulo: O longo silêncio
texto: A maré adormece. Os poços viram espelhos. Só você ainda carrega um resto dela.
texto: No fundo do muro, algo do outro lado bate três vezes, como quem pergunta se há alguém.
recompensa: final_silencio_tp | tp | 400
recompensa: final_silencio_reliquia | item | dbuexperimental:espelho_de_poco | 1
