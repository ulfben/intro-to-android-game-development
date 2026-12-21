# Collision Detection

![collision01.gif](img/collision01.gif)

Solving collision detection requires us to balance a couple of competing concerns; accuracy, frame budget and game play needs. In a complex, physics-heavy, game you'll spend a considerable part of your frame budget calculating intersections with exact point of contact, depth of penetration, direction- and forces of all volumes involved, and so on.

Thankfully we don't need that amount of detail - we just want to know if entities overlapping. This type of question can be answered much faster, though the math involved is not entirely trivial. The best strategy is to start with the problem space: define what collision types actually matter to the game, simplify all geometries as far as possible (circles and axis-aligned geometries == your best friends!), and then add complexity only where it actively improves game feel.

We want to test bullets against asteroids, and asteroids against the player ship. We might, if we're feeling adventurous, also want asteroids to be able to bump each-other?

**Bullet-vs-Asteroids:** the bullet will be moving relatively fast and result in instantaneous destruction of both entities. Ergo: we don't need anything exact - it doesn't matter if the destruction happens on the exact frame that the bullet intersect the Asteroid. The biggest problem with fast moving objects is going to be **tunneling.** That is: if the asteroid is very small and the bullet travels very fast it might travel all the way through it in a single update step. The proper solution is to implement "swept shape"-tests, but it's way easier to a) limit the speed of the bullet, b) run update() more frequently (smaller time-step) and c) avoid thin entities (giving the bullet radius would help a lot!).

**Asteroid-vs-Player:** involves lower velocities, and a lot more player focus, so any discrepancies here will be super obvious. What's most important here is not accuracy, but fairness. This is not the same as **being** fair - as a matter of fact I often use a slightly smaller collision mesh for the player object so they can get away with small mistakes, *just* skirting by a threat. If we implement a teleport power-up we might have to make sure that our collision detection handles the case of the ship being **inside** an Asteroid.

**Asteroid-vs-Asteroids:** you could bring basic "billiard ball physics" into the game, to let Asteroids bounce against each-other (trading velocities). The problem you tend to run into here is that entities start oscillating between each-other. We resolve one collision at a time so it's possible (and likely) that one collision pair is separated and moved into another entity! For example: Entities A, B and C are close together. We detect that A and B is colliding and separates them, which moves B into C. Then B and C will be separated, moving B back into A. **BUT** you don't have to solve that mess; you can quite simply change the game instead. Limit the density of Asteroids in the world to make the situation unlikely. (eg: fewer asteroids, bigger world, and make sure they always spawn separated!)

## GETTING STARTED:

Let's start with the simplest case, get the most basic collision detection in place first, so we can wire up all the "plumbing" and get the game logic in place. Let's start with the same solution we wrote for our platformer - the Axis-Aligned Bounding Box test and the matching overlap test. Also; let's make the Asteroids round by giving them >10 corners.

```kotlin
open class GLEntity {
  [...]

    var _isAlive = true
    open fun isDead(): Boolean {
        return !_isAlive
    }

    open fun onCollision(that: GLEntity) {
        _isAlive = false
    }

    open fun isColliding(that: GLEntity): Boolean {
        if (this === that) {
            throw AssertionError("isColliding: You shouldn't test Entities against themselves!")
        }
        return isAABBOverlapping(this, that)
    }

    open fun centerX(): Float {
        return _x //assumes our mesh has been centered on [0,0] (normalized)
    }

    open fun centerY(): Float {
        return _y //assumes our mesh has been centered on [0,0] (normalized)
    }
}

//a basic axis-aligned bounding box intersection test.
//https://gamedev.stackexchange.com/questions/586/what-is-the-fastest-way-to-work-out-2d-bounding-box-intersection
fun isAABBOverlapping(a: GLEntity, b: GLEntity): Boolean {
    return !(a.right() <= b.left() || b.right() <= a.left() || a.bottom() <= b.top() || b.bottom() <= a.top())
}

//a more refined AABB intersection test
//returns true on intersection, and sets the least intersecting axis in overlap
val overlap = PointF(0f, 0f); //re-usable PointF for collision detection. Assumes single threading.

@SuppressWarnings("UnusedReturnValue")
fun getOverlap(a: GLEntity, b: GLEntity, overlap: PointF): Boolean {
    overlap.x = 0.0f;
    overlap.y = 0.0f;
    val centerDeltaX = a.centerX() - b.centerX();
    val halfWidths = (a._width + b._width) * 0.5f;
    var dx = Math.abs(centerDeltaX); //cache the abs, we need it twice

    if (dx > halfWidths) return false; //no overlap on x == no collision

    val centerDeltaY = a.centerY() - b.centerY();
    val halfHeights = (a._height + b._height) * 0.5f;
    var dy = Math.abs(centerDeltaY);

    if (dy > halfHeights) return false; //no overlap on y == no collision

    dx = halfWidths - dx; //overlap on x
    dy = halfHeights - dy; //overlap on y
    if (dy < dx) {
        overlap.y = if (centerDeltaY < 0f) -dy else dy;
    } else if (dy > dx) {
        overlap.x = if (centerDeltaX < 0) -dx else dx;
    } else {
        overlap.x = if (centerDeltaX < 0) -dx else dx;
        overlap.y = if (centerDeltaY < 0) -dy else dy;
    }
    return true;
}
```

