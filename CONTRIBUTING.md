# Contributing

Bug reports and pull requests are welcome. For anything bigger than a fix, open an issue first so we can agree on the change before you spend time on it.

## Ground rules

These keep the app installable from F-Droid and IzzyOnDroid, and they aren't negotiable:

- No `INTERNET` permission, and no other permission beyond vibration without a discussion first.
- No Google Play Services, Firebase, analytics, ads or crash reporter, and no dependency that isn't open source and published on Maven Central or Google Maven.
- Every card, font and image ships inside the APK.

The ornate card, the foil, the glows and the reveal choreography reproduce the [web app](https://github.com/qiaeru/couplecards) closely, and they matter as much as any feature: a change that flattens them won't be merged. When you touch a screen, compare it with the same screen of the web app side by side.

[docs/spec.md](./docs/spec.md) describes every product rule. Where it and the web app disagree on what a player sees, the web app is right and the spec gets fixed.

## Setup

You need:

- JDK 21. Gradle picks it up from `JAVA_HOME` or from `org.gradle.java.home` in `~/.gradle/gradle.properties`.
- The Android SDK with platform `android-37.2` and build tools 37.0.0, located by `ANDROID_HOME` or by `sdk.dir` in a `local.properties` file at the repository root.
- An emulator or a phone on Android 8.0 or later to try the app.

Then `./gradlew installDebug` builds the debug app and installs it on the connected device.

## Checks

Run this before opening a pull request. CI runs the same tasks plus a release build:

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

Lint reports one accepted warning, `ObsoleteSdkInt`, on `mipmap-anydpi-v26`: the build doesn't pick up the launcher icon from a folder without the version suffix.

## Project layout

The code lives under `app/src/main/kotlin/com/qiaeru/couplecards/`:

- `deck/` loads the cards from `assets/cards/` and resolves their text in the app's language.
- `draw/` picks the next card from a pile.
- `state/` stores bans, history and settings with DataStore.
- `ui/` holds the screens, one package per screen, plus `card/` (the card faces), `common/` (shared components and theme tokens), `feedback/` (sounds, vibration, reduced motion) and `navigation/`.

Unit tests mirror that layout in `app/src/test/`.

## The deck

The cards come from the web app's repository, at the release tag written in `scripts/cards-tag`. To pick up new cards, put the new tag in that file and run:

```sh
scripts/sync-cards.sh
```

The script downloads the deck in every language into `app/src/main/assets/cards/` and rasterizes the Fluent UI Emoji the cards use into `app/src/main/assets/emoji/`, since Android vector drawables can't render their gradients. It needs `curl`, Python 3 and ImageMagick built with librsvg. Commit the tag and the synced files together.

The card texts are translated in the web app, not here. Fix a card's wording there, then sync.

## Translations

Interface strings live in `app/src/main/res/values*/strings.xml`: English in `values/`, the others in `values-fr/`, `values-de/`, `values-it/` and `values-es/`. French is the reference wording, and every string must exist in all five files. The store listings in `fastlane/metadata/android/` follow the same five languages.

## Commits

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/) (`feat:`, `fix:`, `docs:` and so on), in English, with one concern per commit. User-facing changes get a line under `[Unreleased]` in [CHANGELOG.md](./CHANGELOG.md).
