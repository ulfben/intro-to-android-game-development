# Adding static entities

Let's create some new Entity to join our Player in the world! Let's start with a simple border to help orient ourselves in the vast, empty, game world. By drawing a line around the game world we'll be able to tell exactly how the coordinate system is laid out, to double-check our assumptions.

```kotlin
class Border(x: Float, y: Float, worldWidth: Float, worldHeight: Float) :
    GLEntity() {
    init {
        _x = x
        _y = y
        setColors(1f, 0f, 0f, 1f) //RED for visibility
        val borderVertices = floatArrayOf(
            // A line from point 1 to point 2
            0f, 0f, 0f,
            worldWidth, 0f, 0f,
            // Point 2 to point 3
            worldWidth, 0f, 0f,
            worldWidth, worldHeight, 0f,
            // Point 3 to point 4
            worldWidth, worldHeight, 0f,
            0f, worldHeight, 0f,
            // Point 4 to point 1
            0f, worldHeight,
            0f, 0f, 0f, 0f
        )
        _mesh = Mesh(borderVertices, GLES20.GL_LINES)
    }
}
```

There are only two things to make note of in this simple class. First; if you look at the coordinates you'll notice I'm drawing the mesh (and positioning the entity) with the assumption that 0/0 is the top-left corner. This is not the case right now, but will be soon...

The second thing is the drawmode - GLES20.GL_LINES. Instead of rendering a triangle mesh, OpenGL will render a series of lines. We can configure the width of the line drawing (in pixels!) by calling GLES20**.glLineWidth().** You only need to configure this once, so add a call at the end of GLManager.buildProgram()

```kotlin
fun buildProgram() {
    [...]
    GLES20.glLineWidth(5f); //draw lines 5px wide
    checkGLError("buildProgram")
}
```

Finally, go ahead and add an instance of Border to the Game-class so we can render it:

```kotlin
val WORLD_WIDTH = 160f //all dimensions are in meters
val WORLD_HEIGHT = 90f
val METERS_TO_SHOW_X = 160f //160m x 90m, the entire game world in view
val METERS_TO_SHOW_Y = 90f //TO DO: calculate to match screen aspect ratio

[...]

class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
    GLSurfaceView.Renderer {
    private val TAG = "Game"
    private val BG_COLOR = floatArrayOf(135f / 255f, 206f / 255f, 235f / 255f, 1f) //RGBA
    //center the player in the world
    val _player = Player(WORLD_WIDTH/2f, WORLD_HEIGHT/2f)
    val _border = Border(0f, 0f, WORLD_WIDTH, WORLD_HEIGHT)
```

![BorderTest01.gif](img/BorderTest01.gif) <!-- missing image: BorderTest01.gif -->

```kotlin
override fun onDrawFrame(unused: GL10) {
    [...]
    _player.render(_viewportMatrix)
    _border.render(_viewportMatrix)
}
```

![static_01.gif](img/static_01.gif)

I've reduced the player _scale to 5x, and set glLineWidth() to 10

That looks great! But before we go on, let's look at the coordinates a bit closer. Change the dimensions of the game world to comfortably fit in the viewport, and set the player **_y** position to something small:

```kotlin
val WORLD_WIDTH = 80f //all dimensions are in meters
val WORLD_HEIGHT = 80f
[...]

class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
  [...]
    val _player = Player(WORLD_WIDTH/2f, 10f) //y == 10
```

![static_02.gif](img/static_02.gif)

The Border is at 0/0, and the ship is at y 10, tracing out the world width. I don't know about you, but this inverted Y-axis is messing with my head. I'd much rather have 0/0 be in the top-left corner like I'm used to.

Inverting the y-axis for our game world to match what we're used to is thankfully super easy. Since your _viewportMatrix controls how your vertices are mapped to the screen, we simply need to invert the top / bottom values!

