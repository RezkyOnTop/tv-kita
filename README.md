# TV Kita

An Indonesian TV player for Android TV and Android set-top boxes. Channels are bundled with the app, so it works without a login, a manual playlist, or initial setup.

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Media3](https://img.shields.io/badge/Media3-1.4.1-4285F4?logo=android&logoColor=white)](https://developer.android.com/media/media3)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

<p align="center">
  <img src="docs/screenshots/home.png" width="68%" alt="TV Kita channel list on Android TV" />
</p>

## Why this exists

Many IPTV players ask for a playlist, an account, or other configuration before playback. TV Kita is built for a living-room box: open the app, pick a channel with the remote, and watch. The channel list refreshes from public playlists on launch, and backup URLs take over when the primary stream fails.

## Features

- 30 bundled channels: 19 national channels and 11 regional TVRI channels.
- Automatic refresh from [iptv-org](https://github.com/iptv-org/iptv) and [dhanytv](https://github.com/dhasap/dhanytv) when the app opens.
- Backup URLs for every channel, tried automatically when the primary stream fails.
- Local favorites.
- D-pad controls: OK to select, up/down to change channel during playback, BACK to return.
- Launcher entries for the normal app drawer and Leanback.
- No ads, accounts, or analytics.

## Install

1. Install the APK on the set-top box or TV.
2. Open TV Kita. The channel list appears without any playlist input.
3. Select a channel with the OK button.
4. During playback, press up or down to change channel, and BACK to return to the list.
5. Press the star on a channel card to add or remove a favorite. A long press on the card does the same.

Install over ADB:

```bash
adb install -r app-debug.apk
```

## Screenshots

| Playback | Settings |
| --- | --- |
| ![TV Kita playing TVRI DKI Jakarta](docs/screenshots/player.png) | ![TV Kita settings screen](docs/screenshots/settings.png) |

## Build

Requirements:

- JDK 17.
- Android SDK with platform 35 and matching build tools.
- `ANDROID_HOME` or a `local.properties` file pointing to the SDK.

Run the unit tests and build a debug APK:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

For a release build, add `keystore.properties` at the project root. The file is ignored by Git:

```properties
storeFile=/path/keystore.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then run:

```bash
./gradlew :app:assembleRelease
```

Without `keystore.properties`, the release task still runs and produces an unsigned APK.

## How it works

1. On launch, the app loads the bundled `channels.json` plus any cached backup URLs from `SharedPreferences`, then shows the channel list.
2. A background refresh downloads two public M3U playlists, parses them, and matches channel names after normalization. Normalization lowercases names and drops punctuation and quality labels such as HD or 1080p.
3. Matching URLs are added as backups, up to five per channel. Bundled channels are never removed.
4. The merged list is cached. During playback, ExoPlayer tries the primary URL, then each backup in order.
5. `User-Agent` and `Referer` headers from the playlist are passed to the player.

The full data flow and module map are in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Project layout

```text
app/src/main/java/id/rezky/tvkita/
├── data/     channel models, M3U parser, name matching, cache, favorites
├── player/   ExoPlayer wrapper and URL fallback
├── ui/       home, player, settings, theme
└── MainActivity.kt
```

Unit tests live in `app/src/test/java/id/rezky/tvkita/` and cover the parser, name matching, merger, repository, and ViewModel.

## Limitations

- Streams come from public sources and can change or go offline at any time. Backup URLs help, but they do not guarantee availability.
- There is no EPG, VOD, catch-up, download, or cast support.
- Some sources still use HTTP, so the app allows cleartext traffic.
- Picture quality and playback stability depend on the source and the local network.

## Privacy

TV Kita has no account system and sends no usage data. Favorites and the channel cache stay on the device. Outbound connections go only to the playlist update URLs and the stream hosts being played.

## License and disclaimer

The source code is available under the [MIT license](LICENSE). The app does not host or broadcast any channel; it only plays public URLs provided by third parties. Broadcast rights remain with each station or rights holder. Use it for personal viewing.

Playlist sources: [iptv-org](https://github.com/iptv-org/iptv) and [dhanytv](https://github.com/dhasap/dhanytv). TVRI streams come from TVRI's official service.
