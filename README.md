# Riffbox

Pedaleira para Android 9 ou superior. A entrada da guitarra passa por 14 módulos em série e volta pelos dois canais da mesma interface. O processamento acontece no celular, sem internet ou gravação em arquivo.

## Proteção de retorno da versão 1.3

A proteção entra automaticamente quando o Android identifica o conector P2 com microfone (TRRS). Confira a identificação em **Áudio**. Se ocorreu um apito, mantenha os fones fora dos ouvidos e o volume físico no mínimo na primeira verificação. Pare o áudio antes de conectar ou remover os cabos. O [manual do iRig 2, página 7](https://www.markertek.com/Attachments/Manuals/IKMultimedia/142930-Manual.pdf#page=7) também alerta para a possibilidade de realimentação com fones.

No P2, a saída é limitada a 0,20 de escala digital e a oito vezes o pico recente de entrada antes do ganho. A proteção não adiciona buffers. A entrada de um setup tem uma rampa de 90 ms e a transição de bypass dura 25 ms. O volume e a sustentação podem diminuir em timbres de alto ganho ou com repetições longas. Em USB, o limite adicional e o detector de apitos ficam fora do caminho do sinal.

Um tom intenso e quase senoidal, acima de 1,5 kHz e estável por cerca de 130 ms, pode interromper o áudio. É necessário ligar manualmente após a interrupção. O detector pode reagir a harmônicos sustentados ou deixar passar retornos de outras frequências. O limite digital não determina o volume acústico do fone. Se o apito voltar, pare o áudio.

O teste `tests/feedback.cpp` simula um retorno atrasado da saída para a entrada e verifica o comportamento ao ativar o Fuzz e trocar de setup. Os resultados são de simulação. A validação do caminho físico depende do celular, da interface e dos fones.

## Painel da versão 1.2

A chave vermelha liga e desliga o áudio. O medidor acima do status usa o pico de entrada informado pelo motor de áudio. Toque no visor superior para trocar de setup, no inferior para ajustar o efeito selecionado e no botão Áudio para configurar a interface. Arraste o controle metálico ao lado de VOL para ajustar a saída geral. Nos menus, as luzes âmbar indicam a seleção ativa.

## Novidades da versão 1.1

Cada módulo tem sua própria carcaça e disposição de controles. O **Hot Glass** é o cabeçote com três válvulas iluminadas. Toque na grade ou na chave POWER para ativar o pré. Ajuste ganho e master para controlar a saturação e o nível de saída. Graves, médios e agudos oferecem ±12 dB em 115 Hz, 750 Hz e 3,3 kHz. A presença ajusta o brilho do estágio de saída. A posição central das três bandas mantém a resposta da versão 1.0.

A ordem padrão é Fuzz → Wah → Compressor → Overdrive → Distorção → Gate → Pré → Phaser → Flanger → Chorus → Tremolo → Delay → Reverb → Caixa. No preset **Fuzz de garagem**, o Phaser vem antes do pré. Os setups pessoais conservam a ordem gravada. Para aplicar a nova sequência a um setup antigo, abra **Ordem**, toque em **Ordem padrão** e salve o resultado.

Toque no apoio de borracha do RIOT ou do VOODOO para ativar o efeito. No VOODOO, deslize nesse apoio para abrir e fechar o wah manualmente. Os controles Auto e Pico regulam a sensibilidade e a ressonância. O mostrador do compressor e as bobinas de fita são elementos gráficos estáticos.

## Instalar no Samsung conectado ao Mac

Com o aparelho desbloqueado e a depuração USB autorizada para este Mac, abra `Instalar.command` no Finder ou execute `./Instalar.command` nesta pasta. O instalador usa o único dispositivo físico USB conectado, instala `build/Riffbox.apk` e abre o app. A opção de atualização do ADB preserva os setups de uma instalação com a mesma assinatura. O APK tem assinatura local de desenvolvimento.

## Primeiro uso

1. Conecte a guitarra à interface e o fone ou cubo à saída que recebe o sinal processado do celular. Em interfaces com seletor FX/THRU, selecione FX. Comece com o volume físico baixo.
2. Conecte o iRig ao celular. Para o iRig analógico o Android precisa detectar um headset com microfone. Adaptadores apenas de saída não funcionam. Para iRig digital a entrada e a saída USB precisam aparecer como áudio do mesmo dispositivo. O app recusa rotas internas e Bluetooth.
3. Toque em **Ligar** e permita o acesso ao microfone. Se o som estiver fraco, ajuste primeiro o nível na interface e depois o ganho em **Áudio**. Se aparecer **PICO!**, diminua o ganho físico. Caso o sinal USB esteja apenas no canal direito, marque a opção de canal direito.
4. Deslize na horizontal para trocar de pedal. Arraste os botões na vertical. Toque na chave cromada ou mantenha uma miniatura pressionada para ligar ou desligar o efeito. Toque no nome abaixo do pedal para abrir os controles de precisão.
5. Em **Ordem**, o primeiro módulo recebe o sinal da guitarra. As setas mudam a posição e o nome alterna o bypass. Experimente deixar **CAB** ligado com fone e desligado com um cubo de guitarra.
6. Abra o seletor no topo para acessar os oito setups iniciais. **Salvar** guarda uma cópia com nome, ordem, controles, estados, volume e ganho. Para substituir um setup pessoal, use o mesmo nome e confirme. Para excluir, segure o nome na lista. O asterisco após o nome indica alterações. O último estado de edição também é recuperado ao reabrir o app.
7. **Parar** fecha os fluxos de áudio. O app mantém a tela acesa ao tocar e para ao sair da tela ou remover a interface.

## Latência

Em **Áudio**, comece com dois blocos. Tente um bloco se o som estiver estável. Se houver estalos ou o contador de falhas aumentar, volte para dois ou quatro. Aplique a troca com volume baixo, pois o app reabre os fluxos. O valor em ms na tela representa só o buffer de saída. Para medir o atraso completo, grave simultaneamente uma referência do sinal de entrada e a saída do iRig em canais separados de outro dispositivo. Use o setup direto, compare os transientes e divida a diferença em amostras pela taxa da gravação. Repita com seu setup de uso.

O motor C++ usa [AAudio](https://developer.android.com/ndk/guides/audio/aaudio/aaudio) com preferência por modo exclusivo e baixa latência, taxa de saída escolhida pelo sistema e captura na mesma taxa. O callback de saída lê a entrada sem bloquear. Os buffers e as curvas de saturação são preparados antes da execução. A troca de setup usa uma breve atenuação para evitar cliques. O tempo do pedal de delay regula as repetições, mantendo o sinal direto.

## Modelos

- Gate por envelope, compressor de ganho variável e wah por filtro de estado variável com posição manual e sensibilidade à palhetada.
- Fuzz com dois estágios e polarização variável. Overdrive com ênfase de médios, sinal direto e diodos na realimentação. Distorção com diodos em derivação.
- O Hot Glass tem dois estágios de triodo. A curva estática resolve a reta de carga de uma 12AX7 com o [modelo de Norman Koren](https://www.normankoren.com/Audio/Spice_preamp_2.html), alimentação virtual de 285 V e resistência de placa de 100 kΩ. A simulação inclui acoplamento entre estágios, compressão dinâmica e controle de presença. Os quatro módulos não lineares usam sobreamostragem de 4×.
- A caixa combina filtros de ressonância, médios e corte de agudos. O phaser usa seis filtros passa-tudo. Flanger e chorus usam atrasos fracionários modulados. Tremolo, eco com realimentação filtrada e reverb de filtros em pente e difusores completam a cadeia.

Os modelos são aproximações digitais. A resposta de um pedal comercial específico e a latência física no conjunto Samsung/iRig ainda precisam de comparação instrumental.

## Desenvolvimento

- Abra a pasta no Android Studio ou execute `./gradlew :app:assembleDebug` com JDK 17, SDK 35 e NDK 28.2.13676358.
- O caminho usado para gerar o APK neste Mac foi `./build.sh`. Ele usa diretamente JDK 17, Build Tools 35.0.0 e o NDK, sem daemon Gradle.
- `./tests/run.sh` testa os setups, a serialização, os efeitos, o tempo do eco e os limites de saída. Inclui testes com AddressSanitizer e UndefinedBehaviorSanitizer no Mac.
- `./tests/preview.sh` renderiza os 14 módulos com o Layoutlib do Android Studio instalado neste Mac. A galeria fica em `build/board.png` e as prévias individuais em `build/pedal0.png` até `build/pedal13.png`. São renderizações do componente gráfico.