![collision02.gif](img/collision02.gif)

**Spoilers:** Axis Aligned Bounding Boxes don't work great for rotating shapes. The bounding box grows and give too many false positives.

A small update to **Bullet.kt** - change "isAlive()" to isDead() and let it override the method we just added to the GLEntity base class;

```kotlin
override fun isDead(): Boolean {
    return _ttl < 1
}
```

Time for plumbing: let's add a collision test and a method for cleaning out dead entities to our Game-class:

```kotlin
//Game.kt
```

```kotlin
fun maybeFireBullet(source: GLEntity): Boolean {
    for (b in _bullets) {
        if (b.isDead()) {
            b.fireFrom(source)
            return true
        }
    }
    return false
}

private fun collisionDetection() {
    for (b in _bullets) {
        if (b.isDead()) { continue } //skip dead bullets
        for (a in _asteroids) {
            if (a.isDead()) { continue } //skip dead asteroids
            if (b.isColliding(a)) {
                b.onCollision(a) //notify each entity so they can decide what to do
                a.onCollision(b)
            }
        }
    }
}

fun removeDeadEntities() {
    val count = _asteroids.size
    for (i in count - 1 downTo 0) {
        if (_asteroids[i].isDead()) {
            _asteroids.removeAt(i)
        }
    }
}
```

removeDeadEntities will change the length of the entity lists it works on. That means two things. First: you have to iterate backwards over the lists, so the loop index doesn't go out of bounds when the list shrinks. Second: you can only call this method safely at the end of a frame. Never allow your lists to change length in the middle of an update!

```kotlin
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
        for (b in _bullets) {
            if (b.isDead()) { continue }
            b.update(dt)
        }
        _player.update(dt)

        collisionDetection();
        removeDeadEntities();

        accumulator -= dt
    }
}
```

![collision03.gif](img/collision03.gif)

Alright - we can kill round Asteroids! We'll get the more complex shapes back in a bit, but let's do the next easiest thing first. Let's see if we can get Asteroids to kill the player! Simplify first - let's treat both Player and Asteroid as circles. Reason being: circles are unaffected by rotation, and circle-circle collision is incredibly cheap to evaluate.

All we have to do is calculate the distance between the circles' centers. If that distance is less than their combined radii they must be overlapping. A naive implementation looks like this:

```kotlin
fun areBoundingSpheresOverlapping(a: GLEntity, b: GLEntity): Boolean {
    val dx = a.centerX() - b.centerX() //delta x
    val dy = a.centerY() - b.centerY() //delta y
    val distance = sqrt(dx * dx + dy * dy)
    val minDistance = a.radius() + b.radius()
    return distance < minDistance
}
```

But calculating a square root is expensive! We're much better off squaring minDistance and doing the comparison directly with the squared distance:

```kotlin
fun areBoundingSpheresOverlapping(a: GLEntity, b: GLEntity): Boolean {
    val dx = a.centerX() - b.centerX() //delta x
    val dy = a.centerY() - b.centerY()
    val distanceSq = dx * dx + dy * dy
    val minDistance = a.radius() + b.radius()
    val minDistanceSq = minDistance * minDistance
    return distanceSq < minDistanceSq
}
```

Add Let's add areBoundingSpheresOverlapping to **GLEntity.kt** (in the package, not in the class), and then add the radius() method to the **GLEntity class**:

```kotlin
open fun radius(): Float {
    //use the longest side to calculate radius
    return if (_width > _height) _width * 0.5f else _height * 0.5f
}
```

