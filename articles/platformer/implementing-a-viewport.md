# Implementing a Viewport

![36ef4a4c-12d5-4987-87de-8737ec15278b.png](img/36ef4a4c-12d5-4987-87de-8737ec15278b.png)
A viewport can be thought of as the movie camera that follows the action of our game. It defines the area of the game world that is to be shown to the player. A good start is to let it center on the player character. The Viewport will be set up with four values: the resolution of our screen, and the number of meters (of game-world) that we want to display.

From this information it can calculate how many screen-pixels there is per meter, and thus perform its most important task: converting game space into screen space. Remember; everything inside our game will use meters, but when rendering we have to position everything on actual pixels. The Viewport will provide this crucial service to us.

It also serves the combined function of making our draw method more efficient by determining which objects are inside and outside the cameras field of vision. Since the Viewport knows exactly how much of the game world is in view, it can tell us if an object is on screen or off screen.

The Viewport class really is an all singing and all dancing thing. So let's get coding!

First, we will realize that the Viewport shares many properties with a game Entity. The viewport has a "position" - what the camera is currently looking at, the center of the view. It also has dimension - the width and height of our view frustum - how much of the world is in view. It is also likely that the camera will want to move and animate, and maybe even render some debug output like the current count of entities in view and the number of entities in the world?

So it makes a lot of sense for out Viewport to inherit from Entity!

In addition to all the properties and services we inherit from Entity (like collision testing), we want six more member variables.

