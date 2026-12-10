# RG Trader Live — papel de parede animado para Android

Aplicativo Android do projeto RG Trader. Esta versão entrega um **papel de parede animado** com candles; ela não é um pacote MTZ e não altera, por si só, ícones, barra de status, tela de configurações ou outros componentes nativos do HyperOS.

## Identidade visual aprovada
- Marca RG Trader: RG em verde e Trader em branco.
- Paleta escura em azul/preto, com detalhes verdes.
- Candles verdes e vermelhos mantidos na animação.
- A imagem de referência armazenada na raiz do repositório deve ser usada como referência visual, preservando integralmente o rosto original da pessoa.
- Não inserir na arte estática textos ou elementos que o Android/HyperOS já apresenta dinamicamente, como hora, dia, operadora, cadeado e instrução de deslizar.

## Estrutura atual
- `app/src/main/java/com/rgtrader/live/MainActivity.java`: tela do aplicativo e ações para pré-visualizar/aplicar o wallpaper.
- `app/src/main/java/com/rgtrader/live/TraderWallpaperService.java`: serviço de papel de parede animado.
- `app/src/main/assets/RG_Trader_Candles_Animated.gif`: animação de candles.
- `app/src/main/assets/RG_Trader_Wallpaper_1080x2400.png`: imagem estática de fallback e prévia.
- `.github/workflows/android.yml`: compilação do APK pelo GitHub Actions.

## Requisitos de compilação
- Android Studio ou GitHub Actions.
- JDK 17.
- Android Gradle Plugin 8.9.2.
- Gradle 8.11.1.
- Android SDK Platform 35.

## Compilar pelo GitHub Actions
1. Abra a aba **Actions** deste repositório.
2. Selecione **Build RG Trader Live APK** (workflow `.github/workflows/android.yml`).
3. Clique em **Run workflow** e selecione a branch `main`.
4. Aguarde a execução terminar.
5. Na execução concluída, baixe o artefato **RG-Trader-Live-debug-apk**.
6. Extraia o ZIP e instale `app-debug.apk` no aparelho.

O workflow também é acionado em pushes e pull requests direcionados à branch `main`. O APK só estará disponível depois de uma execução bem-sucedida; não há APK pré-compilado neste repositório neste momento.

## Compilar localmente
1. Clone ou baixe o repositório.
2. Abra a pasta raiz no Android Studio.
3. Aguarde a sincronização do Gradle e a instalação dos componentes do SDK.
4. Execute **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. O APK de depuração deverá aparecer em `app/build/outputs/apk/debug/app-debug.apk`.

## Instalar e aplicar
Instale o APK no Xiaomi, abra **RG Trader Live**, toque em **VISUALIZAR E APLICAR ANIMAÇÃO** e confirme no seletor nativo de papel de parede. A disponibilidade de papel de parede animado na tela de bloqueio depende da versão da ROM/HyperOS e do launcher.

## Limitações e validação pendente
- O repositório contém o projeto-fonte, não um APK já compilado e validado.
- A reprodução do GIF usa `android.graphics.Movie`; compatibilidade, fluidez e consumo de bateria precisam ser testados no aparelho.
- A aplicação à tela de bloqueio depende do suporte do HyperOS.
- A imagem de referência está versionada no repositório. A arte PNG/GIF atual ainda precisa ser comparada visualmente com essa referência antes de afirmar que o rosto e a composição foram preservados. Não considerar essa etapa concluída sem inspeção da arte final.
- Este aplicativo não é um tema MTZ completo. A criação de um tema HyperOS instalável com ícones e componentes do sistema exige um pacote de tema separado, além deste wallpaper.