```kotlin
//Player.kt
```

```kotlin
override fun isColliding(that: GLEntity): Boolean {
    return areBoundingSpheresOverlapping(this, that)
}
```

```kotlin
//Game.kt
```

```kotlin
for (a in _asteroids) {
    if (a.isDead()) { continue }
    if (_player.isColliding(a)) {
        _player.onCollision(a)
        a.onCollision(_player)
    }
}
```

![Projectiles03.gif](img/Projectiles03.gif) <!-- missing image: Projectiles03.gif -->
![Projectiles04.gif](img/Projectiles04.gif) <!-- missing image: Projectiles04.gif -->
The logic works and is consistent independent of the player orientation. But the bounding circle is wider that the ship so anything come from the side registers a collision too early.

![collision04.gif](img/collision04.gif)

![collision05.gif](img/collision05.gif)

For a first, dirt-cheap, test this is great. We can use it as a first rejection test and follow it up with a second, more detailed, test when the circle-circle check tells us we *might*be colliding.

## VERTEX BASED COLLISION TESTING

For more complex tests we are going to need a proper collision hull. Most games uses a specific simplified mesh for their collisions systems, but our meshes are already simple enough so we will do what we can to make them serve double-duty!

First, let's add a method to Mesh.java so we can get a list of vertices in a convenient format. We only need the x and y axis values, and we can put them into PointF object. We will also need to translate all points into world-coordinate space, so we'll pass in the position of the Entity:

```kotlin
//Mesh.java
open fun getPointList(offsetX: Float, offsetY: Float): ArrayList<PointF> {
    val verts = FloatArray(_vertexCount * COORDS_PER_VERTEX) //warning: memory allocation!
    _vertexBuffer.position(0)
    _vertexBuffer.get(verts) //bulk transfer all verts
    _vertexBuffer.position(0)
    val out = ArrayList<PointF>(_vertexCount) //warning: memory allocation!
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        val x = verts[i + X] + offsetX
        val y = verts[i + Y] + offsetY
        //final float z = verts[i + Z];
        out.add(PointF(x, y)) //warning: memory allocatoin. Use a pool instead!
        i += COORDS_PER_VERTEX
    }
    return out
}
```

Let's also add a method to the interface of GLEntity so we can reach the mesh's point list without breaking the law of demeter everywhere:

```kotlin
//GLEntity.kt
open fun getPointList(): ArrayList<PointF> {
    return _mesh.getPointList(_x, _y)
}
```

Now we need a reasonably generic interface for testing various vertex arrangements against each other. Since we no longer work with entities we can put these new functions in a new class and make them static. Let's start with a test to see if an (asteroid) vertex is inside a triangle:

```kotlin
package com.ulfbenjaminsson.glasteroids

//CollisionDetection.kt

import android.graphics.PointF
import kotlin.math.PI
import kotlin.math.abs

const val TO_DEGREES = (180.0f / PI).toFloat()
const val TO_RADIANS = (PI / 180.0f).toFloat()

fun triangleVsPoint(triVerts: ArrayList<PointF>, px: Float, py: Float): Boolean {
    assert(
        triVerts.size == 3,
        { "triangleVsPoints expects 3 vertices. For more complex shapes, use polygonVsPoint!" }
    )
    val p1 = triVerts[0]
    val p2 = triVerts[1]
    val p3 = triVerts[2]

    //calculate the area of the original triangle using Cramers Rule
    // https://web.archive.org/web/20070912110121/http://mcraefamily.com:80/MathHelp/GeometryTriangleAreaDeterminant.htm
    val triangleArea = abs((p2.x - p1.x) * (p3.y - p1.y) - (p3.x - p1.x) * (p2.y - p1.y))

    // get the area of 3 triangles made between the point, and each corner of the triangle
    val area1 = abs((p1.x - px) * (p2.y - py) - (p2.x - px) * (p1.y - py))
    val area2 = abs((p2.x - px) * (p3.y - py) - (p3.x - px) * (p2.y - py))
    val area3 = abs((p3.x - px) * (p1.y - py) - (p1.x - px) * (p3.y - py))

    // if the sum of the three areas equals the original we're inside the triangle.
    // we avoid equality comparisons on float by checking "larger than".
    if (area1 + area2 + area3 > triangleArea) {
       return false
    }
    return true
}
```

