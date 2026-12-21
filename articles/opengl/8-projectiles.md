# Adding projectiles

All we need for projectiles is another Entity, and some way to control their spawn rate, lifetime and starting state (location and velocities).

![](img/02b13438-2281-44ae-8d29-a74c7fa0d4e5.gif)

Here's one way of doing it. The only new member in this Entity is **_ttl** - Time To Live, which we'll count down every update and then stop responding to render and update calls.

```kotlin
package com.ulfbenjaminsson.glasteroids

import kotlin.math.cos
import kotlin.math.sin

private val BULLET_MESH = Dot.mesh //reusing the Dot (defined in Star.kt, but available throughout the package)
const val SPEED = 120f //TO DO: game play settings
const val TIME_TO_LIVE = 3.0f //seconds

class Bullet : GLEntity() {
    var _ttl = TIME_TO_LIVE
    init {
        setColors(1f, 0f, 1f, 1f)
        _mesh = BULLET_MESH //all bullets use the exact same mesh
    }

    fun fireFrom(source: GLEntity) {
        val theta = source._rotation * TO_RADIANS
        _x = source._x + sin(theta) * (source._width * 0.5f)
        _y = source._y - cos(theta) * (source._height * 0.5f)
        _velX = source._velX
        _velY = source._velY
        _velX += sin(theta) * SPEED
        _velY -= cos(theta) * SPEED
        _ttl = TIME_TO_LIVE
    }

    val isAlive: Boolean
        get() = _ttl > 0

override fun update(dt: Float) {
    if (_ttl > 0) {
        _ttl -= dt
        super.update(dt)
    }
}

    override fun render(viewportMatrix: FloatArray) {
        if (_ttl > 0) {
            super.render(viewportMatrix)
        }
    }
}
```

fireFrom(GLEntity source) uses the same trigonometric magic we've used in countless other places by now. The first two lines attempts to position us at the edge of the source entity - at the point of our space ship for example.

```kotlin
_x = source._x + sin(theta) * (source._width*0.5f);
_y = source._y - cos(theta) * (source._height*0.5f);
```

Is starts at the source position (center of the player) and then use the facing angle (rotation) of the player to project half way towards the "front". We do the exact same thing with the velocities - first we set the bullet to move as fast as the shooter, and then we increase our velocity by project SPEED onto the shooter's facing direction.

The only clever bit in this class is basically the static Mesh member, which belongs to the class and allows every instance of Bullet to use the exact same Mesh-data. Saves us a ton of memory if there's many bullets.

## GETTING THE BULLET INTO THE WORLD

First things first - let's add an array of Bullets to our Game-class, and take care of updating and rendering the the live ones.

```kotlin
const val TIME_BETWEEN_SHOTS = 0.25f //seconds. TO DO: game play setting!
const val BULLET_COUNT = (TIME_TO_LIVE / TIME_BETWEEN_SHOTS).toInt()+1
```

```kotlin
class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
    GLSurfaceView.Renderer {
[...]
```

```kotlin
    var _bullets = ArrayList<Bullet>(BULLET_COUNT)
```

```kotlin
[...]
```

```kotlin
init {
    engine = this
[...]
    for (i in 0 until BULLET_COUNT) {
        _bullets.add(Bullet())
    }
[...]
    setRenderer(this)
}
```

```kotlin
    private fun update() {
[...]
            for (b in _bullets) {
                if (!b.isAlive) {
                    continue //skip
                }
                b.update(dt)
            }
[...]
    }

    private fun render() {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT) //clear buffer to background color
[...]
        for (b in _bullets) {
            if (!b.isAlive) {
                continue
            }
            b.render(_viewportMatrix)
        }
[...]
}
```

Then, let's provide an interface for Entities that need to shoot bullets:

```kotlin
fun maybeFireBullet(source: GLEntity): Boolean {
    for (b in _bullets) {
        if (!b.isAlive) {
            b.fireFrom(source)
            return true
        }
    }
    return false
}
```

The thing to pay attention to here is that we only create a fixed amount of Bullet-instances and then re-use them throughout the play time. That's how we keep the garbage collector happy. :)

Next open Player.java and make a few edits:

```kotlin
class Player(x: Float, y: Float) : GLEntity() {
    private  val TAG = "Player"
    private var _bulletCooldown = 0f
    [...]
    override fun update(dt: Float) {
        [...]
        _bulletCooldown -= dt;
        if(engine._inputs._pressingA && _bulletCooldown <= 0f){
            setColors(1f, 0f, 1f, 1f);
            if(engine.maybeFireBullet(this)){
                _bulletCooldown = TIME_BETWEEN_SHOTS;
            }
        }else{
            setColors(1.0f, 1f, 1f,1f);
        }
        super.update(dt)
    }
```

And there you have it - hold the button and bullets will spray forth!

Question is: can you modify the InputManager to support more button states than just "is pressed" and "is released"? Specifically: can you make it also generate "was **just** pressed" and "was **just** released"? Those states would be super helpful, and makes up one achievement for the final assignment: make sure we only shot **once** per button press.

Don't forget to play around with the game feel of the projectiles. Refactor and tweak the settings until it plays well! Make sure you run on a physical device for accurate responses.

Next up: collision detection!
