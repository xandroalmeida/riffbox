# Riffbox

**Pedaleira e afinador para Android.** Afine a guitarra com o microfone do celular. Para tocar com efeitos, conecte o iRig, escolha um dos oito timbres de rock e blues e ajuste os 14 módulos com o dedo. O app funciona sem internet.

[Ouvir os oito timbres](https://xandroalmeida.github.io/riffbox/#timbres) · [Baixar o APK 1.4 para teste](https://github.com/xandroalmeida/riffbox/releases/download/v1.4/Riffbox.apk) · [Ver a versão no GitHub](https://github.com/xandroalmeida/riffbox/releases/tag/v1.4)

![Pedais do Riffbox conectados em série, com o pré Hot Glass no centro](docs/img/riffbox.webp)

[Primeiros passos](#primeiros-passos) · [Afinador](#afinador) · [Controles](#controles) · [Timbres prontos](#timbres-prontos) · [Guia dos efeitos](#guia-dos-efeitos) · [Salvar um timbre](#salvar-um-timbre) · [Resolver problemas](#resolver-problemas)

## Primeiros passos

> [!WARNING]
> **Comece com o volume físico no mínimo e os fones fora dos ouvidos.** Pode ocorrer microfonia mesmo com fones. A proteção para o conector P2 foi testada em simulação e ainda precisa de validação com o equipamento real. Se ouvir um apito, toque em **Parar**, retire os fones e abaixe o volume. Pare o áudio antes de mexer nos cabos.

### 1. Instale no celular

Você precisa de Android 9 ou mais recente. A versão 1.4 é de teste e usa uma assinatura local de desenvolvimento.

Abra o [arquivo Riffbox.apk](https://github.com/xandroalmeida/riffbox/releases/download/v1.4/Riffbox.apk) no celular e toque em **Instalar**. Use o arquivo da página oficial deste projeto. Se já tiver o Riffbox, escolha atualizar para conservar os timbres salvos.

Quer só [afinar a guitarra](#afinador)? Pode pular a ligação dos cabos. Para usar os efeitos, você precisa de um cabo de instrumento e uma interface com entrada e saída, como o iRig.

### 2. Ligue os cabos

1. Conecte a guitarra à entrada do iRig.
2. Ligue o fone ou o cubo à saída do iRig. Se houver uma chave **FX / THRU**, escolha **FX** para ouvir os efeitos do celular.
3. Conecte o iRig ao Android. No modelo analógico, o celular precisa reconhecer um fone **com microfone**. Um adaptador que só reproduz som não recebe a guitarra. No modelo USB, a mesma interface deve oferecer entrada e saída.

O Riffbox usa a interface com fio. O alto-falante interno e os fones Bluetooth não servem como saída no app.

### 3. Toque a primeira frase

Escolha **Chicago Blues** no visor superior. Toque em **Ligar** e permita o acesso ao microfone. Essa permissão recebe o sinal da guitarra. O Riffbox não grava o áudio nem o envia pela internet.

Toque uma corda e observe as barras acima do visor. Suba o volume físico aos poucos. Com fones, deixe **CAB** ligado para começar. Com um cubo, experimente desligar **CAB** e usar o canal limpo do amplificador.

## Afinador

**Novo na versão 1.4.** Dá para afinar só com o celular, sem iRig, fones ou amplificador.

1. Toque em **Afinar** ao lado de **Salvar**. Permita o uso do microfone se o Android pedir. A escuta começa ao abrir o afinador. A pedaleira desliga a saída e mantém seu timbre.
2. Para afinar sem cabo, escolha **Microfone** e aproxime o celular das cordas. O ganho se ajusta automaticamente enquanto o som diminui. Se preferir usar o cabo da guitarra, escolha **iRig**.
3. Toque uma corda solta por vez e abafe as outras. Espere o ponteiro se estabilizar após a palhetada. Se a corda parar de vibrar, a última leitura fica visível por um instante.
4. Confira se a nota no visor é a da corda desejada. Para a afinação padrão, siga a sequência abaixo da corda mais grossa para a mais fina.

| Corda | 6ª | 5ª | 4ª | 3ª | 2ª | 1ª |
| --- | --- | --- | --- | --- | --- | --- |
| Nota | Mi grave | Lá | Ré | Sol | Si | Mi agudo |
| Visor | E2 | A2 | D3 | G3 | B3 | E4 |

O afinador é cromático e mostra a nota mais próxima. Confira primeiro o nome e o número da nota. Se a sexta corda mostrar **D2** (Ré), por exemplo, ainda falta subir até **E2** (Mi), mesmo que o Ré esteja afinado.

<img src="docs/img/afinador.webp" width="460" alt="Ponteiro do Riffbox 15 cents à esquerda do centro. A nota está um pouco baixa.">

Quando aparecer a nota desejada, siga o ponteiro. À esquerda, **Aperte** a corda aos poucos para subir o som. À direita, **Solte** para baixar. No centro, a nota fica verde e o visor indica **Afinada**. A referência é o Lá de 440 Hz.

[Experimente o ponteiro na demonstração interativa](https://xandroalmeida.github.io/riffbox/#afinador)

Se o celular bloquear o microfone interno com o iRig conectado, desconecte o iRig e toque em **Microfone** de novo. Toque em **Fechar** para encerrar a escuta. Para voltar aos efeitos, conecte a interface e toque em **Ligar**.

## Controles

| O que você quer fazer | Onde tocar |
| --- | --- |
| Trocar de pedal | Deslize para os lados ou toque em uma miniatura na barra inferior. |
| Ligar ou desligar um efeito | Toque na chave, na luz ou no apoio de borracha. Também dá para manter a miniatura pressionada. A luz acesa indica que o efeito está ativo. |
| Girar um botão | Arraste para cima para aumentar ou para baixo para diminuir. O valor aparece durante o movimento. |
| Ajustar com precisão | Toque no visor com o nome do efeito, logo abaixo do pedal. Arraste os controles da janela e toque em **Pronto**. |
| Mudar o volume de tudo | Arraste o controle metálico ao lado de **VOL**. O volume de um pedal individual também afeta os pedais seguintes. |
| Mudar a sequência | Abra **Ordem**. As setas movem os efeitos e um toque no nome liga ou desliga o módulo. |
| Encerrar | Toque em **Parar**. O áudio também para ao sair da tela do app ou desconectar a interface. |

## Timbres prontos

Um **setup** guarda o conjunto de pedais, a ordem, quais estão ligados e os ajustes de cada um. Toque no nome do setup no topo para abrir a lista. Para comparar os sons antes de tocar, [ouça a mesma frase nos oito setups](https://xandroalmeida.github.io/riffbox/#timbres).

<!-- setups -->

| Setup | Quando usar | Efeitos ligados, na ordem em que você ouve |
| --- | --- | --- |
| **Chicago Blues** | Blues com dinâmica de palhetada e um pouco de ambiente. | Overdrive → Pré valvulado → Reverb → Caixa de alto-falantes |
| **British Crunch** | Acordes de rock clássico com o pré saturado. | Noise gate → Pré valvulado → Reverb → Caixa de alto-falantes |
| **Texas Shuffle** | Blues ritmado com ataque uniforme e eco curto. | Compressor → Overdrive → Pré valvulado → Delay → Caixa de alto-falantes |
| **Fuzz de garagem** | Fuzz espesso com o Phaser antes do pré. | Fuzz → Phaser → Pré valvulado → Caixa de alto-falantes |
| **Solo de arena** | Notas longas com distorção, eco e ambiência. | Distorção → Noise gate → Pré valvulado → Delay → Reverb → Caixa de alto-falantes |
| **Clean espacial** | Arpejos limpos com o movimento do chorus. | Compressor → Pré valvulado → Chorus → Delay → Reverb → Caixa de alto-falantes |
| **Tremolo vintage** | Acordes pulsantes com uma cauda de reverb. | Pré valvulado → Tremolo → Reverb → Caixa de alto-falantes |
| **Direto • sem efeitos** | Guitarra sem os módulos de efeito, para comparar o timbre. | Todos desligados |

<!-- /setups -->

## Guia dos efeitos

A guitarra passa pelos módulos na ordem que aparece na barra inferior, da esquerda para a direita. Só os módulos ligados alteram o som. Aqui eles aparecem na ordem padrão. No **Fuzz de garagem**, por exemplo, o Phaser vem antes do pré.

<!-- modulos -->

### 01 · Woolly — Fuzz

<img align="right" width="155" alt="Woolly no Riffbox" src="docs/img/woolly.webp">

Engrossa cada nota com uma distorção áspera. Em riffs de uma corda, a nota ganha uma cauda granulada. Acordes cheios podem virar uma massa de som.

- **Fuzz** aumenta a saturação.
- **Timbre** abre ou escurece o som.
- **Volume** regula o nível enviado ao próximo pedal.

**Experimente.** Toque um riff só com a tônica e a quinta. Comece com Fuzz em 30% e suba aos poucos. Para ouvir o caráter do Woolly, desligue as outras distorções.

<br clear="all">

### 02 · Voodoo — Wah e auto wah

<img align="right" width="155" alt="Voodoo no Riffbox" src="docs/img/voodoo.webp">

Realça uma faixa de frequências e faz a guitarra soar como uma voz que abre e fecha a boca. Você pode controlar a abertura com o dedo ou com a força da palhetada.

- **Pedal** posiciona a abertura do wah.
- **Auto** faz o filtro responder à palhetada.
- **Pico** acentua o efeito de voz.

**Experimente.** Toque na borracha para ligar. Com Auto em zero, arraste o apoio para cima e para baixo enquanto uma nota soa. Depois suba Auto e alterne palhetadas leves e fortes.

<br clear="all">

### 03 · Squeeze — Compressor

<img align="right" width="155" alt="Squeeze no Riffbox" src="docs/img/squeeze.webp">

Aproxima o volume das notas fortes e fracas. Ajuda os dedilhados a soar por igual e deixa a parte final das notas mais presente.

- **Sustain** intensifica a compressão.
- **Ataque** quando aumentado, deixa passar mais do início da palhetada.
- **Volume** ajusta a saída do compressor.

**Experimente.** Toque um arpejo com Sustain em 35%. Se o início das notas perder definição, aumente Ataque. Acerte o Volume para comparar o som com o pedal ligado e desligado.

<br clear="all">

### 04 · Green Fire — Overdrive

<img align="right" width="155" alt="Green Fire no Riffbox" src="docs/img/green-fire.webp">

Dá um leve rasgado nas palhetadas fortes e destaca os médios. É uma boa escolha para um blues que alterna acordes suaves e frases mais intensas.

- **Drive** regula a quantidade de saturação.
- **Timbre** controla o brilho.
- **Volume** define a força do sinal que chega ao próximo estágio.

**Experimente.** Abra Chicago Blues. Toque a mesma frase primeiro com os dedos e depois com a palheta. Se quiser um som mais limpo, reduza Drive antes de mexer no volume geral.

<br clear="all">

### 05 · Riot — Distorção

<img align="right" width="155" alt="Riot no Riffbox" src="docs/img/riot.webp">

Produz uma distorção firme, com ataque marcado e notas longas. Funciona bem em bases de rock pesado e solos que precisam se destacar.

- **Ganho** aumenta a distorção.
- **Timbre** realça ou suaviza os agudos.
- **Volume** ajusta o nível de saída do pedal.

**Experimente.** Toque na placa preta de borracha para ligar. Comece com Ganho em 40% e abafe as cordas graves com a palma da mão. Se o riff perder definição, recue o ganho.

<br clear="all">

### 06 · Hush — Noise gate

<img align="right" width="155" alt="Hush no Riffbox" src="docs/img/hush.webp">

Atenua o chiado nas pausas. É útil depois de pedais de ganho, especialmente em riffs com paradas bruscas. Ele também pode cortar o final de notas suaves.

- **Limiar** define abaixo de que nível o efeito começa a fechar.
- **Suavizar** prolonga o fechamento.
- **Corte** determina quanto o ruído diminui.

**Experimente.** Abafe as cordas e suba Limiar até o chiado recuar. Toque uma nota e espere que ela desapareça. Se a nota acabar cedo, baixe Limiar ou aumente Suavizar.

<br clear="all">

### 07 · Hot Glass — Pré valvulado

<img align="right" width="155" alt="Hot Glass no Riffbox" src="docs/img/hot-glass.webp">

É o cabeçote da pedaleira. Com pouco ganho, preserva a dinâmica da mão direita. Ao aumentar o ganho, o ataque fica mais redondo e aparece a saturação quente de válvulas.

- **Ganho** leva o pré do limpo ao saturado.
- **Graves** dá peso às cordas baixas.
- **Médios** faz a guitarra aparecer na banda.
- **Agudos** define o brilho.
- **Presença** realça o ataque e o recorte das notas.
- **Master** ajusta a saída do pré antes dos efeitos seguintes.

**Experimente.** Toque em POWER ou na grade das válvulas. Desligue FUZZ, OD e DIST. Deixe Graves, Médios e Agudos no centro, aumente Ganho devagar e compense o volume com Master.

<br clear="all">

### 08 · Orbit — Phaser

<img align="right" width="155" alt="Orbit no Riffbox" src="docs/img/orbit.webp">

Cria um movimento circular, como se algumas frequências entrassem e saíssem de foco. Experimente em acordes longos ou em uma base com levada de funk rock.

- **Veloc.** muda o ritmo da varredura.
- **Profund.** abre o alcance do movimento.
- **Mix** combina o som original com o efeito.

**Experimente.** Experimente uma varredura lenta em 0,4 Hz. No setup Fuzz de garagem, mova o Orbit para depois do pré e compare com a posição original.

<br clear="all">

### 09 · Jet Stream — Flanger

<img align="right" width="155" alt="Jet Stream no Riffbox" src="docs/img/jet-stream.webp">

Mistura a guitarra com uma cópia ligeiramente atrasada que se move no tempo. O resultado vai de um brilho metálico discreto até o som de um jato passando.

- **Veloc.** controla o ritmo da passagem.
- **Profund.** amplia a varredura.
- **Retorno** devolve parte do efeito ao próprio pedal e acentua a ressonância.

**Experimente.** Segure um acorde aberto e comece com Retorno em 20%. Aumente aos poucos para ouvir o som metálico aparecer.

<br clear="all">

### 10 · Pacific — Chorus

<img align="right" width="155" alt="Pacific no Riffbox" src="docs/img/pacific.webp">

Cria a impressão de duas guitarras tocando juntas, com pequenas diferenças de afinação. Dá corpo a dedilhados e acordes limpos.

- **Veloc.** define o ritmo da oscilação.
- **Profund.** controla a variação de afinação.
- **Mix** determina quanto da cópia você ouve.

**Experimente.** Escolha Clean espacial e desligue DLY e REV por um momento. Toque um arpejo com Mix em 30%. Se a afinação parecer instável, reduza Profund.

<br clear="all">

### 11 · Pulse — Tremolo

<img align="right" width="155" alt="Pulse no Riffbox" src="docs/img/pulse.webp">

Faz o volume pulsar em intervalos regulares, mantendo a afinação. Pode produzir uma ondulação suave de blues ou cortes rítmicos bem marcados.

- **Veloc.** define quantos pulsos soam por segundo.
- **Profund.** regula a queda de volume.
- **Forma** vai de uma onda suave a cortes mais abruptos.

**Experimente.** No Tremolo vintage, ajuste Veloc. para 2 Hz. Em uma música a 120 batidas por minuto, isso corresponde a uma pulsação por batida.

<br clear="all">

### 12 · Tape Echo — Delay

<img align="right" width="155" alt="Tape Echo no Riffbox" src="docs/img/tape-echo.webp">

Repete as notas como um eco. A cada volta, as repetições perdem um pouco do brilho, deixando espaço para a frase seguinte.

- **Tempo** define o intervalo entre ecos em milissegundos.
- **Repetir** controla por quanto tempo o eco se mantém.
- **Mix** regula o volume das repetições.

**Experimente.** Para um eco curto de rockabilly, tente 110 ms, Repetir em 15% e Mix em 20%. Para um solo mais espaçado, experimente 350 ms.

<br clear="all">

### 13 · Cathedral — Reverb

<img align="right" width="155" alt="Cathedral no Riffbox" src="docs/img/cathedral.webp">

Cria a sensação de tocar dentro de um ambiente. As reflexões se misturam e formam uma cauda contínua depois de cada nota.

- **Sala** aumenta a duração da cauda.
- **Abafar** tira brilho das reflexões.
- **Mix** regula quanto do ambiente acompanha a guitarra.

**Experimente.** Comece com Mix em 15% para uma base. Toque um acorde, silencie as cordas e ajuste Sala pelo tempo que o som demora a desaparecer.

<br clear="all">

### 14 · Stack — Caixa de alto-falantes

<img align="right" width="155" alt="Stack no Riffbox" src="docs/img/stack.webp">

Simula como uma caixa de guitarra colore o som. Ajuda a dar corpo aos graves e a suavizar os agudos ásperos da distorção quando você usa fones.

- **Corpo** ajusta a ressonância dos graves.
- **Agudos** abre ou fecha o brilho da caixa.
- **Médios** destaca ou recua a região de definição das notas.

**Experimente.** Ligue pela chave no alto à direita. Com fone, comece com CAB ligado. Ao usar um cubo de guitarra, compare com CAB desligado, pois o alto-falante real já colore o som.

<br clear="all">

<!-- /modulos -->

## Salvar um timbre

1. Escolha um setup de fábrica e faça suas alterações. O **asterisco** ao lado do nome indica mudanças ainda não salvas.
2. Toque em **Salvar**, escreva um nome como *Blues da ponte* e confirme. Escolha um nome diferente dos oito de fábrica.
3. Para recuperar o timbre, toque no visor superior e selecione o nome na lista. O app também guarda a ordem dos pedais, o ganho de entrada e o volume geral. **Abaixe o volume antes de trocar de setup.**

Para atualizar uma cópia pessoal, salve com o mesmo nome e confirme a substituição. Para excluir, mantenha o nome pressionado na lista e confirme. Os setups ficam no celular. Desinstalar o app pode apagá-los.

**Experiência de um minuto.** Comece com *Fuzz de garagem*, toque um riff e abra **Ordem**. Mova o Phaser para depois do pré. Na primeira posição, o pré distorce a varredura do Phaser. Na segunda, o Phaser movimenta o som já distorcido. Salve a versão que preferir com outro nome.

## Resolver problemas

| O que aconteceu | O que fazer |
| --- | --- |
| Apitou ou o áudio parou com um aviso de proteção | Toque em **Parar**, retire os fones e baixe o volume físico. Verifique os cabos com o áudio desligado. Reduza o ganho e a quantidade de distorções simultâneas. Se voltar a apitar, interrompa o uso. |
| O app pede uma interface | Verifique se o Android reconhece a entrada e a saída da mesma interface. Em **Áudio**, a indicação **P2 / TRRS** identifica a conexão de fone com microfone. |
| As barras não se movem | Confira o volume da guitarra, o cabo e a permissão de microfone. Se a interface USB usa a entrada direita, marque **Canal direito** em **Áudio** e toque em **Aplicar**. |
| As barras se movem, mas não há som | Confira a saída do iRig, a chave FX, o controle **VOL** e o volume físico. Experimente **Direto • sem efeitos** com o volume baixo. |
| Aparece **PICO!** | Reduza o nível de entrada na interface, se ela tiver esse ajuste. |
| O som chega atrasado | Em **Áudio**, comece em **Rápido**. Tente **Mínimo** e toque em **Aplicar**. O valor em milissegundos exibido ali representa só uma parte do atraso. |
| O som estala ou falha | Volte para **Rápido** ou escolha **Estável**. Aplique a mudança com volume baixo. |
| O final da nota some cedo | Reduza o Limiar do Hush. No P2, a proteção também pode reduzir a sustentação e encurtar os ecos. |

A proteção do P2 pode interromper um som agudo contínuo e forte. Ela não detecta todos os tipos de retorno. Consulte também os [cuidados com fones no manual do iRig 2](https://www.markertek.com/Attachments/Manuals/IKMultimedia/142930-Manual.pdf#page=7).

Se precisar de ajuda, [relate o problema](https://github.com/xandroalmeida/riffbox/issues/new) com o modelo do celular, a interface, o setup e o que aconteceu. Não é preciso provocar o apito de novo.
