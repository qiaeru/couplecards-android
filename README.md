# Couplecards for Android

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)
[![Release](https://img.shields.io/github/v/release/qiaeru/couplecards-android)](https://github.com/qiaeru/couplecards-android/releases/latest)

Couplecards is a deck of activity cards for couples who want to break the routine. Pick a pile, draw a card, and do what it says, or put it back. This is the Android version: one couple, one phone, no account and no internet connection.

The deck has two piles. "Home" holds things to do at home, "Outdoor" things to do outside. Some cards are rare: they're spicier, come up less often, and shimmer when they're revealed.

> [!WARNING]
> The rare cards are explicitly sexual. The app is meant for adults.

| Home | Draw | Collection |
| :--: | :--: | :--: |
| <img src="./docs/assets/home.png" width="260" alt="The home screen with the Home and Outdoor piles"> | <img src="./docs/assets/reveal.webp" width="260" alt="A card from the Outdoor pile charging with gold dust, flipping over and revealing its activity"> | <img src="./docs/assets/collection.png" width="260" alt="The Collection showing discovered cards as small card fronts, one rare and one banned"> |
| *Two piles, one tap* | *The reveal* | *Every card found so far* |

## Install

Couplecards runs on Android 8.0 and later.

Download `couplecards-X.Y.Z.apk` from the [latest release](https://github.com/qiaeru/couplecards-android/releases/latest) and open it on your phone. Android asks once for permission to install apps from your browser or file manager.

To get each new version as soon as it's published, [add Couplecards to Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/qiaeru/couplecards-android) instead. Listings on IzzyOnDroid and F-Droid are planned.

Every release is signed with the same key, so an update installs over the previous version and keeps your history and bans. The certificate's SHA-256 fingerprint is:

```text
D9:82:71:2F:72:56:73:86:59:0D:D2:05:CC:F1:CD:B2:E6:12:9F:05:22:12:A3:8E:09:EE:FE:D7:AF:74:F2:42
```

[AppVerifier](https://github.com/soupslurpr/AppVerifier) can check a downloaded APK against it.

## How to play

1. Tap the Home or Outdoor pile. The top card lifts, gathers light and flips over.
2. Read it together. Do it now, later, or never.
3. Return it to the pile so it can come back another day, or ban it if it isn't for you. You can also swipe the card: right to return it, left to ban it.

A banned card leaves the draws for good, until you restore it from the Collection. The Collection keeps every card you've drawn, with a counter of how many you've found, and the History lists each draw with what you decided. The Rules tab replays a short guided tour of the app, which also opens on the first launch.

Couplecards speaks French, English, German, Italian and Spanish. It follows your phone's language, and you can pick another one in Settings or in Android's per-app language settings.

## Privacy

The app asks for no permission besides vibration. It has no internet permission, so it can't send anything anywhere: no account, no analytics, no ads, no crash reports.

Your bans, history and settings live in the app's private storage on the phone. If Android backup is turned on in your system settings, Android includes them in your device backup like any other app's data. Uninstalling the app or using Settings > Reset my data deletes them.

## Build from source

You need JDK 21 and the Android SDK with platform `android-37.2` and build tools 37.0.0. Then, from the repository root:

```sh
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. [CONTRIBUTING.md](./CONTRIBUTING.md) covers the checks, the project layout and how the deck is synced from the web app, and [docs/releasing.md](./docs/releasing.md) covers signed releases.

## Related

Couplecards started as a [self-hosted web app](https://github.com/qiaeru/couplecards) with accounts and an admin panel. The Android app keeps its player side and its look, and takes its deck from it.

## License

MIT, see [LICENSE](./LICENSE). The fonts, emoji and libraries the app ships are listed with their licenses in [CREDITS.md](./CREDITS.md).
