# The Entity base class

Simple game engines are often organized around a core loop and a list of Entities. An Entity is *any object with a position in the game world*, and that expose at least an update() method.

I prefer to have an interface with a few more convenience features than that. My base Entity is an abstract class (so it can not be instantiated), which provides position, velocity and width / height.

```kotlin
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
```

```kotlin
abstract class Entity() {
    private val TAG = "Entity"
    var x = 0f
    var y = 0f
    var width = 0f
    var height = 0f
    var velX = 0f
    var velY = 0f

    init{
        Log.d(TAG, "Entity created")
    }
```

The workhorse methods - `update`, `render` and `onCollision` - will be fleshed out in the concrete child classes, [so they're marked as "open"](https://stackoverflow.com/questions/49024200/what-is-the-difference-between-open-and-public-in-kotlin). **render()** will let the entity draw itself to the canvas. **onCollision()** is a callback to let the entity know that it collided with something. **update()** will implement all the entity behaviors; such as moving, taking damage, firing a projectile or bouncing against a surface.

```kotlin
    open fun update() {}
    open fun render(canvas: Canvas, paint: Paint) {}
    open fun onCollision(that: Entity) {} //notify the Entity about collisions
```

In addition to the member variables and core methods I also like to provide an interface that's more useful in gameplay code. None of these are necessary, but they help keep the game code more readable. In traditional Java-code they might be written as a set of methods - getLeft() / getRight() / getTop() / getBottom() for getting the bounds of the Entity, and setLeft() / setRight() / setTop() / setBottom() / setCenter() to position the Entity by the respective edge (or center), rather than the top-left corner. For example:

```kotlin
    fun getLeft(): Float {
        return x
    }
    fun setLeft(leftEdgePosition: Float) {
        x = leftEdgePosition
    }
    fun getBottom(): Float {
        return y + height
    }
    fun setBottom(bottomEdgePosition: Float) {
        y = bottomEdgePosition - height
    }

   [... etc ...]
```

*However*, in Kotlin we can write these [as property setters and getters](https://kotlinlang.org/docs/properties.html#getters-and-setters), which lets us use them with [property access syntax](https://kotlinlang.org/docs/properties.html) instead of the more traditional function call. So here's the same code written in idiomatic Kotlin:

```kotlin

    var left: Float
        get() = x
        set(value) {
            x = value
        }
    var right: Float
        get() = x + width
        set(value) {
            x = value - width
        }
    var top: Float
        get() = y
        set(value) {
            y = value
        }
    var bottom: Float
        get() = y + height
        set(value) {
            y = value - height
        }
    var centerX: Float
        get() = x + (width * 0.5f)
        set(value) {
            x = value - (width * 0.5f)
        }
    var centerY: Float
        get() = y + (height * 0.5f)
        set(value) {
            y = value - (height * 0.5f)
        }
}
```

Lastly I have a static utility method for [very simple collision checking](https://gamedev.stackexchange.com/questions/586/what-is-the-fastest-way-to-work-out-2d-bounding-box-intersection). Notice that it doesn't belong to the class, but to the package. [Kotlin doesn't really have static functions](https://medium.com/android-news/daily-kotlin-static-methods-9330552cde8a), instead you just add them to the package and the compiler does magic behind the scenes for you. :)

```kotlin
//a basic axis-aligned bounding box intersection test.
//see: https://gamedev.stackexchange.com/questions/586/what-is-the-fastest-way-to-work-out-2d-bounding-box-intersection
fun isColliding(a: Entity, b: Entity): Boolean {
    return !(a.right <= b.left || b.right <= a.left || a.bottom <= b.top || b.bottom <= a.top)
}
```

## Let me sum up

Here is the complete abstract base class, written in what is hopefully idiomatic Kotlin:

```kotlin
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log

abstract class Entity {
    private val tag = "Entity"
    var x = 0f
    var y = 0f
    var width = 0f
    var height = 0f
    var velX = 0f
    var velY = 0f

    init {
        Log.d(tag, "Entity created")
    }

    open fun update() {}
    open fun render(canvas: Canvas, paint: Paint) {}
    open fun onCollision(that: Entity) {} // Notify the Entity about collisions

    var left: Float
        get() = x
        set(value) {
            x = value
        }
    var right: Float
        get() = x + width
        set(value) {
            x = value - width
        }
    var top: Float
        get() = y
        set(value) {
            y = value
        }
    var bottom: Float
        get() = y + height
        set(value) {
            y = value - height
        }
    var centerX: Float
        get() = x + (width * 0.5f)
        set(value) {
            x = value - (width * 0.5f)
        }
    var centerY: Float
        get() = y + (height * 0.5f)
        set(value) {
            y = value - (height * 0.5f)
        }
}

//a basic axis-aligned bounding box intersection test.
//see: https://gamedev.stackexchange.com/questions/586/what-is-the-fastest-way-to-work-out-2d-bounding-box-intersection
fun isColliding(a: Entity, b: Entity): Boolean {
    return !(a.right <= b.left || b.right <= a.left || a.bottom <= b.top || b.bottom <= a.top)
}
```
