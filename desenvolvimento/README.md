# Riffbox para colaboradores

[Voltar ao manual do músico](../README.md)

## Afinador da versão 1.4

O botão **Afinar** interrompe o AAudio e abre apenas a entrada em `TunerInput.java` por meio de `AudioRecord`. O app solicita o microfone interno ou a interface selecionada e confere a [rota efetiva do Android](https://developer.android.com/reference/android/media/AudioRouting#getRoutedDevice()) antes de analisar cada bloco. Ao trocar de entrada no painel, a nova captura aguarda a liberação da anterior. Uma mudança inesperada de rota interrompe a análise. Fechar a tela encerra a captura e mantém o áudio dos pedais desligado.

`PitchDetector.java` filtra o sinal, reduz a taxa por um fator de quatro e procura picos da função de diferença quadrática normalizada a cada 32 ms. A janela usa 96 ms no iRig e até 160 ms no microfone. No microfone, o filtro de graves e o ganho automático limitado a 64× atuam só na análise. A detecção exige periodicidade mais forte para adquirir uma nota do que para seguir sua queda de volume. O ganho digital também amplifica ruído e não recupera detalhes ausentes na entrada.

`PitchTracker.java` suaviza o desvio em semitons, confirma as trocas de corda e conserva a estimativa por até 320 ms sem sinal válido. O ponteiro usa uma constante de tempo de 125 ms. A indicação verde aceita desvios arredondados de até três cents. `tests/TunerTest.java` e `tests/TunerDecayTest.java` testam notas sintetizadas, ataques fracos, decaimento, oscilações, ruído, silêncio e canal direito em 44,1 e 48 kHz. A precisão com cordas reais e o roteamento físico exigem testes no aparelho.

## Proteção de retorno da versão 1.3

A proteção entra automaticamente quando o Android identifica o conector P2 com microfone (TRRS). Confira a identificação em **Áudio**. Se ocorreu um apito, mantenha os fones fora dos ouvidos e o volume físico no mínimo na primeira verificação. Pare o áudio antes de conectar ou remover os cabos. O [manual do iRig 2, página 7](https://www.markertek.com/Attachments/Manuals/IKMultimedia/142930-Manual.pdf#page=7) também alerta para a possibilidade de realimentação com fones.

No P2, a saída é limitada a 0,20 de escala digital e a oito vezes o pico recente de entrada antes do ganho. A proteção não adiciona buffers. A entrada de um setup tem uma rampa de 90 ms e a transição de bypass dura 25 ms. O volume e a sustentação podem diminuir em timbres de alto ganho ou com repetições longas. Em USB, o limite adicional e o detector de apitos ficam fora do caminho do sinal.

Um tom intenso e quase senoidal, acima de 1,5 kHz e estável por cerca de 130 ms, pode interromper o áudio. É necessário ligar manualmente após a interrupção. O detector pode reagir a harmônicos sustentados ou deixar passar retornos de outras frequências. O limite digital não determina o volume acústico do fone. Se o apito voltar, pare o áudio.

O teste `tests/feedback.cpp` simula um retorno atrasado da saída para a entrada e verifica o comportamento ao ativar o Fuzz e trocar de setup. Os resultados são de simulação. A validação do caminho físico depende do celular, da interface e dos fones.

## Instalar no Samsung conectado ao Mac

Com o aparelho desbloqueado e a depuração USB autorizada para este Mac, abra `Instalar.command` no Finder ou execute `./Instalar.command` nesta pasta. O instalador usa o único dispositivo físico USB conectado, instala `build/Riffbox.apk` e abre o app. A opção de atualização do ADB preserva os setups de uma instalação com a mesma assinatura. O APK tem assinatura local de desenvolvimento.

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
