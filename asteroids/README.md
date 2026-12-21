# Asteroids in OpenGL ES

![Rotating ship and asteroids with their collision hulls](../articles/opengl/img/collision12.gif)

The optional third game: a 2D Asteroids clone drawn with OpenGL ES 2.0. It was the last three weeks of the course until 2021, and its articles stayed available as bonus material after that.

The project builds up, in order of the [OpenGL articles](../articles/opengl/):

1. A `GLSurfaceView`, shader compilation and a single triangle (`GLManager`, `Mesh`)
2. Projection and view matrices, with the world measured in metres
3. A border and a star field as static entities
4. Generated polygons for the asteroids, movement and wrapping around the world
5. Normalising and scaling meshes so their size and registration point are predictable
6. A font drawn with line segments (`GLPixelFont`, `Text`)
7. On-screen controls
8. Projectiles
9. Collision detection, from bounding spheres to point-in-triangle, polygon-versus-polygon and rotated hulls (`CollisionDetection.kt`)

This is GLAsteroids 10.0 from October 2021, the Kotlin version the articles describe. It is a single snapshot: no history survives for this project. It targets SDK 31 with Android Gradle plugin 7.0, so a current Android Studio will ask to upgrade the build before it runs.

[Assignment 3](../assignments/3-asteroids.md) asked students to turn it into a complete game. Some went much further, adding textures, shaders and effects of their own.
