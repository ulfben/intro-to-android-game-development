# Space Shooter

The first game of the course, built together with the students in weeks 1–2 of the 2024 and 2025 editions. Students then extended it into their own game for [Assignment 1](../assignments/1-space-shooter.md).

Kotlin, compile and target SDK 34. Open this folder in Android Studio.

## Steps

Each commit is one step of the process videos. The commit messages are the ones I wrote while recording.

| # | Commit | Step | Related reading |
| ---: | --- | --- | --- |
| 1 | [`668203a`](https://github.com/ulfben/intro-to-android-game-development/commit/668203a) | Initial commit | [The App Components](../articles/android/app-components.md), [AndroidManifest.xml](../articles/android/android-manifest.md) |
| 2 | [`517db4e`](https://github.com/ulfben/intro-to-android-game-development/commit/517db4e) | Changed greeting | [Resources and Assets](../articles/android/resources-and-assets.md) |
| 3 | [`9c2314c`](https://github.com/ulfben/intro-to-android-game-development/commit/9c2314c) | Fixed warnings (moved text into resources), removed inset listener from MainActivity | |
| 4 | [`5a79c6d`](https://github.com/ulfben/intro-to-android-game-development/commit/5a79c6d) | Added assets, made the theme fullscreen and the app landscape-only, made MainActivity a start screen | [Going Fullscreen](../articles/android/going-fullscreen.md) |
| 5 | [`144d959`](https://github.com/ulfben/intro-to-android-game-development/commit/144d959) | Added GameActivity, hooked up the start button to launch it | [The Activity Lifecycle](../articles/android/activity-lifecycle.md) |
| 6 | [`3b34739`](https://github.com/ulfben/intro-to-android-game-development/commit/3b34739) | Added the Game class with a run / pause / resume interface | |
| 7 | [`75d7c15`](https://github.com/ulfben/intro-to-android-game-development/commit/75d7c15) | Added the game thread | |
| 8 | [`61e48a9`](https://github.com/ulfben/intro-to-android-game-development/commit/61e48a9) | Implemented render, added surface callbacks, lock / unlock canvas | [Coordinates and orientation](../articles/android/coordinates-and-orientation.md) |
| 9 | [`65ec598`](https://github.com/ulfben/intro-to-android-game-development/commit/65ec598) | Added Entity and Star | [The Entity base class](../articles/space-shooter/entity-base-class.md) |
| 10 | [`6f9f30a`](https://github.com/ulfben/intro-to-android-game-development/commit/6f9f30a) | Added stage dimensions, RNG and the star field | |
| 11 | [`f084b90`](https://github.com/ulfben/intro-to-android-game-development/commit/f084b90) | Added Player, wrote the bitmap scaling routine | |
| 12 | [`56e31f8`](https://github.com/ulfben/intro-to-android-game-development/commit/56e31f8) | Added touch events and player physics, stars respond to player velocity | |
| 13 | [`3d7a7c9`](https://github.com/ulfben/intro-to-android-game-development/commit/3d7a7c9) | Added the Enemy class | |
| 14 | [`6acd75e`](https://github.com/ulfben/intro-to-android-game-development/commit/6acd75e) | Added collision checking for player and enemies | |
| 15 | [`05dd012`](https://github.com/ulfben/intro-to-android-game-development/commit/05dd012) | Added a simple HUD for health and distance travelled | |
| 16 | [`150dd60`](https://github.com/ulfben/intro-to-android-game-development/commit/150dd60) | Added sound effects and the Jukebox class | [Playing Sound Effects](../articles/space-shooter/playing-sound-effects.md) |
| 17 | [`ebb4112`](https://github.com/ulfben/intro-to-android-game-development/commit/ebb4112) | Added the sound effect file to assets | |
| 18 | [`1b859e8`](https://github.com/ulfben/intro-to-android-game-development/commit/1b859e8) | Added high scores with SharedPreferences | |
| 19 | [`f751540`](https://github.com/ulfben/intro-to-android-game-development/commit/f751540) | Fixed linter warnings | [Debugging](../articles/android/debugging.md) |
| 20 | [`a5064d8`](https://github.com/ulfben/intro-to-android-game-development/commit/a5064d8) | Capped the display refresh rate to the target frame rate | |
| 21 | [`a3bad16`](https://github.com/ulfben/intro-to-android-game-development/commit/a3bad16) | Locked the frame rate in Game | |

## Assets

- Ships: [Space Ships (side scroller)](https://opengameart.org/content/space-ships-side-scroller) by TheSource4Life, released under CC0 among other licences.
- Background (`starfield.jpg`): [C.E. Starfield 1](https://www.flickr.com/photos/galet09/15447326299) by galet09, licensed [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).
- Crash sound (`assets/crash.wav`): made with [bfxr](https://www.bfxr.net/).
