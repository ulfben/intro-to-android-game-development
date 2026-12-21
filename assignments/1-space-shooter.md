# Assignment 1: Space Shooter

## 📦 Assignment 1 – Space Shooter

You will complete the Space Shooter project developed during Weeks 1–2. This assignment builds on the foundation we’ve created together, and serves as your first major milestone in the course.

---

### ✅ Minimum Requirements (for *any* grade)

Your submitted game must include the following core features, which we have developed together during Weeks 1-2:

- Two Activities (start menu and game)
- Correct use of the Android application lifecycle (`onCreate`, `onPause`, `onStop, onResume`, `onDestroy, etc`)
- Game rendering via a `SurfaceView`
- Persistent high score stored and displayed on the start menu
- A working core game loop (update + render)
- An `Entity` class hierarchy with at least:

  - `Star`, `Player`, and `Enemy` as distinct classes
- At least three visually distinct enemies/obstacles
- Basic touchscreen controls
- Basic collision detection
- Sound effects using the `SoundPool` API
- Code that compiles cleanly and runs without errors or crashes

  - You must test your lifecycle handling! This is the most common reason assignments fail.

> ⚠️ *Warnings should be fixed. If you suppress any, add a comment explaining why.*

---

---

## 🏆 Achievement List

### 🟢 To Pass – Complete any **5** of the following:

1. **[ ] Refactor** all user-facing strings into `strings.xml`
2. **[ ] Improve Star entities**: vary size and scroll speed, consider colors, shapes, or planets
3. **[ ] Add sound effects** to all key events (start, collision, death, boost, etc.)
4. **[ ] Create a new Enemy class** with different **behavior** (not just speed or values)
5. **[ ] Implement recovery frames** (temporary invulnerability after damage, clearly visualized)
6. **[ ] Add an explosion effect** using particles or animations
7. **[ ] Your suggestion!** (must be approved in advance – ask in the forum)

   1. **Add juice to the player ship**: visual feedback such as tilting on movement, hit flashes, idle bobbing, or a brief screenshake on collision

---

### ⭐ For Pass With Distinction – Complete **3** additional from this list:

> Most of these require some research. Use the forum to discuss approaches!

1. **[ ] Give all enemy types distinct movement patterns** (e.g. sine waves, lerp, easing, or waypoint patterns)
2. **[ ] Add player projectiles**

   1. Limit firing rate and simultaneous shots
   2. Handle collision with enemies
3. **[ ] Save and display a high score list** (not just a single score!)

   1. SharedPreferences is a poor solution for complex data and containers. Look into other Android solutions for serialization and persistent storage.
4. **[ ] Add power-ups.** Power-ups should be implemented as their own Entity subclass. They must:
   Contain all logic for their behavior and duration

   Apply their effect during one of the standard Entity phases: input(), update(), render(), or onCollision()

   Remove themselves from the game once their effect expires
5. **[ ] Your suggestion!** (must be approved ahead of time)

   1. **Add background music.** Must be implemented with proper Android lifecycle handling (pause/resume/stop). If music continues incorrectly when the app is paused or destroyed, the assignment will fail.

> 💡 Example: you could convert the entire game to a Flappy Bird-clone! Replace enemy ships with pipes and replace stars with a scrolling background. You have all the tools already!

### 🎮 Make It Juicy – This is where the real value lies

While this is an introductory course - and the core game mechanics in this course are simple - they can be combined, tuned, and polished into something that feels *great* to play.

This is where game development really begins.

Thus we strongly encourage you to:

- Playtest your game on a real device
- Adjust physics, controls, and timings to create satisfying gameplay
- Add polish and feedback; animations, sounds, juice, and style
- Let someone else play your game and learn from how they respond

> Anyone can pass - and that's fine!
> But if you’re serious about becoming a game developer, use this opportunity to make something you’re proud of.

The course gives you a toolbox — what you **build** and **refine** with it is up to you. Think of your Space Shooter as a piece for your **professional portfolio**.

---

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

---

## 🤖 Note on AI Tools

You’re welcome to use tools like ChatGPT, Copilot, or similar to support your work — as long as:

- You understand the code you submit
- You can explain what it does
- You take full responsibility for what you write, share, or submit

Add a short **“Use of AI Tools”** section in your readme (see above). This helps you reflect on your own process and ensures your learning remains the focus.
