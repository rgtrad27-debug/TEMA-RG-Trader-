# RG Trader Live — projeto Android

Aplicativo Android de papel de parede animado que utiliza o GIF de candles fornecido no pacote visual RG Trader.

## Versão do projeto
- Versão-fonte: 1.0.1 (ajuste de eficiência do serviço de wallpaper).
- A animação atualiza em aproximadamente 30 FPS enquanto o wallpaper está visível.
- Se o GIF não for carregado, a imagem estática é desenhada sem ciclo contínuo de atualização para reduzir consumo de CPU.

## O que foi preparado
- Aplicativo `RG Trader Live` com identidade visual escura e destaque verde.
- Serviço Android `WallpaperService` para reproduzir o GIF em loop.
- Prévia/aplicação pelo seletor nativo de papel de parede do Android.
- Prévia da arte estática dentro do aplicativo e botão opcional para aplicá-la.
- Imagem PNG usada como alternativa caso o decodificador GIF do aparelho não consiga abrir a animação.
- Ícone vetorial provisório RG em verde e branco.
- Wallpaper PNG estático e GIF animado mantidos em `app/src/main/assets/`.

## Compilar localmente
Requisitos: Android Studio, JDK 17, Android SDK Platform 35 e Gradle 8.11.1 (compatível com Android Gradle Plugin 8.9.2).

1. Extraia o ZIP.
2. Abra a pasta `RG_Trader_Live_Android` no Android Studio.
3. Aguarde a sincronização do Gradle e a instalação dos componentes do SDK, se solicitados.
4. Use **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. O APK de depuração deverá aparecer em `app/build/outputs/apk/debug/app-debug.apk`.

## Compilar pelo GitHub Actions (sem instalar Android Studio no computador)
O projeto inclui `.github/workflows/android-build.yml`. Envie a pasta para um repositório GitHub e abra a aba **Actions**. Execute **Build RG Trader Live APK** em **Run workflow**. Ao terminar, abra a execução e baixe o artefato `RG-Trader-Live-debug-apk`. O arquivo dentro dele será `app-debug.apk`. O workflow automatiza a compilação, mas a execução ainda precisa ser disparada em um repositório GitHub com Actions habilitado.

## Instalar e aplicar
Instale o APK no Xiaomi, abra **RG Trader Live**, toque em **VISUALIZAR E APLICAR** e confirme no seletor do Android. A opção de aplicar também à tela de bloqueio depende do suporte do HyperOS/launcher e pode não estar disponível para papéis de parede animados de terceiros.

## Estado e limitações
Este ZIP contém o projeto-fonte, os recursos e um workflow de compilação na nuvem. **Não é um APK compilado**: a compilação e o teste em aparelho ainda precisam ser feitos em um ambiente com Android SDK. O serviço usa `android.graphics.Movie` para decodificar o GIF e mantém o PNG carregado como alternativa. Se a animação não estiver disponível, evita atualizações repetidas desnecessárias. A reprodução, o consumo de bateria e a aplicação na tela de bloqueio precisam ser validados no Redmi Note 15 Pro 5G com a ROM instalada.

Este aplicativo não é um tema MTZ e não modifica ícones do sistema, barra de status, central de controle ou demais componentes nativos do HyperOS.