- We want two integers for the physical screen width and height in pixels.
- We want two floats for "pixels per meter" on both axis - ergo; how many pixels does it take to draw one meter of game world on screen.
- And we want to two integers to keep track of center of the physical screen (eg. screenHeight/2 and screenWidth/2.

Create a new class called Viewport and declare the variables we have just discussed:

```kotlin
class Viewport(
    val screenWidth: Int,
    val screenHeight: Int,
    metersToShowX: Float,
    metersToShowY: Float
) : Entity() {

    private var pixelsPerMeterX: Float = 0.0f
    private var pixelsPerMeterY: Float = 0.0f
    private val screenCenterX = screenWidth / 2
    private val screenCenterY = screenHeight / 2
```

Thanks to Kotlin auto-generating members from our class parameter list, we don't even need a constructor. We simply use an init-section to call setMetersToShow, passing on the two currently unused values - metersToShowX and meterToShowY. They let the Viewport know how many meters we intend to display, so it can calculate how many pixels it can give to each meter of our game world.

```kotlin
init {
    require(metersToShowX > 0f || metersToShowY > 0f) { "One of the dimensions must be provided!" }
    setMetersToShow(metersToShowX, metersToShowY)
}
```

So why do we need setMetersToShow? The math should be really simple - just divide the resolution with meters to show? Yes! But we can do more. A very common use case is to lock one of the dimension and let the other be scaled to perfectly fill the screen without distortion. For example, we might want to show 8 meters in front and behind our main character, but don't care so much about above- and below. So we write setMetersToShow to hide the complexity:

```kotlin
//setMetersToShow calculates the number of physical pixels per meters
//so that we can translate our game world (meters) to the screen (pixels)
//provide the dimension(s) you want to lock. The viewport will automatically
// size the other axis to fill the screen perfectly.
```

```kotlin
private fun setMetersToShow(metersToShowX: Float, metersToShowY: Float) {
        width = metersToShowX.takeIf { it > 0f } ?: (screenWidth.toFloat() / screenHeight * metersToShowY)
        height = metersToShowY.takeIf { it > 0f } ?: (screenHeight.toFloat() / screenWidth * metersToShowX)

        pixelsPerMeterX = screenWidth / width
        pixelsPerMeterY = screenHeight / height
    }
```

Once we have some screen output, you can experiment with these values to create a more or less zoomed-in or zoomed-out experience for the player!

![afbe51b6-461a-40c3-bd8c-be1e7ac46175.png](img/afbe51b6-461a-40c3-bd8c-be1e7ac46175.png)

Now we need a way to tell the Viewport what to look at. We can provide a few different interfaces - taking floats, a PointF or an Entity - for convenience.

```kotlin
// Centers the viewport on the specified world position or entity
    fun lookAt(x: Float, y: Float) {
        centerX = x
        centerY = y
    }
    fun lookAt(e: Entity) = lookAt(e.centerX, e.centerY)
    fun lookAt(pos: PointF) = lookAt(pos.x, pos.y)
```

We fulfill one of the primary roles of the Viewport class with the worldToScreen()-method. As the name suggests, this is the method that converts the locations of Entities from world coordinates (meters) to pixel coordinates that can actually be drawn to the screen. We will use method overloading to provide a few different interfaces.

```kotlin
// Converts world position (x, y) to screen position and returns a new PointF
fun worldToScreen(worldPosX: Float, worldPosY: Float): PointF {
    val screenX = screenCenterX - (centerX - worldPosX) * pixelsPerMeterX
    val screenY = screenCenterY - (centerY - worldPosY) * pixelsPerMeterY
    return PointF(round(screenX), round(screenY))
}

// Overloads for convenience
fun worldToScreen(worldPos: PointF): PointF = worldToScreen(worldPos.x, worldPos.y)
fun worldToScreen(e: Entity): PointF = worldToScreen(e.x, e.y)
```

worldToScreen() works by taking the x and y **world** location of an Entity. For each coordinate we subtract the world-position that the Viewport is centered on (thus positioning the object relative to the camera). We multiply the translated position with our pixelsPerMeter factor to make it a screen coordinate, which is finally translated on more time - relative to the center screen coordinate.

These values are then returned as a PointF to be used by our render()-methods. This sounds more complex than it is. Read this code, and draw the objects on a piece of paper if you are unsure about how this all works!

The engine currently has two methods for performing world-to-screen distance calculations. We can move those into the Viewport too. These do not care about the camera or object position, they only care to convert "meter" to "pixels" at our current zoom level. In the Game-class you can simply forward the existing methods by having them call viewport.worldToScreenX(worldDistance). That way your previous code keeps working but everyone now uses the viewport for measurements. See the completed listing below.

```kotlin
// Converts world distance to pixel distance on the X-axis
fun worldToScreenX(worldDistance: Float): Float = worldDistance * pixelsPerMeterX

// Converts world distance to pixel distance on the Y-axis
fun worldToScreenY(worldDistance: Float): Float = worldDistance * pixelsPerMeterY
```

Let's move on to implement the second primary function of the Viewport class - **inView()** - allowing us to check whether an object should be rendered at all, or if it can be ignored this frame. In game development terms this is called "clipping".

Since we inherit from Entity, the camera **IS** an Entity, and thus - we can simply run a collision check to find out if any Entity is inside of us! If they are, they should be rendered. If they are not (and most Entities will not be), we can skip drawing them.

Some of the levels we will design might have in excess of a thousand objects, but thanks to this method we will rarely need to render more than a fraction of them in any given frame. Enter the code for the inView()-method:

```kotlin
// Checks if the entity is within the view
fun inView(e: Entity) = isColliding(this, e)
```

It's often helpful to be able to print an object as a text string, so we can log and debug problems. Let's override the toString() method real quick, to print our viewport and screen dimensions:

```kotlin
override fun toString() = "Viewport [$screenWidth px, $screenHeight px / $width m, $height m]"
```

That's all we need for our Viewport at the moment, so you can go ahead and add a member of it to the Game class;

```kotlin
const val METERS_TO_SHOW_X = 19f
const val METERS_TO_SHOW_Y = 0f //meters to show on the y-axis will be calculated by the camera

class Game(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), Runnable,
    SurfaceHolder.Callback {
    init{
        engine = this
        holder?.addCallback(this)
        holder?.setFixedSize(screenWidth(), screenHeight())
    }
    private val camera = Viewport(screenWidth(), screenHeight(), METERS_TO_SHOW_X, METERS_TO_SHOW_Y)
    private val level: LevelManager = LevelManager(TestLevel())

    [...]
    fun worldToScreenX(worldDistance: Float) = camera.worldToScreenX(worldDistance)
    fun worldToScreenY(worldDistance: Float) = camera.worldToScreenY(worldDistance)
    fun screenWidth() = context.resources.displayMetrics.widthPixels
    fun screenHeight() = context.resources.displayMetrics.heightPixels
```

![](img/2d6f8275-d123-4320-b1cb-ead25124e659.png)

We can now describe and position objects in our game world and focus on the precise parts of the world we are interested in. Next up we have to learn how to actually get our objects into that world, so we can then update and draw them as we have done before.

### **Complete source listing:**

```kotlin
package com.ulfbenjaminsson.platformer

import android.graphics.PointF
import kotlin.math.round

class Viewport(
    val screenWidth: Int,
    val screenHeight: Int,
    metersToShowX: Float,
    metersToShowY: Float
) : Entity() {

    private var pixelsPerMeterX: Float = 0.0f
    private var pixelsPerMeterY: Float = 0.0f
    private val screenCenterX = screenWidth / 2
    private val screenCenterY = screenHeight / 2

    init {
        require(metersToShowX > 0f || metersToShowY > 0f) { "One of the dimensions must be provided!" }
        setMetersToShow(metersToShowX, metersToShowY)
    }

    private fun setMetersToShow(metersToShowX: Float, metersToShowY: Float) {
        width = metersToShowX.takeIf { it > 0f } ?: (screenWidth.toFloat() / screenHeight * metersToShowY)
        height = metersToShowY.takeIf { it > 0f } ?: (screenHeight.toFloat() / screenWidth * metersToShowX)

        pixelsPerMeterX = screenWidth / width
        pixelsPerMeterY = screenHeight / height
    }

    // Centers the viewport on the specified world position or entity
    fun lookAt(x: Float, y: Float) {
        centerX = x
        centerY = y
    }
    fun lookAt(e: Entity) = lookAt(e.centerX, e.centerY)
    fun lookAt(pos: PointF) = lookAt(pos.x, pos.y)

    // Converts world coordinates to screen coordinates and returns the screen X value
    fun worldToScreenX(worldDistance: Float): Float = worldDistance * pixelsPerMeterX

    // Converts world coordinates to screen coordinates and returns the screen Y value
    fun worldToScreenY(worldDistance: Float): Float = worldDistance * pixelsPerMeterY

    // Converts world position (x, y) to screen position and returns a new PointF
    fun worldToScreen(worldPosX: Float, worldPosY: Float): PointF {
        val screenX = screenCenterX - (centerX - worldPosX) * pixelsPerMeterX
        val screenY = screenCenterY - (centerY - worldPosY) * pixelsPerMeterY
        return PointF(round(screenX), round(screenY))
    }

    // Overloads for convenience
    fun worldToScreen(worldPos: PointF): PointF = worldToScreen(worldPos.x, worldPos.y)
    fun worldToScreen(e: Entity): PointF = worldToScreen(e.x, e.y)

    // Checks if the entity is within the view
    fun inView(e: Entity) = isColliding(this, e)

    override fun toString() = "Viewport [$screenWidth px, $screenHeight px / $width m, $height m]"
}
```

## Making your game camera feel great:
