# Assignment 2: Platformer

## 🕹️ Assignment 2 – Tile-Based Platformer

You will continue developing the Platformer game we started during Weeks 5–7.

This assignment builds on the systems you’ve already created. It’s an opportunity to explore the Android API and improve your game development skills by adding features and polishing your work.

There are three possible grades:

- **Fail**
- **Pass** – complete the minimum requirements + 5 achievements
- **Pass with Distinction (VG)** – meet all Pass requirements + 2 VG-level achievements

Always feel free to ask questions, troubleshoot and help each-other out in the forums! We’re in this together.

### ✅ Minimum Requirements (for *any* grade)

Your game must include the following core systems, which we have already built together in Weeks 5-7:

- One Activity, correctly handling the Android application lifecycle (`onCreate`, `onPause`, `onResume`, and `onDestroy` if needed)
- Immersive full-screen mode (“Edge to Edge”)
- Game rendering via a `SurfaceView`, using a transform matrix for positioning, scaling, and rotating bitmaps
- A tile-based game world with map data stored in plain text
- Metric-based game logic (not pixel-based)
- A time-aware game loop (scaling motion with deltaTime)
- A `Viewport` (camera) that supports panning, zooming, and translating between world coordinates and screen pixels
- Three distinct `Entity` types:

  - Static entities (e.g. walls, ground)
  - Dynamic entities (e.g. moving objects)
  - A controllable `Player`
- Collision detection and reaction (AABB)
- An `InputManager` interface with one implementation (e.g. on-screen gamepad)
- Efficient bitmap scaling and subsampled resource loading

> 🔁 **Test your lifecycle handling!**
> This is one of the most common reasons for a failed grade.
>
> - Pause and resume your app
> - Switch apps
> - Kill and restart the process
>   Your game should recover cleanly from all of these. Updates, rendering and music should stop when paused, and resuming must not crash the app.

> ⚠️ Your code must:
>
> - Compile without warnings or errors
> - Run without crashes or exceptions
> - Address most static analysis issues ("Problems" pane)
> - If you suppress a warning, include a comment explaining why

## 🏆 Achievement List

### 🟢 For a Pass – Complete any **5** of the following:

1. **[ ] Support at least three control schemes**
   Physical gamepad, accelerometer, virtual joystick, on-screen gamepad — or invent your own!
   Each scheme should be tested and feel usable.
2. **[ ] Add a static hazard (e.g. spikes, lava)**
   Should deal damage to the player on contact. This feature needs to be holistic! Include: gameplay consequence (e.g. health, death), recovery frames, and sound effects. All these aspects ensure that the feature is communicated clearly to the player.
3. **[ ] Add a dynamic collectible (e.g. coin, star)**
   Should obey physics (e.g. gravity), be collectible by collision, play sound on pickup, and be reflected in the UI.
4. **[ ] Create a HUD**
   Display collectibles picked up and remaining, and player health (if applicable).
   You may use either the Android layout system or bitmap rendering.
   The HUD must be encapsulated in its own class — **don’t spread HUD logic across the codebase**.
5. **[ ] Replace the test level with a file-based level**
   Load the level layout from `res/raw/` or the `assets/` folder using a plaintext format.
6. **[ ] Add audio**
   Background music and sound effects for key interactions (jump, collect, damage, etc.).
   Use different music per level if possible. Do not use the SoundPool-class to play music!
7. **[ ] Improve the viewport with world bounds**
   Implement: `viewport.setBounds(final RectF worldEdges)`
   Prevent the camera from scrolling past the edges of the level.
8. **[ ] Smooth viewport movement**
   Use easing or linear interpolation (lerp) to make the camera smoothly follow the player.
9. **[ ] Your suggestion!**
   Pitch your idea in the forum and get it approved in advance.

---

### ⭐ For a Pass With Distinction – Complete any **2** of the following:

1. **[ ] Add win condition and level transition**
   When all collectibles are gathered (or enemies defeated, or a goal reached), load a new level with new layout and assets.
   When the second level is completed, it's fine to loop back to the first.
2. **[ ] Add two distinct power-ups**
   Power-ups must:

   1. Be subclasses of `Entity`
   2. Hold a reference to their owner (usually the player)
   3. Apply their effect during input, update, render, or on collision
   4. Manage their own duration and removal
   > Power-up behavior must not be offloaded to unrelated classes. The `PowerUp` entity should fully own its effect.
3. **[ ] Implement full game state save and restore**
   Handle activity destruction (e.g. due to rotation or low memory).
   On resume, the game should return exactly to its previous state.
   Persist: all entity state (positions, velocities, animations, etc.), level data, and viewport.
   (You may skip music/sound persistence.)
4. **[ ] Optimize collisions using spatial partitioning**
   Implement a QuadTree or similar structure to reduce the number of collision checks per frame.
   See Week 5 materials for references.
5. **[ ] Add sprite-based animation to entities**
   Implement a walk cycle for the player.
   Use a sprite sheet or `AnimationDrawable`.
   Either solution will require a bit of scaffolding - your entity must know what frame is displaying, and the width and height of each frame of animation. It needs to be able to pause animation (and potentially slow down / speed up - walk cycles look better if they're responding to player input).
6. **[ ] Your suggestion!**
   Got a great feature idea? Propose it in the forum and get approval before implementation.

## **Make it juicy!**

Even simple mechanics can become delightful when they’re tuned, tested, and polished.

You are strongly encouraged to:

- Test on real devices
- Refine control feel and visual feedback
- Add small details and polish that make your game feel satisfying and coherent
- Let someone else play your game and observe how they interact with it

> Passing is fine — but if you want to grow as a game developer, aim to make something *good*.
> These are the habits that build strong portfolios and strong designers.

## 📤 Submission Instructions

### 1. Export your project

- In Android Studio: **File → Export → Export to ZIP**
- Do **not** upload your raw project folder (it's huge)

### 2. Create your `readme.pdf`

Include:

- A list of which achievements (see above) you completed. Do not change their numbering!
- Your name
- Credits for any external assets used
- A short section titled **“Use of AI Tools (if any)”**

  - Did you use tools like ChatGPT or Copilot?
  - What did you ask?
  - How did you apply or modify the output?
  - If you didn’t use any: just write “None.”

And two reflection paragraphs:

1. **Feature Explanation** – Choose one feature and describe how it works, in your own words.
2. **Polish and Feel** – What did you tweak based on playtesting to improve game feel?

### 3. Confirm your ZIP works

- Unzip the file in a new location
- Open the project in Android Studio
- Confirm it builds and runs correctly

### 4. Upload your ZIP to Assignment 1 on Studium

## 🤖 Note on AI Tools

You’re welcome to use tools like ChatGPT, Copilot, or similar to support your work — as long as:

- You understand the code you submit
- You can explain what it does
- You take full responsibility for what you write, share, or submit

Add a short **“Use of AI Tools”** section in your readme (see above). This helps you reflect on your own process and ensures your learning remains the focus.

## **RECOMMENDED READINGS:**

- [Tile-based video game](https://en.wikipedia.org/wiki/Tile-based_video_game)
- [The guide to implementing 2D platformers](http://higherorderfun.com/blog/2012/05/20/the-guide-to-implementing-2d-platformers/)
- [Mechanically Speaking: Jumping in 2D](https://youtu.be/yuRRPT-Isp4) (video)
- [How Cameras in Side-Scrollers Work](https://youtu.be/pdvCO97jOQk) (video)
- [Scroll Back: The Theory and Practice of Cameras in Side-Scrollers](http://www.gamasutra.com/blogs/ItayKeren/20150511/243083/Scroll_Back_The_Theory_and_Practice_of_Cameras_in_SideScrollers.php)
- [50 Game Camera Mistakes - and how to fix them](https://youtu.be/C7307qRmlMI) (video)
- [Deconstruction of Sonic The Hedgehogs jump-physics](http://info.sonicretro.org/SPG:Jumping)
