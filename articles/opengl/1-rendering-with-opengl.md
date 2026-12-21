# Rendering With OpenGL

## **RENDERING WITH OPENGL**

In OpenGL everything is in 3D space, but the screen and window are a 2D array of pixels so a large part of OpenGL's work is about transforming all 3D coordinates to 2D pixels that fit on your screen. The process of transforming 3D coordinates to 2D pixels is managed by the graphics pipeline of OpenGL. The graphics pipeline can be divided into two large parts: the first transforms your 3D coordinates (**vertices**) into 2D coordinates and the second part transforms the 2D coordinates into actual colored pixels (**fragments**).

![ogl.png](img/ogl.png)

The OpenGL rendering pipeline, courtesy of [LearnOpenGL.com](https://learnopengl.com/Getting-started/Hello-Triangle)

The blue boxes in this illustration highlights the programmable parts of the rendering pipeline. These programs are called **shaders** and run on the graphics card. Each shader requires the output of the previous step as input, and is written in the OpenGL Shading Language (GLSL).

To draw a model (or "mesh") using OpenGL ES we must define at least:

- [a](https://en.wikipedia.org/wiki/Shader#Vertex_shaders) *[Vertex Shader](https://en.wikipedia.org/wiki/Shader#Vertex_shaders)* - GLSL code for rendering the vertices of a shape.
- [a](https://en.wikipedia.org/wiki/Shader#Pixel_shaders) *[Fragment Shader](https://en.wikipedia.org/wiki/Shader#Pixel_shaders)* - GLSL code for rendering the face of a shape with colors or textures.
- a shader *Program* - An OpenGL object that contains the shaders you want to use for drawing shapes.

You need at least one vertex shader to draw a shape and one fragment shader to color that shape. So what we need to accomplish before we can get started on the game code is:

1. Create the GLSL-code for the shaders that will be executed on the GPU.
2. Write a couple of functions to help us build the shader program. This happen at runtime, and consists of several steps:
   1. Upload the shader source code to the GPU
   2. Compile the code on the GPU
   3. Link the compiled code into a complete GL program
3. Create a class to manage vertices for a 3D model
4. Finally, upload the vertices to the graphics card and tell OpenGL to run our shader program to render them.

A game can have many shaders, and we usually attach the shaders to the game entities so each entity can render differently. But our game will be much simpler: we will create a static utility class that all entities will use, and it will only provide a single shader program for the entire game. Once you see how this is done, it will be trivial to create a more flexible Shader-class and let each Entity use instances of that instead of our static implementation.

Let's go ahead and implement the necessary three steps in a new class. Create a new [Kotlin object](https://kotlinlang.org/docs/object-declarations.html) and call it GLManager, and add a few members. If you're familiar with Java you can think of Kotlin objects like static classes. Or, if it makes more sense to you, like singletons. Only one instance of an object will ever exist, and it is available throughout our package. Convenient!

```kotlin
const val OFFSET = 0 //just to have a name for the parameter
object GLManager {
    const val TAG = "GLManager"

    //handles to various GL objects:
    private var glProgramHandle //handle to the compiled shader program
            = 0
    var colorUniformHandle //handle to the color setting
            = 0
    var positionAttributeHandle //handle to the vertex data (eg. coordinates of each vert, thus "positionAttribute")
            = 0
```

"uniform" and "attribute" are keywords in GLSL - we'll come back to them in a bit. In essence, **colorUniformHandle** and **positionAttributeHandle** will give us access to parameters in our shaders, which we will manipulate before rendering each entity so OpenGL will draw them in different colors and in the correct location. Let's look at some some very basic shader code:

```glsl
//shader source code (could be loaded from a textfile!)
private const val vertexShaderCode =
    """
    attribute vec4 position;      // Per-vertex position information we will pass in.
    void main(){                  // The entry point for our vertex shader.
        gl_Position = position;   // gl_Position is a special variable used to store the final position.
    }
"""
private const val fragmentShaderCode =
    """
    precision mediump float;    //we don't need high precision floats for fragments
    uniform vec4 color;         // a constant color to apply to all pixels
    void main() {               // The entry point for our fragment shader.
        gl_FragColor = color;   // Pass the color directly through the pipeline.
    }
"""
```

GLSL looks very much like ordinary C-code, right? We won't bother with the details for now - suffice it to say that each shader uses main() as an entry point, produces an output (gl_Position and gl_FragColor respectively) and provides at least one setting for us to manipulate from our Java-code (vertex position, and pixel colors).

We don't have a good editor for shader code, so let's make sure we can get all the help we can. OpenGL will report any errors that it encounters, so we can create a function that check and reports on all errors. Keep an eye on your logcat while running your games. Often the game will seem to run fine, even though OpenGL is spewing error messages because you are abusing it. :)

```kotlin
fun checkGLError(func: String?) {
    var error: Int
    while (GLES20.glGetError().also { error = it } != GLES20.GL_NO_ERROR) {
        Log.e(func, "glError $error")
    }
}
```

## **BUILDING THE SHADERS**

We know what steps are needed to build some shaders: upload source code, compile source code, and finally link the compiled code into a finished shader program. When we ask OpenGL to create something for us it does so on the GPU and returns an integer handle, which we can then use when communicating with OpenGL to let it know what objects to act on.

```kotlin
private fun compileShader(type: Int, shaderCode: String): Int {
    assert(type == GLES20.GL_VERTEX_SHADER || type == GLES20.GL_FRAGMENT_SHADER)
    val handle = GLES20.glCreateShader(type) // Create a shader object and store its handle
    GLES20.glShaderSource(handle, shaderCode) // Pass in the code
    GLES20.glCompileShader(handle) // then compile the shader
    Log.d(TAG, "Shader Compile Log: ${GLES20.glGetShaderInfoLog(handle)}")
    checkGLError("compileShader")
    return handle
}

private fun linkShaders(vertexShader: Int, fragmentShader: Int): Int {
    val handle = GLES20.glCreateProgram()
    GLES20.glAttachShader(handle, vertexShader)
    GLES20.glAttachShader(handle, fragmentShader)
    GLES20.glLinkProgram(handle)
    Log.d(TAG, "Shader Link Log: ${GLES20.glGetProgramInfoLog(handle)}")
    checkGLError("linkShaders")
    return handle
}
```

With these two methods we can compile GLSL source code and link two shaders into a program. Let's create a **public** method to help us with this:

```kotlin
fun buildProgram() {
    val vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
    val fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
    glProgramHandle = linkShaders(vertex, fragment)
    // delete the shaders as they're linked into our program now and no longer necessary
    GLES20.glDeleteShader(vertex)
    GLES20.glDeleteShader(fragment)
    //get the handles to our shader settings
    //so that we can manipulate these later
    positionAttributeHandle = GLES20.glGetAttribLocation(glProgramHandle, "position")
    colorUniformHandle = GLES20.glGetUniformLocation(glProgramHandle, "color")
    //activate the program
    GLES20.glUseProgram(glProgramHandle)
    checkGLError("buildProgram")
}
```

Notice "glGetAttribLocation" and "glGetUniformLocation" - these provide us with handles to the attribute- and uniform parameters. The details of uniform and attribute types aren't important to us right now, suffice it to say - they will let us pass values to the shaders before rendering reach entities. But for the curious, here's a TLDR:

- `uniform` are **per-primitive** parameters (constant during an entire draw call), and
- `attribute` are **per-vertex** parameters (typically : positions, normals, colors, UVs, ...).

## **VERTEX INPUT / DEFINING SHAPES**

To start drawing something we have to first give OpenGL some input vertex data. OpenGL is a 3D graphics library so all coordinates that we specify in OpenGL are in 3D (`x`, `y` and `z` coordinate). OpenGL only processes 3D coordinates when they're in a specific range between `-1.0` and `1.0` on all 3 axes (`x`, `y` and `z`). All coordinates within this so called Normalized Device Coordinates range will end up visible on your screen (and all coordinates outside this region won't).

![coordinates.png](img/coordinates.png)

Normalized Device Coordinates *, courtesy of* [LearnOpenGL.com](https://learnopengl.com/Getting-started/Hello-Triangle)

If we want to render a single triangle we want to specify a total of three vertices with each vertex having a 3D coordinate;

```kotlin
val verts = floatArrayOf( // in counterclockwise order:
    0.0f, 0.5f, 0.0f,    // top
    -0.5f, -0.5f, 0.0f,  // bottom left
    0.5f, -0.5f, 0.0f    // bottom right
)
```

Note that the coordinates of the shape are defined in counterclockwise order. The drawing order is important because it defines which side is the front and which side if the back of the shape.

If you have already [followed Google's OpenGL tutorials](https://developer.android.com/training/graphics/opengl) you know how to [create a simple Shape class](https://developer.android.com/training/graphics/opengl/shapes.html). Let's use [their example](https://developer.android.com/training/graphics/opengl/shapes.html) to build a more generic "Mesh"-class that can handle any shape. We can then give our game **Entity** class a **Mesh** member to use for drawing and collision detection.

```kotlin
// find the size of the float type, in bytes
const val SIZE_OF_FLOAT = java.lang.Float.SIZE / java.lang.Byte.SIZE //32bit/8bit = 4 bytes
// number of coordinates per vertex in our meshes
const val COORDS_PER_VERTEX = 3 //X, Y, Z
// number of bytes per vertex
const val VERTEX_STRIDE = COORDS_PER_VERTEX * SIZE_OF_FLOAT

open class Mesh(geometry: FloatArray, drawMode: Int = GLES20.GL_TRIANGLES) {
    private val TAG = "Mesh"
    lateinit var _vertexBuffer: FloatBuffer
    var _vertexCount = 0
    var _drawMode = drawMode

    init{
        setVertices(geometry)
        setDrawmode(drawMode)
    }

    fun setDrawmode(drawMode: Int) {
        assert(drawMode == GLES20.GL_TRIANGLES || drawMode == GLES20.GL_LINES || drawMode == GLES20.GL_POINTS)
        _drawMode = drawMode
    }

    fun setVertices(geometry: FloatArray) {
        // create a floating point buffer from a ByteBuffer
        _vertexBuffer = ByteBuffer.allocateDirect(geometry.size * SIZE_OF_FLOAT)
            .order(ByteOrder.nativeOrder()) // use the device hardware's native byte order
            .asFloatBuffer()
        _vertexBuffer.put(geometry) //add the coordinates to the FloatBuffer
        _vertexBuffer.position(0) // set the buffer to read the first coordinate
        _vertexCount = geometry.size / COORDS_PER_VERTEX
    }

    fun vertexStride() = VERTEX_STRIDE
    fun coordinatesPerVertex() = COORDS_PER_VERTEX

}
```

Why do we have to mess around with [ByteBuffers](https://developer.android.com/reference/java/nio/ByteBuffer) in setVertices()? It's because we code in Java / Kotlin, but the underlying implementation of OpenGL ES is written in native C. Before we pass our data to OpenGL, we need to convert it into a form that it’s going to understand. Java and the native system might not store their bytes in the same order, so we use a special set of buffer classes and create a ByteBuffer large enough to hold our data, and tell it to store its data using the native byte order. We then convert it into a FloatBuffer so that we can use it to hold floating-point data. Finally, we copy our array into the buffer.

Unlike Google's sample code, we don't specify a **color** member for our shape. We will put color into the Entity instead. This way any number of Entities can share the **same** Mesh-instance, and still render differently.

Let's whip up the boilerplate for a new GLEntity type, and then make a Player with it:

```kotlin
//re-usable singleton TriangleMesh
object Triangle{
    val mesh = Mesh(floatArrayOf( // in counterclockwise order:
        0.0f, 0.5f, 0.0f,  // top
        -0.5f, -0.5f, 0.0f,  // bottom left
        0.5f, -0.5f, 0.0f // bottom right
    ), GLES20.GL_TRIANGLES)
}

open class GLEntity {
    lateinit var _mesh: Mesh
    var _color = floatArrayOf(1.0f, 1.0f, 1.0f, 1.0f) //RGBA, default white
    var _x = 0.0f
    var _y = 0.0f
    var _depth = 0.0f //we'll use _depth for z-axis
    var _scale = 1f
    var _rotation = 0f

    open fun update(dt: Double) {}

    open fun render() {
        GLManager.draw(_mesh, _color); //TO DO: implement draw() in GLManager!
    }

    open fun onCollision(that: GLEntity?) {}

    fun setColors(colors: FloatArray) {
        assert(colors.size == 4)
        setColors(colors[0], colors[1], colors[2], colors[3])
    }

    fun setColors(r: Float, g: Float, b: Float, a: Float) {
        _color[0] = r //red
        _color[1] = g //green
        _color[2] = b //blue
        _color[3] = a //alpha (transparency)
    }
}
```

**And a Player-entity:**

```kotlin
class Player(x: Float, y: Float) : GLEntity() {
    private  val TAG = "Player"
    init {
        _x = x
        _y = y
        _mesh = Triangle.mesh
    }
    override fun update(dt: Double) {}
}
```

## **DRAWING SHAPES**

With our new GLEntity and Mesh in place we can finally finish **GLManager** by adding support for actually drawing our geometries! Once again we will borrow most of the details from [Google's excellent articles](https://developer.android.com/training/graphics/opengl/draw) and sample code!

Let's first create the public interface to hide the complexity of a draw call:

```kotlin
fun draw(model: Mesh, color: FloatArray) {
    setShaderColor(color)
    uploadMesh(model._vertexBuffer)
    drawMesh(model._drawMode, model._vertexCount)
}
```

It relies on three private methods to a) configure the shader, b) upload the geometry to the GPU and c) render the geometry to the screen.

```kotlin
private fun setShaderColor(color: FloatArray) {
    val COUNT = 1
    // set color for drawing the pixels of our geometry
    GLES20.glUniform4fv(colorUniformHandle, COUNT, color, OFFSET)
    checkGLError("setShaderColor")
}

private fun uploadMesh(vertexBuffer: FloatBuffer) {
    val NORMALIZED = false
    // get a handle to a region of the GPU memory
    GLES20.glEnableVertexAttribArray(positionAttributeHandle)
    // upload the vertex data to that region, and tell the OpenGL exactly how it's laid out
    GLES20.glVertexAttribPointer(
        positionAttributeHandle, COORDS_PER_VERTEX,
        GLES20.GL_FLOAT, NORMALIZED, VERTEX_STRIDE,
        vertexBuffer
    )
    checkGLError("uploadMesh")
}

private fun drawMesh(drawMode: Int, vertexCount: Int) {
    assert(drawMode == GLES20.GL_TRIANGLES || drawMode == GLES20.GL_LINES || drawMode == GLES20.GL_POINTS)
    // draw the vertices that we've uploaded to the GPU
    GLES20.glDrawArrays(drawMode, OFFSET, vertexCount)
    // disable vertex array
    GLES20.glDisableVertexAttribArray(positionAttributeHandle)
    checkGLError("drawMesh")
}
```

Once you have all this code in place, drawing the Player-entity just requires a call to the `render()` method from within our Game's `onDrawFrame()` callback:

```kotlin
private val _player = Player(0.0f, 0.0f)

override fun onSurfaceCreated(unused: GL10, p1: EGLConfig) {
    Log.d(TAG, "onSurfaceCreated")
    val red = hexColorToFloat(bgColor.red)
    val green = hexColorToFloat(bgColor.green)
    val blue = hexColorToFloat(bgColor.blue)
    val alpha = 1.0f
    GLES20.glClearColor(red, green, blue, alpha)
    GLManager.buildProgram()
}

override fun onDrawFrame(unused: GL10) {
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
    _player.render();
}
```

If everything compiles and runs (check your logcat for information - particularly the output of our checkGLError method!), your game should look like this:

![screenshot.png](img/screenshot.png)

A slightly stretched white triangle, rendered mind-boggingly fast. :P

The reason the shape is skewed is due to the fact that the object’s vertices have not been corrected for the proportions of the screen area where the `GLSurfaceView` is displayed. We can fix that problem using a projection and camera view in the next article!
