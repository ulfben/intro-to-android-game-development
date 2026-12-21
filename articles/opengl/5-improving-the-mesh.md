# Improving the Mesh

Our Mesh-class started out as little more than a container for the native ByteBuffer that [we need to feed vertex-coordinates to OpenGL](https://developer.android.com/training/graphics/opengl/shapes.html). We then added features to calculate the bounds of a Mesh, to aid us in all kind of game logic. Now that our meshes can provide us with width, height we should strongly consider completing the package by also letting us *set* those values on a mesh.

The vertex data we've used so far have no scale or common registration point. The Player-entity is made up of a triangle that stretches between [-0.5, 0.5] on all axis with the [0,0] (origo) at the center of the mesh. I have to scale the Player up (5x!) to even see it in my 180 units wide viewport. The Border-entity is made of a rectangle that stretches from [0, WORLD_WIDTH] and whose [0,0] is at the top-left of the mesh! The Asteroids are all generated at runtime with [0,0] at the center of a circle.

In a small game it's doable to manually keep track of all these things, but in any project of reasonable size you are going to need a way to normalize all models and control their dimensions and registrations points.

## NORMALIZING A 3D MESH

To normalize a mesh we need to scale all vertices so they fall within [-1, 1] on all axis. The math to achieve this is not at all hard to understand, even though the code might look a bit harrowing. The general formula is:

```kotlin
2.0 * (x-minX)/(maxX-minX) - 1.0; //repeat for y and z, for each vertex
```

(maxX-minX) is the **width** of the model, or **height** and **depth** for the other axis. Our models are flat and don't have any depth: (maxZ-minZ) is **0**. Division by zero is undefined behavior and likely to crash our application.

Thankfully we can always replace a division with multiplication (eg: 4/2 is the same as 4 * 0.5). That's what's going on at the top of this method. I calculate the inverse width, height and depth so I can use multiplication and avoid all branching in the loop:

```kotlin
//scale mesh to normalized device coordinates [-1.0, 1.0]
open fun normalize() {
    val inverseW = if (_width == 0.0f) 0.0f else (1f / _width)
    val inverseH = if (_height == 0.0f) 0.0f else (1f / _height)
    val inverseD = if (_depth == 0.0f) 0.0f else (1f / _depth)
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        val dx = (_vertexBuffer[i + X] - _min._x) //"d" for "delta" or "difference"
        val dy = (_vertexBuffer[i + Y] - _min._y)
        val dz = (_vertexBuffer[i + Z] - _min._z)
        val xNorm = 2.0f * (dx * inverseW) - 1.0f //(dx * inverseW) is equivalent to (dx / _width)
        val yNorm = 2.0f * (dy * inverseH) - 1.0f //but avoids the risk of division-by-zero.
        val zNorm = 2.0f * (dz * inverseD) - 1.0f
        _vertexBuffer.put(i + X, xNorm)
        _vertexBuffer.put(i + Y, yNorm)
        _vertexBuffer.put(i + Z, zNorm)
        i += COORDS_PER_VERTEX
    }
    updateBounds()
    assert(_min._x >= -1.0f && _max._x <= 1.0f,
        { "normalized x[${_min._x} , ${_max._x}] expected x[-1.0, 1.0]" }
    )
    assert(_min._y >= -1.0f && _max._y <= 1.0f,
        { "normalized y[${_min._y} , ${_max._y}] expected y[-1.0, 1.0]" }
    )
    assert(_min._z >= -1.0f && _max._z <= 1.0f,
        { "normalized z[${_min._z} , ${_max._z}] expected z[-1.0, 1.0]" }
    )
}
```

After running normalize() on a mesh the [0,0] coordinate will always be in the center of the model. That's super useful for a game developer! Now, as soon as you start normalizing your entities meshes you'll notice two problems; **1:** they'll appear very small in the game world and **2:** in the case of Border, it ends up in the wrong location!

![mesh_01.gif](img/mesh_01.gif)

My viewport is 160x90. All entities are normalized and thus a maximum 2x2 units (stretching from -1f - 1f). Note the Border, scrunged up and centered at the top-left corner. Let's fix the size first, and then the Border location.

## SCALING A MESH

Scaling a model is super simple - just multiply every vertex with a scaling factor:

```kotlin
fun scale(xFactor: Double, yFactor: Double, zFactor: Double) {
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        _vertexBuffer.put(i + X, (_vertexBuffer[i + X] * xFactor).toFloat())
        _vertexBuffer.put(i + Y, (_vertexBuffer[i + Y] * yFactor).toFloat())
        _vertexBuffer.put(i + Z, (_vertexBuffer[i + Z] * zFactor).toFloat())
        i += COORDS_PER_VERTEX
    }
    updateBounds()
}
```

Once you have a generic scaling method like this you can provide a bunch of super-handy actions by delegating work to it:

```kotlin
fun scale(factor: Float) = scale(factor, factor, factor)
fun scaleX(factor: Float) = scale(factor, 1.0f, 1.0f)
fun scaleY(factor: Float) = scale(1.0f, factor, 1.0f)
fun scaleZ(factor: Float) = scale(1.0f, 1.0f, factor)
fun flipX() = scaleX(-1.0f)
fun flipY() = scaleY(-1.0f)
fun flipZ() = scaleZ(-1.0f)
```

None of these require the mesh to be normalized - they will work fine a mesh of any size. But here comes the coup de grâce - with a normalized mesh we can set exact dimensions entirely **in terms of scaling**!

```kotlin
fun setWidthHeight(w: Float, h: Float) {
    normalize() //a normalized mesh is centered at [0,0] and ranges from [-1,1]
    scale(
        (w * 0.5f),
        (h * 0.5f),
        1.0f
    ) //meaning we now scale from the center, so *0.5 (radius)
}
```

Now we can let the Entity's themselves control the size of their mesh!

## GIVING GLENTITY CONTROL OF WIDTH / HEIGHT

Add _width and _height to GLEntity, and then let's go update some constructors!

```kotlin
GLEntity.kt
```

```kotlin
var _width = 0.0f
var _height = 0.0f
```

**Player.kt**

```kotlin
class Player(x: Float, y: Float) : GLEntity() {
    private  val TAG = "Player"
    init {
        _x = x
        _y = y
        _width = 8f; //TO DO: gameplay values! move to configs
        _height = 12f;
        _mesh = Triangle.mesh
        _mesh.setWidthHeight(_width, _height);
        _mesh.flipY();
    }
```

![mesh_02.png](img/mesh_02.png)

Player, with a flipped and properly scaled mesh!

Now let's fix that poor border. **In Game.kt**, make sure the border is positioned in the center of the world, instead of the corner:

```kotlin
// spawn Border at the center of the world now!
```

```kotlin
val _border = Border(WORLD_WIDTH/2f, WORLD_HEIGHT/2f, WORLD_WIDTH, WORLD_HEIGHT)
```

```kotlin
//Border.kt
```

```kotlin
class Border(x: Float, y: Float, worldWidth: Float, worldHeight: Float) :
    GLEntity() {
    init {
        _x = x
        _y = y
        _width = worldWidth-1.0f; //-1 so the border isn't obstructed by the screen edge
        _height = worldHeight-1.0f;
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
        _mesh.setWidthHeight(_width, _height); //will automatically normalize the mesh!
    }
}
```

![mesh_03.gif](img/mesh_03.gif)

Border is fixed!

Lastly we can adjust our **Asteroids.kt**

```kotlin
class Asteroid(x: Float, y: Float, points: Int) : GLEntity(){
    init{
        assert(points >= 3, {"triangles or more, please. :)"})
        _x = x
        _y = y
        _width = 12f; //TO DO: gameplay settings
        _height = _width;
        _velX = between(MIN_VEL, MAX_VEL)
        _velY = between(MIN_VEL, MAX_VEL)
        val radius = _width*0.5f
        _mesh = Mesh(
            generateLinePolygon(points, radius),
            GLES20.GL_LINES
        )
        _mesh.setWidthHeight(_width, _height);
    }
}
```

Et voila!

![mesh_04.gif](img/mesh_04.gif)

We are back at where we started, only now in a much better place to add interaction or more complex assets.

## ROTATION?

You've seen my entities rotate throughout these articles. That's handled by the GLEntity, applying _rotation to the model matrix when rendering. That is - I am **not** modifying the Mesh to rotate the entity. But that doesn't mean we **can't** rotate a mesh, and sometimes that's really useful feature to have!

Here's the same math I used to animate the Player before, but applied to all the vertices in a mesh:

```kotlin
private fun rotate(axis: Int, theta: Float) {
    assert(axis == X || axis == Y || axis == Z)
    val sinTheta = sin(theta)
    val cosTheta = cos(theta)
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        val x = _vertexBuffer[i + X]
        val y = _vertexBuffer[i + Y]
        val z = _vertexBuffer[i + Z]
        if (axis == Z) {
            _vertexBuffer.put(i + X, (x * cosTheta - y * sinTheta))
            _vertexBuffer.put(i + Y, (y * cosTheta + x * sinTheta))
        } else if (axis == Y) {
            _vertexBuffer.put(i + X, (x * cosTheta - z * sinTheta))
            _vertexBuffer.put(i + Z, (z * cosTheta + x * sinTheta))
        } else if (axis == X) {
            _vertexBuffer.put(i + Y, (y * cosTheta - z * sinTheta))
            _vertexBuffer.put(i + Z, (z * cosTheta + y * sinTheta))
        }
        i += COORDS_PER_VERTEX
    }
    updateBounds()
}
fun rotateX(theta: Float) =  rotate(X, theta)
fun rotateY(theta: Float) = rotate(Y, theta)
fun rotateZ(theta: Float) = rotate(Z, theta)
```

What is theta? It's an angle expressed in [radians](https://en.wikipedia.org/wiki/Radian). Most math functions (like cos and sin) expects radians. Converting between degrees and radians is trivial:

```kotlin
public const val TO_DEG = 180.0f/PI.toFloat();
public const val TO_RAD = PI.toFloat()/180.0f;
```

```kotlin
degrees = radians * TO_DEG; //convert radians to degrees
radians = degrees * TO_RAD; //convert degrees to radians
```

A word of advice: treat your meshes as constants after loading them. Apply all the changes you need to the geometry, once, at load. Rotation might be useful for example to make sure our mesh is facing the same direction as the entity is supposed to be (_rotation).

For example, you can now be sneaky and condense the Border constructor even further - **generating** a 4-point polygon and rotating it to align the points with the screen corner:

```kotlin
class Border(x: Float, y: Float, worldWidth: Float, worldHeight: Float) :
    GLEntity() {
    init {
        _x = x
        _y = y
        _width = worldWidth-1.0f; //-1 so the border isn't obstructed by the screen edge
        _height = worldHeight-1.0f;
        setColors(1f, 0f, 0f, 1f) //RED for visibility
        val points = 4
        val radius = 10.0f
        _mesh = Mesh(generateLinePolygon(points, radius), GLES20.GL_LINES)
        _mesh.rotateZ(45.0f * TO_RAD); //rotate 45 degrees to align with the screen corners.
        _mesh.setWidthHeight(_width, _height); //will automatically normalize the mesh!
    }
}
```

Try it with and without the rotation. :)
