# Adding asteroids!

The original Asteroids used 3 different, hard-coded, shapes for the Asteroids. I am far too lazy to code geometry by hand, so let's write some code that can generate polygons for us instead!

Add this to your **Mesh.kt** (outside of the class):

```kotlin
fun generateLinePolygon(numPoints: Int, radius: Float): FloatArray {
    assert(numPoints > 2, { "a polygon requires at least 3 points." })
    val numVerts = numPoints * 2 //we render lines, and each line requires 2 points
    val verts = FloatArray(numVerts * COORDS_PER_VERTEX)
    val step = 2.0 * PI / numPoints
    var i = 0
    var point = 0
    while (point < numPoints) { //generate verts on circle, 2 per point
        var theta = point * step
        verts[i++] = (cos(theta) * radius).toFloat() //X
        verts[i++] = (sin(theta) * radius).toFloat() //Y
        verts[i++] = 0f //Z
        point++
        theta = point * step
        verts[i++] = (cos(theta) * radius).toFloat() //X
        verts[i++] = (sin(theta) * radius).toFloat() //Y
        verts[i++] = 0f //Z
    }
    return verts
}
```

And then create a new GLEntity child-class, for the Asteroids:

```kotlin
import android.opengl.GLES20
class Asteroid(x: Float, y: Float, points: Int) : GLEntity(){
    init{
        assert(points >= 3, {"triangles or more, please. :)"})
        _x = x
        _y = y
        val radius = 6.0
        _mesh = Mesh(
            generateLinePolygon(points, radius),
            GLES20.GL_LINES
        )
    }
}
```

The third argument to this constructor - points - let you decide what type of polygon to generate. 3 points = triangle, 4 points = square, 5 points = pentagon etc. Create a list of Asteroids in Game, and pass different numbers for them, you should see something like this:

![Asteroid01.gif](img/Asteroid01.gif) <!-- missing image: Asteroid01.gif -->

11 instances of Asteroids, with "points" ranging from 3-13. You see that the more points you add, the closer you get to a smooth circle. Also notice that the Ship's triangle appears up-side-down. Refer to the previous article ("Adding static entities") for a solution that allows you to flip a mesh over any axis.

Alright - that's a good start for the visuals. Now we need to make our GLEntity dynamic so they can move about a bit - the Player animation (in my code) is currently taking place in the render() call, that's not koscher. Let's update GLEntity with an update() and a couple of velocity members.

## MAKING THINGS MOVE

```kotlin
//GLEntity.kt lateinit var _mesh: Mesh
var _color = floatArrayOf(1.0f, 0.0f, 0.0f, 1.0f) //default white
var _depth = 0f //we'll use _depth for z-axis if we need to entities
var _scale = 1f
var _rotation = 0f //angle in degrees
var _x = 0f
var _y = 0f
var _velX = 0f
var _velY = 0f
```

```kotlin
open fun update(dt: Float) {
    _x += _velX * dt;
    _y += _velY * dt;
    if(_y > WORLD_HEIGHT/2f){
        setColors(1f, 0f, 0f, 1f);
    }else{
        setColors(1f, 1f, 1f, 1f);
    }
}
```

Every frame we add our velocity (meters per second) to our position. And just to help with visualizing / debugging, if the entity finds itself on the lower half of the screen, I draw it red.

Let's give the Asteroids some velocities in their constructor:

```kotlin
private const val MAX_VEL = 8f
private const val MIN_VEL = -8f

fun between(min: Float, max: Float): Float = min + Random.nextFloat() * (max - min)

class Asteroid(x: Float, y: Float, points: Int) : GLEntity(){
    init{
        assert(points >= 3, {"triangles or more, please. :)"})
        _x = x
        _y = y
        _velX = between(MIN_VEL, MAX_VEL)
        _velY = between(MIN_VEL, MAX_VEL)
[...]
```

## ADDING UPDATE() & RENDER() TO GAME

We need to call our new update() regularly from Game, same as always. We've done all our work in the onDrawFrame()-callback. That's not ideal - you really don't want to do any time-consuming work on the render thread. **But**, before we go spinning up new threads to run out update(), let's do the second-best thing and re-factor onDrawFrame() to split the work over the more familiar functions:

```kotlin
//Game.kt
```

