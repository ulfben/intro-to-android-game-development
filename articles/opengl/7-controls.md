# Adding controls

I suggest, for this game in particular, that you go for an analog control scheme like our virtual joystick from a few weeks ago. Just add a couple of buttons for shooting and accelerating, and and let the joystick provide directional control.

However, I decided to build another on-screen gamepad, mostly as an excuse to use vector icons and show you how to put these type of graphics on the Button-views (or anything else).

![5ab8523b-a26f-47f0-b7e8-2001955c1d95-1.gif](img/5ab8523b-a26f-47f0-b7e8-2001955c1d95-1.gif)

Let's start with creating a new **gamepad.xml** layout:

```xml
<?xml version="1.0" encoding="utf-8"?>
<RelativeLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_gravity="bottom"
    android:padding="@dimen/keypad_size"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:id="@+id/gamepad">
    <Button android:id="@+id/keypad_left"
        android:layout_alignParentStart="true"
        android:layout_width="@dimen/keypad_size"
        android:layout_height="@dimen/keypad_size" />
    <Button
        android:id="@+id/keypad_right"
        android:layout_width="@dimen/keypad_size"
        android:layout_height="@dimen/keypad_size"
        android:layout_marginStart="48dp"
        android:layout_toEndOf="@+id/keypad_left" />

    <Button android:id="@+id/keypad_b"
        android:layout_alignParentEnd="true"
        android:layout_width="@dimen/keypad_size"
        android:layout_height="@dimen/keypad_size" />

    <Button
        android:id="@+id/keypad_a"
        android:layout_width="@dimen/keypad_size"
        android:layout_height="@dimen/keypad_size"
        android:layout_marginEnd="48dp"
        android:layout_toStartOf="@+id/keypad_b" />
</RelativeLayout>

![](img/f48f4021-b2d7-433d-8ac8-7b6759c505c6.png)
```

Don't forget to define `keypad_size`. I chose 48dp, and have created four buttons.
![gamepad_version1.png](img/gamepad_version1.png) <!-- missing image: gamepad_version1.png -->
I'm thinking: rotation left, rotation right, one button to shoot and one to accelerate. But it isn't super clear! We can add some graphics to the buttons!

I'll [download some icons from Google's archive](https://material.io/tools/icons/?style=baseline) of vector graphics. Grab the SVGs versions (a vector art format) and then import them with Android Studio by selecting New -> Vector Asset:

![fae7aae8-1651-4336-94cd-9e410d90192d.png](img/fae7aae8-1651-4336-94cd-9e410d90192d.png)

Which will open the asset studio to convert the SVG files files into Android Studios native XML-format.

![772986e3-31b1-4a93-9271-9861901a15aa.png](img/772986e3-31b1-4a93-9271-9861901a15aa.png)

And then adjust the buttons' "background" attributes. Click the three buttons to open the file selector and browse for the icons you just imported.

![](img/2dcfbd1a-7767-4a0e-bbd5-d63806e8b52a.png)

The arrow look a bit small, I'll probably replace them later!

To bring this into the game we need to create a layout file for our MainActivity. Edit or create an your **activity_main.xml** and set it up:

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="fill_parent"
    android:layout_height="fill_parent">

    <com.ulfbenjaminsson.glasteroids.Game
        android:id="@+id/game"
        android:layout_width="fill_parent"
        android:layout_height="fill_parent" />

    <include layout="@layout/gamepad" />
</FrameLayout>
```

Update the MainActivity-constructor to inflate this view:

```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var game : Game
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        game = findViewById(R.id.game) as Game
    }
```

And voila! The buttons are overlaying our game:

![154f12f7-fc60-436f-8964-1ab2cda3e7f3.png](img/154f12f7-fc60-436f-8964-1ab2cda3e7f3.png)

Time to wire up the button logic! You've done this before - simply bring over our old friends the InputManager (interface) and the TouchController. InputManager needs to keep track of a second button state, and TouchController needs to be rewired for all the new button names (as defined in your gamepad.xml)

```kotlin
open class InputManager {
    var _verticalFactor = 0.0f
    var _horizontalFactor = 0.0f
    var _pressingA = false
    var _pressingB = false
    fun onStart() {}
    fun onStop() {}
    fun onPause() {}
    fun onResume() {}
}
```

```kotlin
package com.ulfbenjaminsson.glasteroids
import android.view.MotionEvent
import android.view.View
import android.widget.Button

class TouchController(view: View) : InputManager(),
    View.OnTouchListener {
    init {
        view.findViewById<Button>(R.id.keypad_left).setOnTouchListener(this)
        view.findViewById<Button>(R.id.keypad_right).setOnTouchListener(this)
        view.findViewById<Button>(R.id.keypad_a).setOnTouchListener(this)
        view.findViewById<Button>(R.id.keypad_b).setOnTouchListener(this)
    }

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val action = event.actionMasked
        val id: Int = v.getId()
        if (action == MotionEvent.ACTION_DOWN) {
            // User started pressing a key
            if (id == R.id.keypad_left) {
                _horizontalFactor -= 1f
            } else if (id == R.id.keypad_right) {
                _horizontalFactor += 1f
            }
            if (id == R.id.keypad_a) {
                _pressingA = true
            }
            if (id == R.id.keypad_b) {
                _pressingB = true
            }
        } else if (action == MotionEvent.ACTION_UP) {
            // User released a key
            if (id == R.id.keypad_left) {
                _horizontalFactor += 1f
            } else if (id == R.id.keypad_right) {
                _horizontalFactor -= 1f
            }
            if (id == R.id.keypad_a) {
                _pressingA = false
            }
            if (id == R.id.keypad_b) {
                _pressingB = false
            }
        }
        return false
    }
}
```

Make sure Game can accept an InputManager, and then give it one:

```kotlin
//Game.kt
```

```kotlin
var _inputs = InputManager() //empty but valid default

fun setControls(input: InputManager) {
    _inputs.onPause()
    _inputs.onStop()
    _inputs = input
    _inputs.onResume()
    _inputs.onStart()
}
```

```kotlin
//MainActivity.java
```

```kotlin
class MainActivity : AppCompatActivity() {
    private lateinit var game : Game
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val controls = TouchController(findViewById(R.id.gamepad))
        game = findViewById(R.id.game) as Game
        game.setControls(controls)
    }
```

And finally, let the **Player** read some inputs! :)

```kotlin
const val TO_RADIANS = PI.toFloat() / 180.0f
const val ROTATION_VELOCITY = 360f //TODO: game play values!
const val THRUST = 8f
const val DRAG = 0.99f
class Player(x: Float, y: Float) : GLEntity() {
  [...]
    override fun update(dt: Float) {
        _rotation += dt * ROTATION_VELOCITY * engine._inputs._horizontalFactor
        if (engine._inputs._pressingB) {
            val theta = _rotation * TO_RADIANS
            _velX += sin(theta) * THRUST
            _velY -= cos(theta) * THRUST
        }
        _velX *= DRAG
        _velY *= DRAG
    }
```

![8f75b16a-ce43-4f14-b463-c8eeea313a0a.gif](img/5ab8523b-a26f-47f0-b7e8-2001955c1d95-1.gif)

Now you need to tweak all the game play settings to make sure the game feels great to play. Test it on a real device - the emulator does not make it justice!

You can also try and expand the game world a bit, and get started on refactoring the viewportMatrix into a proper Camera-class that can track the player through the world.
