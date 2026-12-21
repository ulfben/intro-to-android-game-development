# Projection and Camera Views

![screenshot-1.png](img/screenshot.png)

Where we left off: a squished triangle in a field of blue pixels.

As we learnt at the end of the last article, the triangle appears stretched because OpenGL assumes a square, uniform coordinate system and, by default, happily draws those coordinates onto your typically non-square screen as if it is perfectly square.

![](img/coordinates.png)

Default OpenGL coordinate system (left) mapped to a typical Android device screen (right).

To solve this problem, you can apply OpenGL projection modes and camera views to transform coordinates so your graphic objects have the correct proportions on any display. Let's return to the Game-class we set up in the first video for this project and update the GL callbacks:

```kotlin
lateinit var engine: Game

class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
    GLSurfaceView.Renderer {
    private val TAG = "Game"
    private val BG_COLOR = floatArrayOf(135f / 255f, 206f / 255f, 235f / 255f, 1f) //RGBA
    val _player = Player(0.0f, 0.0f)

    init {
        engine = this
        setEGLContextClientVersion(2)
        setRenderer(this)
    }

    fun hexColorToFloat(hex: Int) = hex / 255f

    override fun onSurfaceCreated(unused: GL10, p1: EGLConfig) {
        GLManager.buildProgram() //compile, link and upload our shaders to the GPU
        GLES20.glClearColor(BG_COLOR[0], BG_COLOR[1], BG_COLOR[2], BG_COLOR[3]) //set clear color
    }

    override fun onSurfaceChanged(unused: GL10, width: Int, height: Int) {
        // Set the OpenGL viewport to the same size as the surface.
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        _player.render()
    }
}
```

**onSurfaceCreated** is called every time a GLSurfaceView with an attached renderer is created. This is a good place to initialize long-lived objects and settings. For example, we call glClearColor() to set which color OpenGL will use each time it clears the screen. We also build- and enable our our shader program here, and create a Player so we can test our rendering.

**onDrawFrame** is called whenever it's time to redraw the screen. We always begin with clearing the screen so we don’t get any leftovers from last frame, and then we render all our entities. You probably suspect, based on the previous two projects, that we're missing a detail in the render call - the camera! We'll get to that soon. But first...

**onSurfaceCreated** is called any time the screen configuration changes. Here we call glViewport() to let OpenGL know what the actual screen coordinates are, so it can map the uniform coordinates correctly. With this one-line change our Player renders correctly:

![Screenshot_1634389284.png](img/Screenshot_1634389284.png)

After informing OpenGL about the screen coordinate space, it can map the triangle coordinates correctly to the physical display - no matter the orientation of the phone.

But this only looks correct right now because we were sneaky and defined our triangle mesh using uniform coordinates. The triangle's coordinate space, the world coordinate space and the projection coordinate space are all identical at the moment. The triangle corners are within the [-0.5, +0.5] range, and the entire world and screen space is only [-1.0, +1.0]. We need to be able to define width and height for our world and entities (in meters!), and we probably want to define how much of that to fit into the camera view as well. Further, we need to be able to position all entities and the camera in the game world too. In OpenGL we use matrix math to manipulate coordinates and project them into whatever coordinate space we need.

## **PROJECTION MATRICES**