```kotlin
var SECOND_IN_NANOSECONDS: Long = 1000000000
var MILLISECOND_IN_NANOSECONDS: Long = 1000000
var NANOSECONDS_TO_MILLISECONDS = 1.0f / MILLISECOND_IN_NANOSECONDS
var NANOSECONDS_TO_SECONDS = 1.0f / SECOND_IN_NANOSECONDS
```

```kotlin
override fun onDrawFrame(unused: GL10?) {
    update()
    render()
}

//trying a fixed time-step with accumulator, courtesy of
//   https://gafferongames.com/post/fix_your_timestep/
val dt = 0.01f
var accumulator = 0.0f
var currentTime = (System.nanoTime() * NANOSECONDS_TO_SECONDS).toFloat()
private fun update() {
    val newTime = (System.nanoTime() * NANOSECONDS_TO_SECONDS).toFloat()
    val frameTime = newTime - currentTime
    currentTime = newTime
    accumulator += frameTime
    while (accumulator >= dt) {
        for (a in _asteroids) {
            a.update(dt)
        }
        _player.update(dt)
        accumulator -= dt
    }
}

private fun render() {
    GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT) //clear buffer to background color
    val offset = 0
    val left = 0f
    val right = METERS_TO_SHOW_X
    val bottom = METERS_TO_SHOW_Y
    val top = 0f
    val near = 0f
    val far = 1f
    Matrix.orthoM(_viewportMatrix, offset, left, right, bottom, top, near, far)
    _border.render(_viewportMatrix)
    for (s in _stars) {
        s.render(_viewportMatrix)
    }
    for (a in _asteroids) {
        a.render(_viewportMatrix)
    }
    _player.render(_viewportMatrix)
}
```

![Asteroid02.gif](img/Asteroid02.gif) <!-- missing image: Asteroid02.gif -->

## BOUNDS AND WORLD-WRAPPING

To stop the entities from leaving the game world, or better yet, to make them world-wrap like in the original game, we need some way to check their bounds. At the moment our GLEntity have no concept of width, height, radius or even registration point. We need those things to do bounds checking (and later; collision detection). The Mesh is our Entity's physical geometry, so it makes sense to use that class to keep track of all dimensions. We'll do this in a couple of steps:

a) creation of a 3D point class, to help us keep track of vertex coordinates, b) adding width, height and a method to calculate the bounds of the Mesh, c) using the improved Mesh to implement bounds checking and world wrapping in the GLEntity class

So, let's start with writing a class for storing a 3D point:

```kotlin
import kotlin.math.abs
import kotlin.math.sqrt
```

```kotlin
class Point3D {
    var _x = 0.0f
    var _y = 0.0f
    var _z = 0.0f

    constructor() {}
    constructor(x: Float, y: Float, z: Float) {
        set(x, y, z)
    }

    constructor(p: FloatArray) {
        set(p)
    }

    operator fun set(x: Float, y: Float, z: Float) {
        _x = x
        _y = y
        _z = z
    }

    fun set(p: FloatArray) {
        assert(p.size == 3)
        _x = p[0]
        _y = p[1]
        _z = p[2]
    }

    fun distanceSquared(that: Point3D): Float {
        val dx = _x - that._x
        val dy = _y - that._y
        val dz = _z - that._z
        return dx * dx + dy * dy + dz * dz
    }

    fun distance(that: Point3D): Float {
        val dx = _x - that._x
        val dy = _y - that._y
        val dz = _z - that._z
        return sqrt((dx * dx + dy * dy + dz * dz))
    }

    fun distanceL1(that: Point3D): Float {
        return abs(_x - that._x) + abs(_y - that._y) + abs(
            _z - that._z
        )
    }
}
```

With Point3D available we can turn our eyes the Mesh-class. The Mesh holds all the vertices that make up the geometry of our entities, so that's where we we can find out how wide, tall and deep our objects are. Open Mesh.kt and add five new members, a method to calculate all their values, and some convenient accessors:

```kotlin
const val X = 0;
const val Y = 1;
const val Z = 2;
```

```kotlin
open class Mesh(geometry: FloatArray, drawMode: Int = GLES20.GL_TRIANGLES) {
    private val TAG = "Mesh"
    lateinit var _vertexBuffer: FloatBuffer
    var _vertexCount = 0
    var _drawMode = drawMode
    var _width = 0f
    var _height = 0f
    var _depth = 0f
    var _radius = 0f
    var _min = Point3D()
    var _max = Point3D()
```