![collision06.gif](img/collision06.gif)

A diagram demonstrating the triangles created for a point outside and inside the triangle. Illustration courtesy of [Jeffrey Thompson](http://www.jeffreythompson.org/collision-detection/tri-point.php).

Let's override isColliding() in Player to let it apply this new test:

```kotlin
//Player.java
```

```kotlin
override fun isColliding(that: GLEntity): Boolean {
    if (!areBoundingSpheresOverlapping(this, that)) { //quick rejection test
        return false
    }
    val shipHull: ArrayList<PointF> = getPointList()
    val asteroidHull: ArrayList<PointF> = that.getPointList()
    for (p in asteroidHull) {
        if (triangleVsPoint(shipHull, p.x, p.y)) {
            return true
        }
    }
    return false
}
```

![collision07.gif](img/collision07.gif)

point-vs-triangle collision testing.

This works great, but but there are a few weaknesses. The first problem is that we can't detect when the ship is entirely inside an Asteroid. The second problem is that the algorithm only check the "corners" of an entity, so if the Asteroids were more irregular this wouldn't well work at all. Case in point:

![collision08.gif](img/collision08.gif)

Not enough corners for decent collision detection. :)

The third problem is that the algorithm only works for triangles, so it can't help us with asteroids-vs-asteroid collisions.

Problems 2 and 3 can both be solved by testing against **line segments** instead of individual vertices. Let's write an arbitrary polygon-vs-polygon test, that operates by breaking both polygons into a series of line segments:

```kotlin
fun polygonVsPolygon(polyA: ArrayList<PointF>, polyB: ArrayList<PointF>): Boolean {
    val count = polyA.size
    var next = 0
    for (current in 0 until count) {
        next = current + 1
        if (next == count) {
            next = 0
        }
        val segmentStart = polyA[current] //get a line segment from polyA
        val segmentEnd = polyA[next]
        if (polygonVsSegment(
                polyB,
                segmentStart,
                segmentEnd
            )
        ) { //compare the segment to all segments in polyB
            return true
        }
    }
    return false
}

fun polygonVsSegment(vertices: ArrayList<PointF>, segmentStart: PointF, segmentEnd: PointF): Boolean {
    val count = vertices.size
    var next = 0
    for (current in 0 until count) {
        next = current + 1
        if (next == count) {
            next = 0
        }
        val lineBStart = vertices[current]
        val lineBEnd = vertices[next]
        if (segmentVsSegment(segmentStart, segmentEnd, lineBStart, lineBEnd)) {
            return true
        }
    }
    return false
}

// takes 4 vertices, the begin and end for two line segments.
fun segmentVsSegment(
    lineAStart: PointF,
    lineAEnd: PointF,
    lineBStart: PointF,
    lineBEnd: PointF
): Boolean {
    val x1 = lineAStart.x
    val y1 = lineAStart.y //create some local names to make the typing easier further down
    val x2 = lineAEnd.x
    val y2 = lineAEnd.y
    val x3 = lineBStart.x
    val y3 = lineBStart.y
    val x4 = lineBEnd.x
    val y4 = lineBEnd.y
    //pre-calculate any value that's needed twice or more
    val dx1 = x2 - x1
    val dy1 = y2 - y1
    val dx2 = x4 - x3
    val dy2 = y4 - y3
    val cInv = 1f / (dy2 * dx1 - dx2 * dy1)
    // calculate the direction of the lines
    val uA = (dx2 * (y1 - y3) - dy2 * (x1 - x3)) * cInv
    val uB = (dx1 * (y1 - y3) - dy1 * (x1 - x3)) * cInv
    // if uA and uB are between 0-1, lines are colliding
    return uA >= 0 && uA <= 1 && uB >= 0 && uB <= 1
}
```

![collision09.gif](img/collision09.gif)

This takes care of any arbitrary shape so the method can be used by both the Ship and Asteroid, and we're no longer limited to only checking corners.

## **IMPROVING BULLET-ASTEROID DETECTION**

