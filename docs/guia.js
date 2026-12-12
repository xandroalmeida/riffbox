// A ordem acompanha o caminho padrão do sinal no Riffbox.
const modulos = [
  {
    id:'woolly', nome:'Woolly', tipo:'Fuzz', sigla:'FUZZ',
    som:'Engrossa cada nota com uma distorção áspera. Em riffs de uma corda, a nota ganha uma cauda granulada. Acordes cheios podem virar uma massa de som.',
    controles:[['Fuzz','aumenta a saturação'],['Timbre','abre ou escurece o som'],['Volume','regula o nível enviado ao próximo pedal']],
    dica:'Toque um riff só com a tônica e a quinta. Comece com Fuzz em 30% e suba aos poucos. Para ouvir o caráter do Woolly, desligue as outras distorções.'
  },
  {
    id:'voodoo', nome:'Voodoo', tipo:'Wah e auto wah', sigla:'WAH',
    som:'Realça uma faixa de frequências e faz a guitarra soar como uma voz que abre e fecha a boca. Você pode controlar a abertura com o dedo ou com a força da palhetada.',
    controles:[['Pedal','posiciona a abertura do wah'],['Auto','faz o filtro responder à palhetada'],['Pico','acentua o efeito de voz']],
    dica:'Toque na borracha para ligar. Com Auto em zero, arraste o apoio para cima e para baixo enquanto uma nota soa. Depois suba Auto e alterne palhetadas leves e fortes.'
  },
  {
    id:'squeeze', nome:'Squeeze', tipo:'Compressor', sigla:'COMP',
    som:'Aproxima o volume das notas fortes e fracas. Ajuda os dedilhados a soar por igual e deixa a parte final das notas mais presente.',
    controles:[['Sustain','intensifica a compressão'],['Ataque','quando aumentado, deixa passar mais do início da palhetada'],['Volume','ajusta a saída do compressor']],
    dica:'Toque um arpejo com Sustain em 35%. Se o início das notas perder definição, aumente Ataque. Acerte o Volume para comparar o som com o pedal ligado e desligado.'
  },
  {
    id:'green-fire', nome:'Green Fire', tipo:'Overdrive', sigla:'OD',
    som:'Dá um leve rasgado nas palhetadas fortes e destaca os médios. É uma boa escolha para um blues que alterna acordes suaves e frases mais intensas.',
    controles:[['Drive','regula a quantidade de saturação'],['Timbre','controla o brilho'],['Volume','define a força do sinal que chega ao próximo estágio']],
    dica:'Abra Chicago Blues. Toque a mesma frase primeiro com os dedos e depois com a palheta. Se quiser um som mais limpo, reduza Drive antes de mexer no volume geral.'
  },
  {
    id:'riot', nome:'Riot', tipo:'Distorção', sigla:'DIST',
    som:'Produz uma distorção firme, com ataque marcado e notas longas. Funciona bem em bases de rock pesado e solos que precisam se destacar.',
    controles:[['Ganho','aumenta a distorção'],['Timbre','realça ou suaviza os agudos'],['Volume','ajusta o nível de saída do pedal']],
    dica:'Toque na placa preta de borracha para ligar. Comece com Ganho em 40% e abafe as cordas graves com a palma da mão. Se o riff perder definição, recue o ganho.'
  },
  {
    id:'hush', nome:'Hush', tipo:'Noise gate', sigla:'GATE',
    som:'Atenua o chiado nas pausas. É útil depois de pedais de ganho, especialmente em riffs com paradas bruscas. Ele também pode cortar o final de notas suaves.',
    controles:[['Limiar','define abaixo de que nível o efeito começa a fechar'],['Suavizar','prolonga o fechamento'],['Corte','determina quanto o ruído diminui']],
    dica:'Abafe as cordas e suba Limiar até o chiado recuar. Toque uma nota e espere que ela desapareça. Se a nota acabar cedo, baixe Limiar ou aumente Suavizar.'
  },
  {
    id:'hot-glass', nome:'Hot Glass', tipo:'Pré valvulado', sigla:'PRÉ',
    som:'É o cabeçote da pedaleira. Com pouco ganho, preserva a dinâmica da mão direita. Ao aumentar o ganho, o ataque fica mais redondo e aparece a saturação quente de válvulas.',
    controles:[['Ganho','leva o pré do limpo ao saturado'],['Graves','dá peso às cordas baixas'],['Médios','faz a guitarra aparecer na banda'],['Agudos','define o brilho'],['Presença','realça o ataque e o recorte das notas'],['Master','ajusta a saída do pré antes dos efeitos seguintes']],
    dica:'Toque em POWER ou na grade das válvulas. Desligue FUZZ, OD e DIST. Deixe Graves, Médios e Agudos no centro, aumente Ganho devagar e compense o volume com Master.'
  },
  {
    id:'orbit', nome:'Orbit', tipo:'Phaser', sigla:'PHAS',
    som:'Cria um movimento circular, como se algumas frequências entrassem e saíssem de foco. Experimente em acordes longos ou em uma base com levada de funk rock.',
    controles:[['Veloc.','muda o ritmo da varredura'],['Profund.','abre o alcance do movimento'],['Mix','combina o som original com o efeito']],
    dica:'Experimente uma varredura lenta em 0,4 Hz. No setup Fuzz de garagem, mova o Orbit para depois do pré e compare com a posição original.'
  },
  {
    id:'jet-stream', nome:'Jet Stream', tipo:'Flanger', sigla:'FLNG',
    som:'Mistura a guitarra com uma cópia ligeiramente atrasada que se move no tempo. O resultado vai de um brilho metálico discreto até o som de um jato passando.',
    controles:[['Veloc.','controla o ritmo da passagem'],['Profund.','amplia a varredura'],['Retorno','devolve parte do efeito ao próprio pedal e acentua a ressonância']],
    dica:'Segure um acorde aberto e comece com Retorno em 20%. Aumente aos poucos para ouvir o som metálico aparecer.'
  },
  {
    id:'pacific', nome:'Pacific', tipo:'Chorus', sigla:'CHOR',
    som:'Cria a impressão de duas guitarras tocando juntas, com pequenas diferenças de afinação. Dá corpo a dedilhados e acordes limpos.',
    controles:[['Veloc.','define o ritmo da oscilação'],['Profund.','controla a variação de afinação'],['Mix','determina quanto da cópia você ouve']],
    dica:'Escolha Clean espacial e desligue DLY e REV por um momento. Toque um arpejo com Mix em 30%. Se a afinação parecer instável, reduza Profund.'
  },
  {
    id:'pulse', nome:'Pulse', tipo:'Tremolo', sigla:'TREM',
    som:'Faz o volume pulsar em intervalos regulares, mantendo a afinação. Pode produzir uma ondulação suave de blues ou cortes rítmicos bem marcados.',
    controles:[['Veloc.','define quantos pulsos soam por segundo'],['Profund.','regula a queda de volume'],['Forma','vai de uma onda suave a cortes mais abruptos']],
    dica:'No Tremolo vintage, ajuste Veloc. para 2 Hz. Em uma música a 120 batidas por minuto, isso corresponde a uma pulsação por batida.'
  },
  {
    id:'tape-echo', nome:'Tape Echo', tipo:'Delay', sigla:'DLY',
    som:'Repete as notas como um eco. A cada volta, as repetições perdem um pouco do brilho, deixando espaço para a frase seguinte.',
    controles:[['Tempo','define o intervalo entre ecos em milissegundos'],['Repetir','controla por quanto tempo o eco se mantém'],['Mix','regula o volume das repetições']],
    dica:'Para um eco curto de rockabilly, tente 110 ms, Repetir em 15% e Mix em 20%. Para um solo mais espaçado, experimente 350 ms.'
  },
  {
    id:'cathedral', nome:'Cathedral', tipo:'Reverb', sigla:'REV',
    som:'Cria a sensação de tocar dentro de um ambiente. As reflexões se misturam e formam uma cauda contínua depois de cada nota.',
    controles:[['Sala','aumenta a duração da cauda'],['Abafar','tira brilho das reflexões'],['Mix','regula quanto do ambiente acompanha a guitarra']],
    dica:'Comece com Mix em 15% para uma base. Toque um acorde, silencie as cordas e ajuste Sala pelo tempo que o som demora a desaparecer.'
  },
  {
    id:'stack', nome:'Stack', tipo:'Caixa de alto-falantes', sigla:'CAB',
    som:'Simula como uma caixa de guitarra colore o som. Ajuda a dar corpo aos graves e a suavizar os agudos ásperos da distorção quando você usa fones.',
    controles:[['Corpo','ajusta a ressonância dos graves'],['Agudos','abre ou fecha o brilho da caixa'],['Médios','destaca ou recua a região de definição das notas']],
    dica:'Ligue pela chave no alto à direita. Com fone, comece com CAB ligado. Ao usar um cubo de guitarra, compare com CAB desligado, pois o alto-falante real já colore o som.'
  }
];

const setups = [
  ['Chicago Blues','Blues com dinâmica de palhetada e um pouco de ambiente.','OD PRÉ REV CAB'],
  ['British Crunch','Acordes de rock clássico com o pré saturado.','GATE PRÉ REV CAB'],
  ['Texas Shuffle','Blues ritmado com ataque uniforme e eco curto.','COMP OD PRÉ DLY CAB'],
  ['Fuzz de garagem','Fuzz espesso com o Phaser antes do pré.','FUZZ PHAS PRÉ CAB'],
  ['Solo de arena','Notas longas com distorção, eco e ambiência.','DIST GATE PRÉ DLY REV CAB'],
  ['Clean espacial','Arpejos limpos com o movimento do chorus.','COMP PRÉ CHOR DLY REV CAB'],
  ['Tremolo vintage','Acordes pulsantes com uma cauda de reverb.','PRÉ TREM REV CAB'],
  ['Direto • sem efeitos','Guitarra sem os módulos de efeito, para comparar o timbre.','']
];