```kotlin
open fun updateBounds() {
    var minX = Float.MAX_VALUE
    var minY = Float.MAX_VALUE
    var minZ = Float.MAX_VALUE
    var maxX = -Float.MAX_VALUE
    var maxY = -Float.MAX_VALUE
    var maxZ = -Float.MAX_VALUE
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        val x = _vertexBuffer[i + X]
        val y = _vertexBuffer[i + Y]
        val z = _vertexBuffer[i + Z]
        minX = min(minX, x)
        minY = min(minY, y)
        minZ = min(minZ, z)
        maxX = max(maxX, x)
        maxY = max(maxY, y)
        maxZ = max(maxZ, z)
        i += COORDS_PER_VERTEX
    }
    _min[minX, minY] = minZ
    _max[maxX, maxY] = maxZ
    _width = maxX - minX
    _height = maxY - minY
    _depth = maxZ - minZ
    _radius = max(max(_width, _height), _depth) * 0.5f
}

open fun left()    = _min._x
open fun right()   = _max._x
open fun top()     = _min._y
open fun bottom()  = _max._y
open fun centerX() = _min._x + _width * 0.5f
open fun centerY() = _min._y + _height * 0.5f
```

We can use a radius to calculate a bounding-circle, which makes for a great and fast rejection test before running more expensive intersection tests. I use the largest dimension when calculating the radius so that I don't reject possible collisions.

**Make sure that you call updateBounds() whenever the mesh changes** - such as at the end of setVertices() and when you rotate or scale the mesh.

```kotlin
    fun setVertices(geometry: FloatArray) {
        // create a floating point buffer from a ByteBuffer
        _vertexBuffer = ByteBuffer.allocateDirect(geometry.size * SIZE_OF_FLOAT)
            .order(ByteOrder.nativeOrder()) // use the device hardware's native byte order
            .asFloatBuffer()
        _vertexBuffer.put(geometry) //add the coordinates to the FloatBuffer
        _vertexBuffer.position(0) // set the buffer to read the first coordinate
        _vertexCount = geometry.size / COORDS_PER_VERTEX
        updateBounds()
    }
```

With these values in place we can update our GLEntity to perform world-wrapping. This can get messy so it's a good idea to simplify the game state first! For example: make all entities move in a one direction, and make the viewport larger so you can see outside the edges of the world. Focus on one axis at a time:

```kotlin
//GLEntity.kt
```

```kotlin
open fun update(dt: Float) {
    _x += _velX * dt;
    _y += _velY * dt;

    if(left() > WORLD_WIDTH){
        setRight(0f);
    }else if(right() < 0f){
        setLeft(WORLD_WIDTH);
    }

    if(_y > WORLD_HEIGHT/2f){
        setColors(1f, 0f, 0f, 1f);
    }else{
        setColors(1f, 1f, 1f, 1f);
    }
    _rotation++
}

fun left() =  _x + _mesh.left()
fun right()=  _x + _mesh.right()
fun setLeft(leftEdgePosition: Float) {
    _x = leftEdgePosition - _mesh.left()
}
fun setRight(rightEdgePosition: Float) {
    _x = rightEdgePosition - _mesh.right()
}
```

![asteroids_03.gif](img/asteroids_03.gif)

After going completely out-of-bounds, they teleport to the other side. It's important that they don't re-appear *inside* the world, but rather spawn just outside of it.

Now do the same on the other axis:

```kotlin
open fun update(dt: Float) {
[...]
    if(top() > WORLD_HEIGHT){
        setBottom(0f);
    }else if(bottom() < 0f){
        setTop(WORLD_HEIGHT);
    }
[...]
}
```

```kotlin
fun top() =  _y + _mesh.top()
fun bottom() = _y + _mesh.bottom()
fun setTop(topEdgePosition: Float) {
    _y = topEdgePosition - _mesh.top()
}
fun setBottom(bottomEdgePosition: Float) {
    _y = bottomEdgePosition - _mesh.bottom()
}
```

![asteroids_04.gif](img/asteroids_04.gif)

And finally, re-set the viewport and world dimensions, and enjoy the show. :)

![Asteroid05.gif](img/Asteroid05.gif) <!-- missing image: Asteroid05.gif -->
