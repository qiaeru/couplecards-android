# Couplecards for Android: specification

Native Android version of [Couplecards](https://github.com/qiaeru/couplecards) for one couple on one phone. It keeps the player side of the web app and drops everything that exists because of the server: accounts, sign-in, administration, sync.

The web app is the reference for behavior and look. When this document and the web app disagree on a player-facing behavior, the web app wins and this document gets fixed. Paths below starting with `web:` point into the `couplecards` repository.

## Product rules

- **One device, no account.** The app opens straight on the Home screen. There is no sign-in, no user, no admin.
- **No network.** The manifest declares no `INTERNET` permission. No analytics, no crash reporter, no Google Play Services, no Firebase. Everything the app needs ships in the APK.
- **Free-software friendly.** Every dependency is open source and available on Maven Central or Google Maven, so the app can ship on F-Droid and IzzyOnDroid. Distribution order: GitHub Releases (also installable and updated through Obtainium) and IzzyOnDroid first, F-Droid next, Google Play later.
- **Five languages:** French (source of truth for wording), English (fallback), German, Italian, Spanish.
- **Content.** Rare (foil) cards are explicitly sexual. Store listings declare it (the NSFW anti-feature on F-Droid and IzzyOnDroid, the matching content rating on Play).

## The deck

- Source: `web:data/cards.<locale>.json`, one file per locale, each `{ version, cards: [{ id, pile, foil, emoji, title, description }] }`. 158 cards today: `home` 80 (20 foil), `outdoor` 78 (8 foil).
- The deck is read-only in the app. `scripts/sync-cards.sh` copies the JSON files from a pinned `couplecards` release tag into `app/src/main/assets/cards/` and records the tag. New cards reach the app when the tag is bumped.
- A card's text resolves in the app's language, then English, then any available locale (same chain as `getCardText` in `web:public/js/core/sync.js`).
- Each card has an `emoji` slug naming a Fluent UI Emoji (Color 3D) icon. A card without one uses `house` (home) or `city` (outdoor). The SVGs live in `web:public/icons/emoji/`. Android cannot render their gradients as vector drawables, so the sync script rasterizes each used slug to WebP at build-time size and ships those.

## Player state

Stored locally, survives restarts, never leaves the device. Backed up by Android Auto Backup unless the user opts out at system level.

- **Bans:** set of card ids, each with the time it was banned.
- **History:** newest first, capped at 500 entries. Entry: `{ id (UUID), cardId, action: "returned" | "banned", drawnAt }`.
- **Settings:** vibrations on/off (default on), sound effects on/off (default on). Language uses the Android per-app language setting (`AppCompatDelegate.setApplicationLocales`), not a custom store.
- A card id present in state but gone from the deck (removed upstream) is kept in history and shown as "(card removed)".

## Draw rules

Mirror of `drawRandom` and `startDraw` (`web:public/js/core/sync.js`, `web:public/js/features/deck/draw.js`). Write these as pure Kotlin with unit tests.

1. Pool = cards of the chosen pile that are not banned. Empty pool: no draw, show "No more cards in this pile", stay on Home.
2. Recent exclusion: drop the ids of the last N history entries of that pile (N = 3 for home, 5 for outdoor). If that empties the pool, use the unfiltered pool.
3. Weighted pick: a standard card weighs 1, a foil card 0.3.
4. After the reveal the player chooses:
   - **Return to the pile** (button, swipe right, or keyboard right arrow): history entry `returned`, back to Home, plain toast (no Undo: nothing changed worth undoing).
   - **Ban** (button, swipe left, or keyboard left arrow): ban the card, history entry `banned`, back to Home, toast with Undo (unbans and removes the entry).
   - **Draw another from the same pile**: history entry `returned` for the current card, then a new draw from the same pile.
5. Inactivity: after 30 minutes without interaction on a revealed card, go back to Home with a toast. The screen stays awake while a card is shown.

## Screens

Home is the root screen. The bottom navigation mirrors the web app: Rules, Collection, History, Settings. On a phone held sideways the same bar stands on the left edge and the screen headers slim down, so the content keeps the height. Each of those screens has a back button to Home, and the system Back gesture also returns to Home. The Draw screen is full screen, without the bottom bar.

- **Home.** Two piles, "Home" and "Outdoor", each showing `remaining / total` (remaining excludes banned). A pile with 1 or 2 cards left shows "Almost empty". A pile at 0 is disabled, with a notice explaining every card is banned and a "Restore cards" button that opens Collection on the Banned filter. Tapping a pile plays a short launch animation (380 ms), then opens Draw.
- **Draw.** The reveal choreography (see below), the card, then three actions: Ban, Draw another, Return to the pile. Swipe gestures with labels fading in as the card moves. Tilt follows the finger and the phone's orientation. Preview mode (opened from History or Collection) shows a discovered card without the reveal and with Ban or Restore instead of the draw actions.
- **History.** Entries grouped by Today, Yesterday, This week, This month, Older. Stats line: "N draws · M banned" (plural forms). Filters: All, Home, Outdoor, Returned, Banned. Tapping an entry opens the card preview.
- **Collection.** Grid of the whole deck. A card is discovered once it appears in history. Undiscovered tiles show "?". Counter "X / Y cards discovered" with a progress bar, scoped to the active filter. Filters: All, Home, Outdoor, Rare, Banned, Undiscovered. Search over title and description of discovered cards only. Tapping a discovered tile opens the preview.
- **Settings.** Language (5 options, with flags), Theme (Dark, Light, Auto), Vibrations, Sound effects, Reset my data (confirmation, erases history and bans), About (source code link, licenses), the version as a footer. Dialogs use the app's parchment tile, not Material's.
- **Rules.** A guided tour over Home, not a screen: the room dims, a gold ring lights each part in turn (each pile, both piles, the navigation) and a bubble explains it, with the `rules.*` and `tutorial.*` strings of the web locales. It opens once on the first launch and again from the Rules tab.

## Look and motion

The look is the product: the ornate card with its frame, the foil shimmer on rare cards, the pile glows, the gold dust and the full reveal choreography. Do not flatten or simplify it. Reference: `web:public/css/cards.css`, `web:public/css/themes.css`, `web:public/js/features/deck/draw.js`, `web:public/js/features/deck/tilt.js`, and the captures in `web:docs/assets/`.

- Auto theme by default (follows the system), plus Light and Dark, colors taken from the web design tokens. The cards, piles, Draw and Preview screens follow the theme too: their light palette (`CardPalette`) mirrors the card tokens of the web app. No Material You dynamic colors: they would replace the gold and pink that make the look. No Material You dynamic colors: they would replace the gold and pink that make the look.
- Fonts: Fraunces (titles) and Inter (text), both OFL, bundled from `web:public/fonts/`.
- Reveal timings (`web:public/js/config.js`): enter 700 ms, charge 1900 ms with converging gold dust, climax 500 ms, flip 700 ms with a light streak, then landing shockwaves and ember fallout, text cascade, card floating over its shadow, ambient dust drifting beside the card. Pile glow: `#ffb47a` home, `#8ab4ff` outdoor.
- Halve particle counts on phones with 4 cores or fewer.
- Reduced motion (system "Remove animations"): short fade and flip only, no particles, no float.
- Vibration patterns (ms): pile tap 20, reveal [30, 40, 60], return 25, ban [20, 40, 20], redraw 15, swipe threshold 8.
- Sounds are synthesized, not shipped as files (`web:public/js/ui/sound.js`): draw, reveal (distinct for foil), ban, return, redraw.
- Animate with `graphicsLayer` transforms and alpha. Particles are drawn on a `Canvas`, not as one composable each.

## Accessibility

- Every action reachable without gestures (buttons for ban, return, redraw).
- TalkBack announces the drawn card ("Card drawn: title. description").
- Touch targets at least 48 dp. Text scales with the system font size.

## Tech stack

- Kotlin, Jetpack Compose, Material 3 as a base, heavily themed.
- Navigation 3.
- State: one JSON document through DataStore with kotlinx.serialization.
- Per-app language: AppCompat 1.7 `setApplicationLocales` with `autoStoreLocales`.
- minSdk 26, targetSdk 37. R8 enabled on release.
- Tests: JUnit for the draw rules and the state store, Compose UI tests for the main flows.

## Milestones

1. **Core.** Card sync script, deck loading, state store, draw rules, settings, unit tests. No real UI yet.
2. **Screens.** All screens with plain styling, navigation, the five languages, accessibility.
3. **Look and reveal.** Theme, fonts, emoji art, the ornate card, foil shimmer, the full reveal choreography, tilt and swipe, sounds, vibrations.
4. **Release.** App icon, signing, GitHub Actions build, README, CREDITS, privacy note, fastlane metadata for F-Droid and IzzyOnDroid, first GitHub release.

## Releases and updates

GitHub Releases are the primary channel, and they must work with [Obtainium](https://github.com/ImranR98/Obtainium), which installs and updates apps straight from a repository's releases.

- One GitHub Release per version, tagged `vX.Y.Z`, never marked as a pre-release, with exactly one universal APK attached, named `couplecards-X.Y.Z.apk`. No AAB or second APK in the assets, so Obtainium never has to ask which file to pick.
- `versionName` equals the tag without the `v`, and `versionCode` grows with every release (`X * 10000 + Y * 100 + Z`).
- Every release is signed with the same key. A new key would force every user to uninstall the app and lose their history and bans. The key stays off the repo and is backed up by the owner.
- Builds are reproducible (pinned toolchain, no build timestamps in the APK), so F-Droid can publish the developer-signed APK and an install from GitHub, Obtainium, IzzyOnDroid or F-Droid updates from any of the others.
- The README carries an "Add to Obtainium" link next to the release download.
