# Platformer

The second game of the course, built together with the students in weeks 5–7 of the 2024 and 2025 editions. Students then extended it into their own game for [Assignment 2](../assignments/2-platformer.md).

Kotlin, compile and target SDK 34. Open this folder in Android Studio.

## Steps

Each commit up to step 17 is one step of the process videos, with the commit messages I wrote while recording. Some steps were recorded twice, which shows up as "take 1" and "take 2" and as two merge commits.

| # | Commit | Step | Related reading |
| ---: | --- | --- | --- |
| 1 | [`0395760`](https://github.com/ulfben/intro-to-android-game-development/commit/0395760) | MainActivity and Game, with the core loop | |
| 2 | [`985adfb`](https://github.com/ulfben/intro-to-android-game-development/commit/985adfb) | LevelData interface and a TestLevel | |
| 3 | [`5593a7b`](https://github.com/ulfben/intro-to-android-game-development/commit/5593a7b) | LevelManager | |
| 4 | [`ce9a64a`](https://github.com/ulfben/intro-to-android-game-development/commit/ce9a64a) | StaticEntity, take 1 | [The Transformation Matrix](../articles/platformer/transformation-matrix.md) |
| 5 | [`e989bbf`](https://github.com/ulfben/intro-to-android-game-development/commit/e989bbf) | StaticEntity, take 2 | |
| 6 | [`d8336a7`](https://github.com/ulfben/intro-to-android-game-development/commit/d8336a7) | Screen width and height | |
| 7 | [`a61488f`](https://github.com/ulfben/intro-to-android-game-development/commit/a61488f) | Viewport and building the visible set | [Implementing a Viewport](../articles/platformer/implementing-a-viewport.md) |
| 8–9 | [`3d23a5e`](https://github.com/ulfben/intro-to-android-game-development/commit/3d23a5e), [`8fc0cbb`](https://github.com/ulfben/intro-to-android-game-development/commit/8fc0cbb) | Merging the viewport branch | |
| 10 | [`19fea55`](https://github.com/ulfben/intro-to-android-game-development/commit/19fea55) | Removed a stray file | |
| 11 | [`870b6ce`](https://github.com/ulfben/intro-to-android-game-development/commit/870b6ce) | DynamicEntity and delta time | |
| 12 | [`a0f7938`](https://github.com/ulfben/intro-to-android-game-development/commit/a0f7938) | Basic collision testing and separation | |
| 13–14 | [`9066ebb`](https://github.com/ulfben/intro-to-android-game-development/commit/9066ebb), [`953e40d`](https://github.com/ulfben/intro-to-android-game-development/commit/953e40d) | Fixed analyzer warnings | |
| 15 | [`195f979`](https://github.com/ulfben/intro-to-android-game-development/commit/195f979) | TouchController, its layout, and the Player | [Making an On-Screen Game Pad](../articles/input/1-on-screen-gamepad.md) |
| 16 | [`e98d69c`](https://github.com/ulfben/intro-to-android-game-development/commit/e98d69c) | Minor edit in DynamicEntity | |
| 17 | [`54b9937`](https://github.com/ulfben/intro-to-android-game-development/commit/54b9937) | Facing direction for the player, fixed gaps between tiles | |
| 18 | [`e885d6f`](https://github.com/ulfben/intro-to-android-game-development/commit/e885d6f) | BitmapPool and the Jukebox: game events, music and sound settings | [Loading Large Bitmaps](../articles/platformer/loading-large-bitmaps.md), [BitmapPool.kt](../articles/platformer/bitmap-pool.md), [A Better Sound Engine](../articles/platformer/a-better-sound-engine.md) |

Step 18 is the state of the project at the end of the 2024 course. It was not committed at the time; it was added here from the archived project. The sound files the Jukebox loads (`assets/sfx/`) were not in that archive, so the game runs without sound. The Jukebox logs the missing files and carries on.

The [input articles](../articles/input/) continue from step 15 with a joystick, physical controllers, the accelerometer and a composite controller. That code is only in the articles.

## Assets

The sprites are from the [Platform pack](https://opengameart.org/content/platform-pack) by 1001.com, licensed [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).
