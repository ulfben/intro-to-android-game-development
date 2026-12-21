# Introduction to Game Development for Android

Teaching materials from my course on game development for Android at Uppsala University (Campus Gotland), taught from 2017 to 2025. The course is no longer offered. This repository keeps its final version for my own and my colleagues' reference.

![A wireframe ship turning and thrusting between polygonal asteroids, steered with on-screen buttons](articles/opengl/img/5ab8523b-a26f-47f0-b7e8-2001955c1d95-1.gif)

*From the OpenGL module: the ship turning and thrusting among generated asteroids, rendered with OpenGL ES 2.0.*

## How the course worked

Students learned the platform and game programming at the same time, by building games together with me. For each week I recorded process videos, coding the next step of the shared game on screen, and wrote articles explaining the concepts behind it. Students built the game alongside the videos, then extended it into their own game for an assessed assignment, choosing features from an achievement list.

| Weeks | Shared game | Then, on their own |
| --- | --- | --- |
| 1–4 | [**Space Shooter**](spaceshooter/): activities and the lifecycle, a `SurfaceView` game loop on its own thread, entities, touch input, collision, sound, persistent high scores | [Assignment 1](assignments/1-space-shooter.md) |
| 5–9 | [**Platformer**](platformer/): metric world coordinates, a tile-based level, a camera with culling, AABB collision response, an input abstraction, bitmap and sound management | [Assignment 2](assignments/2-platformer.md) |
| (until 2021) | [**Asteroids**](asteroids/) in OpenGL ES 2.0: shaders, projection, generated vector meshes, a line-drawn font and polygon collision | [Assignment 3](assignments/3-asteroids.md) |

The OpenGL module was the last three weeks of the course until 2021. It was then removed from the schedule, and its articles stayed online as optional bonus material.

The process videos are not included. This repository has the code the videos produced and the articles that went with them, so it shows how the course was built rather than replacing it.

## What's here

| Folder | Contents |
| --- | --- |
| [`spaceshooter/`](spaceshooter/) | The Space Shooter as built in the 2024 videos, with its full commit history (21 steps). |
| [`platformer/`](platformer/) | The Platformer as built in the 2024 videos, with its commit history (18 steps). |
| [`asteroids/`](asteroids/) | GLAsteroids 10.0 (2021), the reference for the OpenGL articles. A single snapshot. |
| [`lifecycle-exercise/`](lifecycle-exercise/) | The Week 2 exercise on the activity lifecycle and its starter project. |
| [`articles/`](articles/) | The course articles, grouped by topic. |
| [`assignments/`](assignments/) | The three assignment briefs. |

Each game folder is a separate Android Studio project. The commit history of `spaceshooter/` and `platformer/` follows the videos step by step: use the folder's *History* view on GitHub, or the step lists in each folder's README.

The 2024 code was used unchanged in the 2024 and 2025 editions of the course.

## Credits

- Space Shooter ships: [Space Ships (side scroller)](https://opengameart.org/content/space-ships-side-scroller) by TheSource4Life (CC0 among other licences).
- Space Shooter background: [C.E. Starfield 1](https://www.flickr.com/photos/galet09/15447326299) by galet09, [CC BY 2.0](https://creativecommons.org/licenses/by/2.0/).
- Platformer sprites: [Platform pack](https://opengameart.org/content/platform-pack) by 1001.com, [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/).
- Space Shooter crash sound: made with [bfxr](https://www.bfxr.net/).
- The articles credit their own sources where they use them, including [LearnOpenGL](https://learnopengl.com/), W. Randolph Franklin's point-in-polygon test, Jeffrey Thompson's collision detection notes and Glenn Fiedler's [Fix Your Timestep!](https://gafferongames.com/post/fix_your_timestep/).
