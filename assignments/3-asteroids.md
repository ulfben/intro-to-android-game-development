# Assignment 3: Asteroids clone

You will continue working on the "AsteroidGL"-project that we built together during weeks 7-9. There are three possible grades – fail, pass and pass with distinction. I have provided a list of suggested improvements for a “Pass”, and an additional list for “Pass With Distinction”. A “Pass with Distinction” will require that you perform a bit of independent research.

Always feel free to ask questions, troubleshoot and help each-other out in the forums! We’re in this together.

Your delivery will include the Android Studio **project folder** (zip) and **a PDF report**, listing exactly which improvements you have done and giving credit to any work that you have borrowed. I will only look for- and grade the improvements that you report. Hint: it’s a good idea to implement more improvements than strictly needed, in case you fail some of them.

The AsteroidsGL project that we have built so far includes these features, which are a mandatory minimum:

- full screen OpenGL rendering (using shaders, no fixed pipeline)
- a triangular spaceship (GLEntity) which is controlled by a virtual gamepad
- The spaceship is controllable and moves like in Asteroids.

- A triangular ship that can rotate left and right, fire shots straight forward, and thrust forward. Once the ship begins moving in a direction, it will continue in that direction for a time without player intervention unless the player applies thrust in a different direction.

- A background star field
- Asteroid-entities that drift through space
- Basic text-rendering
- The space ship can shoot projectiles straight forward. Projectiles have limited lifespan. There can only be a certain number of projectiles alive at once.
- Entities wrap around screen edges
- Basic collision detection

*Your* code must compile cleanly (no warnings or errors). Your code must not cause runtime errors, crash or throw unhandled exceptions. Ideally you have also addressed most of the issues reported in the "Problems"-pane (the static analyzer / linter). The application life cycle must be respected.

Always feel free to ask questions, troubleshoot and help each-other out in the Discussions-forum! We’re in this together.

### **For a Pass, implement any 6 of these:**

1. Add sound effects and background music to the game.
2. Implement an FPS counter (display the average frames-per-second or milliseconds-per-frame to the player)
3. Create a Camera-class to manage the viewportMatrix. The camera should calculate the ideal aspect ratio to fill the screen. It must also be able to "lookAt" a position.
4. Give the Player ship a little flame when accelerating, like the original game.
5. Create a HUD to display the current level, remaining lifes, the score and (if implemented) the hyperspace power-up.
6. Have 3 visually distinct asteroids; a small, medium and large. Smaller asteroids are worth more points and move faster.
   Note: only *properties* change here, not *behavior*. So all three asteroids should be implemented as a single class. Let the constructor take the type: "small", "medium", "large" and figure it out from there.
7. Make asteroids break apart when hit. Big asteroids break into smaller asteroids that move faster.
8. Add particle effects for explosions and when entities break apart
   Throwing out a bunch of small entities is an easy solution! You should probably have a **pool** of them though, or performance will be sluggish. Put another way: if you're using "new" anywhere in your particle effects, you're probably ruining your perf.
9. Implement the hyperspace power-up from the original game
10. Load the shader code from the filesystem.
    Your code must be able to take a file path, load the source code and compile it at runtime.
11. Your suggestion!

1. Have an idea for a cool feature? Ask me, and if I sign off on it, you might have your feature count towards a G.

###

### **For a Pass With Distinction, you** ***also*** **need 3 of these:**

1. Add the flying saucer enemy from the original game. It appears randomly, flies across the screen and [shoots towards the player](https://stackoverflow.com/a/28303803/347764).
2. Implement levels (or "waves"). When the player destroys all asteroids the level increases and new asteroids spawn. Each level (or wave) should be more challenging (and more rewarding) than the last.
3. [Create a Shader-class](https://learnopengl.com/Getting-started/Shaders#:~:text=our%20own%20shader%20class) that can load GLSL-source code from the filesystem, build a shader program and provide an interface for tweaking all of the shader settings, and enabling / disabling the shader. (now you can give each Entity their own Shader if you'd like!)
4. Give Mesh.kt a collision hull-member so that we don't have to create a **new** PointF[] array everytime we call Mesh.getPointList().
5. Get rid of the auto-fire. Currently the player keeps shooting for as long as the button is held down. Adjust the input system so you can differentiate between Released / Pressed / JustPressed and JustReleased. Only shoot when the button was *JustPressed*.
6. Add texture support! Instead of simple geometry rendered as lines, load textures and render nice bitmap sprites.
7. Implement proper font rendering: your game should be able to load a font definition and render arbitrary text strings correctly. (this requires texturing too!)
8. Your suggestion!

1. Have an idea for a cool feature? Ask me, and if I sign off on it, you might have your feature count towards a VG.

### **Delivery instructions**

Your delivery will include the (cleaned) Android Studio **project folder** and a PDF readme listing which features you have chosen to implement. Keep the numbering consistent with the assignment! Make sure to put your name in the report.

Please make sure that you follow these steps very carefully before uploading anything:

1. Make sure your game compiles and runs cleanly, with no compile-time or runtime errors.
2. Export your project as a ZIP: `File -> Export -> Export to Zip File`
3. add your **PDF report** (**readme.pdf**) to the Zip-file

1. Make sure you have **put your name on the report**
2. Do not change the achievement numbers! Use the same numbers as the assignment instructions do.

4. Confirm that the project folder still works

1. extract your ZIP in a new location
2. Ask Android Studio to import the unzipped folder. (**File > New > Import Project**, or, from the welcome screen:click **Import project (Eclipse ADT, Gradle, etc.)**
3. build it!

5. **Upload the ZIP** (containing your Android Studio project folder, and a readme.pdf report) to **Assignment 3 on the course website**.

### **Make it juicy!**

Take the time to playtest and experiment with your physics and controls, especially on a real device! Let someone else play with it. Make the game feel nice, and then polish your game with some creativity and flair. Balancing, sense pleasure and polish – these things are not mandatory or graded, but highly recommended.

*Strive for your student work to be good enough to fit in your professional portfolio.*
