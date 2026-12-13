# Orientações para trabalhar no Riffbox

## Produto

O Riffbox é uma pedaleira Android para guitarra, com entrada e saída pela mesma interface com fio. O músico precisa conseguir tocar em tempo real, comparar timbres e recuperar seus setups. Priorize a estabilidade do áudio, o controle do volume e a resposta ao toque.

Escreva em português do Brasil. O `README.md` é o manual de quem toca. Explique o que se ouve, onde tocar e como regular cada efeito. Coloque detalhes de arquitetura, compilação e medição em `desenvolvimento/README.md`.

## Mapa do projeto

- `app/src/main/cpp/board.hpp` implementa os efeitos e a ordem do sinal. `audio.cpp` liga o processamento ao AAudio e recebe os ajustes do Java. `feedback.hpp` trata o retorno em P2.
- Em `app/src/main/java/br/com/riffbox/`, `Patch.java` define os identificadores, valores, presets e formato salvo. `Native.java` declara os métodos JNI. `MainActivity.java` controla rotas de áudio, permissões, menus e armazenamento.
- `PedalArt.java` desenha carcaças e controles. `PedalView.java` trata gestos. `Rack.java` desenha painel, chaves, medidores e faders. As imagens estão em `app/src/main/res/drawable-nodpi/`.
- `TunerDialog.java` e `TunerMeter.java` exibem o afinador. `TunerInput.java` controla a captura, `PitchDetector.java` estima a frequência e `PitchTracker.java` estabiliza a leitura.
- `docs/` é o site público do GitHub Pages, servido diretamente da branch `main`. Use caminhos relativos para que os recursos funcionem sob `/riffbox/`.

## Áudio e compatibilidade

- Mantenha a leitura de entrada sem bloqueio no callback de saída. Faça alocações, abertura de dispositivos e preparação de tabelas antes de iniciar o fluxo. Evite locks, logs, espera ativa, arquivos e chamadas ao Java no callback.
- Preserve a verificação de entrada e saída da interface, o desligamento ao desconectar e a proteção automática em P2. Não faça o áudio retomar sozinho após uma interrupção de proteção. Verifique picos, realimentação e transições ao mudar o ganho ou a cadeia.
- Abrir o afinador inicia a captura. Mantenha a saída desligada durante a afinação e após fechar. O ganho automático do microfone serve apenas para análise. Teste notas fracas e a troca de cordas com `./tests/run.sh`.
- A duração do processamento no Mac e o tamanho do buffer de saída não medem a latência da guitarra até o fone. Indique quais testes foram simulados e quais usaram o equipamento real.
- Os identificadores dos 14 módulos são permanentes. A posição na cadeia é independente do ID. Mantenha o formato de `Patch.v` em sincronia com `riff::Patch` e o JNI. Ao adicionar campos, preveja a leitura de setups antigos, valores padrão e testes de migração. Preserve os ajustes pessoais ao atualizar presets de fábrica.
- Mantenha a aparência de equipamento físico e as áreas de toque alinhadas. Confira as miniaturas, os estados ligado e desligado e o visor de ajuste. No Stack, a chave e o LED ficam no painel acima dos alto-falantes.

## Verificação proporcional à mudança

Execute os comandos a partir da raiz. No macOS, os scripts locais usam JDK 17, Android SDK 35, Build Tools 35.0.0 e NDK 28.2.13676358.

| Mudança | O que conferir |
| --- | --- |
| Áudio ou setups | `./tests/run.sh` testa presets, migração, efeitos, sanitizadores e retorno simulado. |
| App Android | `./build.sh` gera e verifica `build/Riffbox.apk`. A alternativa Gradle é `./gradlew :app:assembleDebug`. |
| Arte e controles | Após recompilar, rode `./tests/preview.sh` com o Layoutlib do Android Studio no Mac. Examine `build/board.png` e as prévias individuais. |
| Manual e site | `node tests/manual.cjs --check`, `node --check docs/app.js` e `node --check docs/guia.js`. Confira no navegador em largura de celular e desktop. |

`tests/device-ui.sh` instala o APK e toca em posições específicas do Galaxy A21s. Use somente em um aparelho de teste autorizado, com o áudio desligado. `--installed` pula a instalação. Não execute o teste durante uma sessão de guitarra. Mantenha capturas com notificações ou informações pessoais fora do repositório.

## Manter o site e o manual em sincronia

1. Ajuste os dados de efeitos e presets em `docs/guia.js` conforme o comportamento real de `Patch.java` e `board.hpp`. Execute `node tests/manual.cjs` e confira o diff. As seções entre marcadores de geração no README são substituídas. Edite as demais seções diretamente.
2. Se a arte mudou, rode `./build.sh` e `./tests/preview.sh --manual`. Revise os WebP em `docs/img/`. Mantenha a versão indicada na galeria em `tests/Preview.java` coerente com o app.
3. Se os timbres mudaram, rode `./tests/run.sh` e os comandos abaixo. Eles aplicam os oito setups à mesma frase de guitarra sintetizada. Faça a comparação em volume baixo.

```sh
clang++ -O3 -std=c++17 tests/demos.cpp -o build/test/demos
build/test/demos < build/test/presets.txt
```

Teste a reprodução, pausa, troca de timbres, avanço e retorno nos 14 módulos. Confira as seis cordas e o movimento do ponteiro no simulador do site. Ele funciona sem solicitar acesso ao microfone. Verifique o link do manual e o destino do botão de download.

## Publicação

Antes de entregar uma versão, confira `git status`, `git diff --check`, a versão em `app/build.gradle` e os argumentos de versão em `build.sh`. O projeto é público. Mantenha chaves, credenciais, dados de usuários, arquivos de compilação e APKs fora do histórico. Publique binários autorizados pelo GitHub Releases e confirme a assinatura e o SHA-256. Identifique builds de desenvolvimento como versões de teste e preserve o aviso sobre microfonia no site, no manual e na release.