As you know from the "Introduction to 3D Graphics"-article we generally[go through four primary coordinate spaces](https://learnopengl.com/#!Getting-started/Coordinate-Systems) in order to display a 3D mesh on a 2D monitor:

- Model
- World
- View / Camera
- Projection

**The Model Matrix**

This matrix is used to move a model (or "mesh") somewhere in the game world. Our Triangle mesh is defined so that it is centered around (0, 0, 0). We can place one triangle at (5, 5, 5) by setting up a model matrix that translates everything by (5, 5, 5), and drawing the triangle model with this matrix. We can then easily add a second triangle to the scene by just adjusting the translation. The model matrix helps us to push stuff out into the world.

**The View Matrix**

The view matrix is functionally equivalent to a camera. It does the same thing as a model matrix, but it applies the same transformations equally to every object in the scene. Moving the whole world 5 units to the left is the same as if we had walked 5 units to the right. We will not be using a view matrix in our game - we'll "move" the projection matrix instead.

**The Projection Matrix**

The projection matrix translates all 3D coordinates into the 2D plane that makes up our screen. Because we are making a 2D game with no depth perception we'll use the simpler orthograpic projection method.

![](img/projection.png)
![f5df9db9-04fd-4053-a12b-874f716a968e.png](img/f5df9db9-04fd-4053-a12b-874f716a968e.png)

The resulting coordinates range from [-1.0, +1.0] on each axis, regardless of the shape or size of the actual screen. OpenGL will then map these coordinates onto the viewport that was configured with *glViewport*.

Luckily, we don't have to add 4 separate matrices and use them in the shader. Instead we will combine each of them into a single model-view-projection matrix that applies all of their effects in a single step!

## **"CAMERA"**

Let's begin with setting up the projection matrix that will be the core of our camera. I call it the viewportMatrix because that reflect how we're really using it. We set it up using the exact same parameters we used to configure the camera viewport in our last couple of games, with 4 edges (how many meters of the game world to show) plus **near** and **far** edges because now we're working with 3D. Since the game is entirely flat (all entities will be at 0 on the Z axis) I've set near and far to some arbitrary small value [0, 1].

```kotlin
val WORLD_WIDTH = 160f //all dimensions are in meters
val WORLD_HEIGHT = 90f
val METERS_TO_SHOW_X = 160f //160m x 90m, the entire game world in view
val METERS_TO_SHOW_Y = 90f //TO DO: calculate to match screen aspect ratio
```

```kotlin
//center the player in the world
val _player = Player(WORLD_WIDTH/2f, WORLD_HEIGHT/2f)

// Create the projection Matrix. This is used to project the scene onto a 2D viewport.
private val _viewportMatrix = FloatArray(4 * 4) //In essence, it is our our Camera
```

```kotlin
override fun onDrawFrame(unused: GL10) {
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
    //setup a projection matrix by passing in the range of the game world that will be mapped by OpenGL to the screen.
    //TO DO: encapsulate this in a Camera-class
    val offset = 0
    val left = 0f
    val right = METERS_TO_SHOW_X
    val bottom = 0f
    val top = METERS_TO_SHOW_Y
    val near = 0f
    val far = 1f
    Matrix.orthoM(_viewportMatrix, offset, left, right, bottom, top, near, far);
    _player.render(_viewportMatrix);
}
```

To keep things simple right now I've made sure that my METERS_TO_SHOW and WORLD_WIDTH / WORLD_HEIGHT are identical - that is; the entire world fits in the viewport right now. I've also moved the player start position to the center of the world (instead of 0/0).

The method orthoM() creates a matrix to convert coordinates into an orthographic view. If our coordinates are three-dimensional, it will have the effect of making all the objects appear the same distance away. As we are making a two-dimensional game, this is perfect for us.

Like with our previous game we are passing the viewportMatrix into the GLEntity render function, but that's not how it's currently defined so you'll get a red squiggly line underneath it. Don't worry - we'll come back and edit the GLEntity interface as soon as we have updated the shader to use our projection matrix!

## ADD PROJECTION TO THE VERTEX SHADER

To get OpenGL to apply the projection matrix we need to add it to the vertex shader. Open **GLManager** and add member to hold the matrix handle, and edit the vertex shader. The shader needs a 4x4 matrix uniform parameter, which we then use to modify each vertice's position:

```glsl
var MVPMatrixHandle //handle to the model-view-projection matrix
        = 0

//shader source code (could be loaded from textfile!)
private const val vertexShaderCode =
    """
    uniform mat4 modelViewProjection;  // A constant representing the combined model/view/projection matrix.
    attribute vec4 position;  // Per-vertex position information that we will pass in.
    void main() {             // The entry point for our vertex shader.
        gl_Position = modelViewProjection  // gl_Position is a special variable used to store the final position.
            * position;       // Multiply the vertex by the matrix to get the final point in normalized screen coordinates.
    }
"""
```

Instead of just passing through the position as we’ve defined it in our Mesh's vertex array, we now multiply the matrix with the position. That means our vertex array will no longer be interpreted as normalized device coordinates but will now be interpreted as existing in a virtual coordinate space, as defined by the matrix. The matrix will transform the coordinates from this virtual coordinate space back into normalized device coordinates.

Next we need to acquire the handle for the shader matrix after building the program:

```kotlin
fun buildProgram() {
   [...]
    //get the handles to our shader settings
    //so that we can manipulate these later
    positionAttributeHandle = GLES20.glGetAttribLocation(glProgramHandle, "position")
    colorUniformHandle = GLES20.glGetUniformLocation(glProgramHandle, "color")
    MVPMatrixHandle = GLES20.glGetUniformLocation(glProgramHandle, "modelViewProjection");
    //activate the program
    GLES20.glUseProgram(glProgramHandle)
    checkGLError("buildProgram")
}
```

And create a private helper method to help us update the matrix and log any errors that might occur:

```kotlin
private fun setModelViewProjection(modelViewMatrix: FloatArray) {
    val COUNT = 1
    val TRANSPOSED = false
    GLES20.glUniformMatrix4fv(MVPMatrixHandle, COUNT, TRANSPOSED, modelViewMatrix, OFFSET)
    checkGLError("setModelViewProjection")
}
```

Lastly we need to update the public draw() method to take a matrix together with the mesh and color information:

```kotlin
fun draw(model: Mesh, modelViewMatrix: FloatArray, color: FloatArray) {
    setShaderColor(color)
    uploadMesh(model._vertexBuffer)
    setModelViewProjection(modelViewMatrix)
    drawMesh(model._drawMode, model._vertexCount)
}
```

Now we need to update the GLEntity to accept the viewport in the render()-call, and construct the final model-view-projection matrix for use in the shader.

## ADD MATRIX PROJECTION TO THE GLENTITY

The Matrix class has a method to help us multiply matrices together. Whenever we multiply two matrices, we need a temporary matrix to store the result. If we try to write the result directly, the results are undefined! Since we don't want to create new temporaries every frame we declare these as static members and re-use them for all Entities throughout the entire game. So; open the **GLEntity** and add a 4x4 model matrix (for translations, rotations and scaling), plus two extra matrices to hold temporary calculations. I don't make these members, instead I add the to the package (eg: just before the class declaration). This way all entities can re-use the same three matrices, instead of holding three matrices each. Saves a lot of memory and is perfectly safe so long as your entity update / render calls are single threaded.

```kotlin
//re-usable matrices
val modelMatrix = FloatArray(4 * 4)
val viewportModelMatrix = FloatArray(4 * 4)
val rotationViewportModelMatrix = FloatArray(4 * 4)

open class GLEntity {
```

Next update the render() call to accept the viewportMatrix and translate our Entity so it ends up rendered at the correct position in the game world:

```kotlin
open fun render(viewportMatrix: FloatArray) {
    Matrix.setIdentityM(modelMatrix, OFFSET) //reset model matrix
    Matrix.translateM(modelMatrix, OFFSET, _x, _y, _depth) //translate means move
    //combine the modelMatrix with the viewportMatrix into viewportModelMatrix
    //with the projection matrix on the left side and the model matrix on the right side.
    Matrix.multiplyMM(viewportModelMatrix, OFFSET, viewportMatrix, OFFSET, modelMatrix, OFFSET)
    draw(_mesh, viewportModelMatrix, _color)
}
```

multiplyMM helps us combine matrices by multiplying them together, we just need to be careful to make sure that we multiply them in the right order! If everything compiles you should now be looking at something like this:

![Screenshot_1634390375.png](img/Screenshot_1634390375.png)

The visible world is 160x90 meter, the ship is at [0,0] and ~1 meters wide. Try changing the Player position to check the projection code!

The ship is tiny and the world is huge. We could change out the Player mesh for something bigger (and more space-ship like), but let's instead add a few more transformations to the render method so we can scale and rotate the entity at will. **Edit your GLEntity**:

```kotlin
open fun render(viewportMatrix: FloatArray) {
    //reset the model matrix and then translate (move) it into world space
    Matrix.setIdentityM(modelMatrix, OFFSET) //reset model matrix
    Matrix.translateM(modelMatrix, OFFSET, _x, _y, _depth)
    //viewportMatrix * modelMatrix combines into the viewportModelMatrix
    //NOTE: projection matrix on the left side and the model matrix on the right side.
    Matrix.multiplyMM(viewportModelMatrix, OFFSET, viewportMatrix, OFFSET, modelMatrix, OFFSET)
    //apply a rotation around the Z-axis to our modelMatrix. Rotation is in degrees.
    Matrix.setRotateM(modelMatrix, OFFSET, _rotation, 0f, 0f, 1.0f)
    //apply scaling to our modelMatrix, on the x and y axis only.
    Matrix.scaleM(modelMatrix, OFFSET, _scale, _scale, 1f)
    //finally, multiply the rotated & scaled model matrix into the model-viewport matrix
    //creating the final rotationViewportModelMatrix that we pass on to OpenGL
    Matrix.multiplyMM(rotationViewportModelMatrix, OFFSET, viewportModelMatrix, OFFSET, modelMatrix, OFFSET)
    draw(_mesh, rotationViewportModelMatrix, _color)
}
```

Let's add some quick-and-dirty time based animation just so we can see it all at work. Open the **Player** class and override the render()-method from GLEntity.

First make sure that you import the kotlin math members so we can work with float all the way, and pre-declare some useful constants:

```kotlin
import android.os.SystemClock
import kotlin.math.PI
import kotlin.math.sin
const val TO_RADIANS = PI.toFloat() / 180.0f
```

Then try adding something like this to your Player:

```kotlin
override fun render(viewportMatrix: FloatArray) {
    val uptime = SystemClock.uptimeMillis() //get an (ever-increasing) timestamp to use as a counter
    val startPosition = WORLD_WIDTH / 2f
    val range = METERS_TO_SHOW_X / 2f //amplitude of our sine wave (how far to travel, in each direction)
    val speed = 360f / 2000f //I want the sine wave to complete a full revolution (360 degrees) in 2 seconds (2000 milliseconds).
    var angle = (uptime * speed) % 360f //use modulus (%) to turn linear, ever growing, timestamp into 0-359 range
    val five_seconds = uptime % 5000 //turn a timestamp into 0-4999 ms

    //sin() returns a numeric value between [-1.0, 1.0], the sine of the angle given in radians.
    //perfect for moving smoothly up-and-down some range!
    //remember than sin expects the angle in radians, not in degrees.
    _x = startPosition + (sin(angle * TO_RADIANS) * range)
    _rotation = (360.0f / 5000.0f) * five_seconds // Do a complete rotation every 5 seconds.
    _scale = 20f //render at 20x the size

    //ask the super class (GLEntity) to render us
    super.render(viewportMatrix)
}
```

![a41c4509-4cb4-44df-adb5-a6caa331a102.gif](img/a41c4509-4cb4-44df-adb5-a6caa331a102.gif)

20x scaling, and using a sine wave to apply translation and rotation.

This animation code properly belongs in the update() method of an Entity, so feel free to move it there and implement the usual core game loop in your project - calling each entity's update() before calling their render() method.