Bullet's are currently colliding with a bounding-circle, which won't be exact enough for pointy asteroids. We can add a second collision step for them, doing point-vs-polygon. The solution here is based on the Jordan curve theorem, the code is short and efficient and works both for convex and concave polygons. I based my implementation on [the work of Prof. Randolf Franklin](https://web.archive.org/web/20161108113341/https://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html):

```kotlin
// used to check if a point is inside a polygon, using the Jordan curve theorem.
// See:
// https://web.archive.org/web/20161108113341/https://www.ecse.rpi.edu/Homepages/wrf/Research/Short_Notes/pnpoly.html
fun polygonVsPoint(vertices: ArrayList<PointF>, px: Float, py: Float): Boolean {
    val count = vertices.size
    var collision = false
    var next = 0
    for (current in 0 until count) {
        next = current + 1
        if (next == count) next = 0
        val segmentStart = vertices[current]
        val segmentEnd = vertices[next]
        // compare position, flip 'collision' variable back and forth
        // Look up "Crossing Number Algorithm" for details.
        // If our variable is odd after testing the vertex against every line we have a hit. If it is even, no collision has occurred.
        if ((segmentStart.y > py && segmentEnd.y < py || segmentStart.y < py && segmentEnd.y > py) &&  //Is the point's Y coordinate within the lines' Y-range?
            px < (segmentEnd.x - segmentStart.x) * (py - segmentStart.y) / (segmentEnd.y - segmentStart.y) + segmentStart.x
        ) { //look up the "jordan curve theorem"
            collision = !collision
        }
    }
    return collision
}
```

Give Bullet.kt its own isColliding-override:

```kotlin
//Bullet.kt
```

```kotlin
override fun isColliding(that: GLEntity): Boolean {
    if (!areBoundingSpheresOverlapping(this, that)) { //quick rejection
        return false
    }
    val asteroidVerts: ArrayList<PointF> = that.getPointList()
    return polygonVsPoint(asteroidVerts, _x, _y)
}
```

That should take care of our Bullet-vs-Asteroid collisions:

![collision10.gif](img/collision10.gif)

Bullet-vs-asteroid works! We can see slight tunneling at corners - making bullets larger would help.

## ROTATING THE COLLISION HULL

![collision11.gif](img/collision11.gif)

Notice how the asteroids are acting as if the ship is still pointing straight up? We need to rotate the collision hull with our entities. Back to the Mesh.java!

```kotlin
//Mesh.java
open fun getPointList(offsetX: Float, offsetY: Float, facingAngleDegrees: Float): ArrayList<PointF> {
    val sinTheta = sin(facingAngleDegrees * TO_RADIANS)
    val cosTheta = cos(facingAngleDegrees * TO_RADIANS)
    val verts = FloatArray(_vertexCount * COORDS_PER_VERTEX)
    _vertexBuffer.position(0)
    _vertexBuffer.get(verts)
    _vertexBuffer.position(0)
    val out = ArrayList<PointF>(_vertexCount)
    var i = 0
    while (i < _vertexCount * COORDS_PER_VERTEX) {
        val x = verts[i + X]
        val y = verts[i + Y]
        val rotatedX = (x * cosTheta - y * sinTheta) + offsetX
        val rotatedY = (y * cosTheta + x * sinTheta) + offsetY
        //final float z = verts[i + Z];
        out.add(PointF(rotatedX, rotatedY)) //warning! creating new PointFs... use a pool!
        i += COORDS_PER_VERTEX
    }
    return out
}
```

Update getPointList in GLEntity to ensure it passes the rotation in:

```kotlin
//GLEntity.kt
open fun getPointList(): ArrayList<PointF> {
    return _mesh.getPointList(_x, _y, _rotation)
}
```

## FIXING THE "SHIP INSIDE ASTEROID" CASE

At this point we simply need to add one extra step to the Player-vs-Asteroid case to fix the containment case. First we do circle-circle for quick rejection, followed by polygon-vs-polygon for edge intersections, and lastly we check if the ship center is inside the asteroid:

```kotlin
//Player.kt
override fun isColliding(that: GLEntity): Boolean {
    if (!areBoundingSpheresOverlapping(this, that)) {
        return false
    }
    val shipHull = getPointList()
    val asteroidHull = that.getPointList()
    if (polygonVsPolygon(shipHull, asteroidHull)) {
        return true
    }
    return polygonVsPoint(asteroidHull, _x, _y) //finally, check if we're inside the asteroid
}
```

![collision12.gif](img/collision12.gif)

## RESULT:

![collision13.gif](img/collision01.gif)

Arbitrary shapes, rotating

And now you get to decide how to bring all this collision code into the game. What collisions do you need to run, and how should the game react to the collisions?

Good luck, and let me know in the forums if you have any questions!
