# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.2.1] - 2026-12-08

### Changed

- The Collection search ignores accents: "ete" finds "été".
- Home, the draw screen, History and the Collection do less work on each frame, which saves battery.

### Fixed

- With a larger system font, the Couplecards logo mark grows with its name.
- Banning or restoring a card from its preview plays the same sound as on the draw screen.
- Closing a card preview, or going back, takes its Undo message away with it.
- The floating emoji beside the piles no longer jump once an hour.
- The text of a drawn card appears line by line again, as on the web, instead of all at once.
- The sparkles of a rare card turn back as they fade, as on the web.
- "Draw another" on a pile down to its last card replays the reveal and brings the buttons back, instead of leaving none.
- A tap while a card slides back to the center no longer leaves it tilted.
- The draw buttons hide as soon as a swipe sends the card away.
- The chosen pile no longer jumps back into view while the draw screen fades in.
- TalkBack no longer reads the decorative cross of the Collection search clear button or the arrow of the Language row.

## [1.2.0] - 2026-12-08

### Added

- Settings can replay the guided tour, which still opens on the first launch.

### Changed

- The light theme now covers the cards, the piles, the draw screen and the card previews, which stayed dark until now.
- The automatic theme, which follows the system, is the default. It also applies to anyone who had picked Dark in 1.1.0, since the app cannot tell that choice from the old default: Dark can be picked again in Settings.
- Home replaces Rules in the navigation.
- The guided tour is friendlier and describes each pile in a full sentence. The French text says "pioche" for a pile everywhere.
- The launch screen follows the system theme.

### Fixed

- In the light theme, the pile shadows are no longer cut off and the pile cards no longer show square corners.
- The last step of the tour no longer shows a strip of the page above the highlighted navigation bar.
- In the light theme, undiscovered Collection cards are no longer near black.

## [1.1.0] - 2026-12-08

### Added

- A light theme, and an automatic one that follows the system, in Settings. Dark stays the default, and the draw screen stays dark in every theme.
- The Rules tab opens a short guided tour: the screen dims and each part of the app lights up in turn with a word of explanation. It also opens on the first launch.
- A toast can be swiped left or right to dismiss it.
- The language picker shows a flag next to each language, and the source code link the GitHub logo.

### Changed

- Returning a card to the pile no longer offers Undo, since nothing changed that needs undoing. Banning keeps it.
- The language, licenses and reset dialogs match the rest of the app instead of Android's plain grey ones.
- The app version moves to the bottom of Settings as plain text, since it was not a button.
- Held sideways, the phone gets the navigation bar on the left edge and slimmer screen headers, so the content keeps the height.
- The emojis floating beside the piles are bigger, vary more in size, and blur with distance.
- On a tall phone, the two piles share the free height evenly instead of sitting close together in the middle.

### Fixed

- The "Ban" and "Return to the pile" labels no longer bob up and down while a revealed card is held to one side.

## [1.0.0] - 2026-12-07

Initial release.