```kotlin
override fun onDrawFrame(unused: GL10) {
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
    val offset = 0
    val left = 0f
    val right = METERS_TO_SHOW_X
    val bottom = METERS_TO_SHOW_Y  //bottom is at METERS_TO_SHOW
    val top = 0f //top is at 0, just like we're used to!
    val near = 0f
    val far = 1f
    Matrix.orthoM(_viewportMatrix, offset, left, right, bottom, top, near, far)
    _player.render(_viewportMatrix)
    _border.render(_viewportMatrix)
}
```

![static_03-1.gif](img/static_03-1.gif)

Perfect! Feels like home. :)

Of course, flipping the mapping like this means your models might suddenly appear upside down! You can either let your Entity invert the model matrix in every render call, or you can add a convenience method in the Mesh-class to flip the model after loading it:

```kotlin
//in Mesh.kt
```

```kotlin
[...]
const val X = 0
const val Y = 1
const val Z = 2

open class Mesh(geometry: FloatArray, drawMode: Int = GLES20.GL_TRIANGLES) {
    [... ]

    fun flip(axis: Int) {
        assert(axis == X || axis == Y || axis == Z)
        _vertexBuffer.position(0)
        for (i in 0 until _vertexCount) {
            val index = i * COORDS_PER_VERTEX + axis
            val invertedCoordinate = _vertexBuffer[index] * -1
            _vertexBuffer.put(index, invertedCoordinate)
        }
    }

    fun flipX() = flip(X)
    fun flipY() = flip(Y)
    fun flipZ() = flip(Z)
}
```

All that code is doing is walking through each vertex and inverting (***-1**) the value of the given axis.

## ADDING STARS!

The original Asteroids didn't have stars in the background, probably because it would cost too much performance to render them. But we have OpenGL and at least one more draw mode to test, so let's add a Star-entity to our game. :)

```kotlin
import android.graphics.Color
import android.opengl.GLES20

object Dot{
    val mesh = Mesh( floatArrayOf(0f, 0f, 0f), GLES20.GL_POINTS)
}

class Star(x: Float, y: Float) : GLEntity() {
    init {
        _x = x
        _y = y
        _color[0] = Color.red(Color.YELLOW) / 255f
        _color[1] = Color.green(Color.YELLOW) / 255f
        _color[2] = Color.blue(Color.YELLOW) / 255f
        _color[3] = 1f
        _mesh = Dot.mesh //all Stars use the exact same Mesh instance.
    }
}
```

You know well by know how to add entities to the Game-class, so I'm just going to highlight the additions and let you take it from there:

```kotlin
//additions you'll need in Game.java:

//storage
```

```kotlin
val STAR_COUNT = 100
class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
    private val _stars = ArrayList<Star>()
```

```kotlin
//creation:
init {
    engine = this
    for (i in 0 until STAR_COUNT) {
        val x = Random.nextInt(WORLD_WIDTH.toInt()).toFloat()
        val y = Random.nextInt(WORLD_HEIGHT.toInt()).toFloat()
        _stars.add(Star(x, y))
    }
    setEGLContextClientVersion(2)
    setRenderer(this)
}

//render:
```

```kotlin
override fun onDrawFrame(unused: GL10) {
    [...]
    for (s in _stars) {
        s.render(_viewportMatrix)
    }
    _player.render(_viewportMatrix)
    _border.render(_viewportMatrix)
}
```

If you try running the game now you'll see... nothing! No stars. Our new Entity renders with GL_POINT drawmode, so we have to configure the size of a GL_POINT! That requires a change to the vertex shader source code:

```glsl
private const val vertexShaderCode =
    """
    uniform mat4 modelViewProjection;  // A constant representing the combined model/view/projection matrix.
    attribute vec4 position;  // Per-vertex position information that we will pass in.
    void main() {             // The entry point for our vertex shader.
        gl_Position = modelViewProjection  // gl_Position is a special variable used to store the final position.
            * position;       // Multiply the vertex by the matrix to get the final point in normalized screen coordinates.
        gl_PointSize = 8.0; //pixel width of points
    }
"""
```

And with that we've got:

![static_04.gif](img/static_04.gif)

... yeah, I'm showing of some more of that sinusiodal magic. Look up "unit circle" for some hints at how to transform something around a circle like this.
