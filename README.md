# Play Fun Reversed

Player de IPTV **Xtream Codes** em **Kotlin Multiplatform + Compose Multiplatform**
(Android + iOS). Código 100% original — implementa o protocolo aberto Xtream Codes,
o mesmo que o app analisado usa. Nenhum código ou asset do app original foi copiado.

## O que já funciona (estrutura base)

- **Login** no painel (URL do servidor + usuário + senha), salvo entre sessões.
- **Cliente Xtream** (`XtreamClient`) com as ações: `get_live_categories`,
  `get_live_streams`, `get_vod_categories`, `get_vod_streams`,
  `get_series_categories`, `get_series`, `get_series_info`, `get_short_epg`.
- Montagem das URLs de stream: `/live/...`, `/movie/...`, `/series/...`.
- **UI** com abas Ao Vivo / Filmes / Séries, chips de categoria e grade de pôsteres.
- **Player** nativo: ExoPlayer (Android) e AVPlayer (iOS).

## Estrutura

```
composeApp/src/
  commonMain/   -> lógica + UI compartilhada (Xtream, modelos, telas Compose)
  androidMain/  -> entrada Android, ExoPlayer, SharedPreferences
  iosMain/      -> entrada iOS, AVPlayer, NSUserDefaults
iosApp/         -> projeto Swift (precisa do Xcode/Mac)
```

## Como abrir e rodar (Android)

1. Abra a pasta no **Android Studio** (Ladybug ou mais novo).
2. Deixe o Gradle sincronizar (baixa dependências na primeira vez).
3. Se der erro de JDK: **Settings → Build, Execution → Build Tools → Gradle →
   Gradle JDK** e escolha **JDK 17 ou 21** (o JDK 25 embutido pode ser novo demais
   para o Gradle 8.11).
4. Rode a config **composeApp** num emulador ou no celular.

> Primeiro `gradlew` pela linha de comando precisa do `gradle-wrapper.jar`. O
> Android Studio gera/baixa isso sozinho ao sincronizar. Para CLI, rode depois
> `./gradlew :composeApp:assembleDebug`.

## iOS

O código iOS está pronto (`iosMain` + `iosApp/`), mas **compilar iOS exige um Mac
com Xcode** — não dá para gerar o `.ipa` no Windows. No Mac:

1. Gere o framework: `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`.
2. Abra `iosApp/` no Xcode, adicione o framework `ComposeApp` e rode.
   (O jeito mais fácil é recriar o projeto pelo wizard **Kotlin Multiplatform** do
   Android Studio e colar as pastas `commonMain`/`iosMain` — ele gera o `.xcodeproj`
   já configurado.)

## Próximos passos (ainda não feitos)

- Detalhe de série (temporadas/episódios) e play de episódio.
- Busca, "Minha lista", EPG na tela, controle de conteúdo adulto (PIN).
- Enriquecer com pôster/sinopse do TMDB (como o app original faz).

## Aviso

Use apenas com painéis/assinaturas que são seus. O app é só um player; ele não
fornece nenhum conteúdo nem servidor.
