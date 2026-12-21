# Making an On-Screen Joystick

We are going to improve the user input and we are going to do it by creating a virtual joystick. A virtual joystick measures the distance from the touch position to its center and uses this information to set the values on the two axes. It behaves as a traditional analog joystick.

Since it is virtual, we are not constrained to have it at a specific position on the screen, so we can place it anywhere the player puts her finger down! We cannot, however, take the entire screen for the virtual joystick - there needs to be a jump button too. We have experienced the frustration of small touch targets, so we are going to make the jump button as big as we can. This means that we are going to use half the screen for the virtual joystick and half the screen for the jump button.

![virtual_joystick.PNG](img/virtual_joystick.PNG)

This two-view layout is super simple to make. Right click on res -> layout and select "Create new layout resource file.". Name it "`virtual_joystick.xml`" and set the root element to "`LinearLayout`". Paste this XML into it:

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
              android:orientation="horizontal"
              android:layout_width="match_parent"
              android:layout_height="match_parent"
              android:id="@+id/virtual_joystick">
    <View android:id="@+id/joystick_region"
          android:layout_height="match_parent"
          android:layout_width="match_parent"
          android:layout_weight="1" />
    <View android:id="@+id/button_region"
          android:layout_height="match_parent"
          android:layout_width="match_parent"
          android:layout_weight="1" />
</LinearLayout>
```

The interesting bit of this layout is the usage of `android:layout_weight` to equally divide the screen into two halves. You can modify the weight value to make one view larger than the other if you want a larger space for the virtual joystick or the jump button.

### Add `clampInputs` to InputManager

Unlike our virtual gamepad, which only reads "-1", "0" or "+1", the joystick is an analog input. There is always a risk with analog inputs that we get out-of-range values from the device. To make sure this doesn't cause a problem we can add a little helper-function to the base InputManager class:

```kotlin
import androidx.core.math.MathUtils.clamp

open class InputManager {
    private val MIN = -1.0f
    private val MAX = 1.0f
    var _verticalFactor = 0.0f
    var _horizontalFactor = 0.0f
    var _isJumping = false

    protected fun clampInputs() {
        _verticalFactor = clamp(_verticalFactor, MIN, MAX)
        _horizontalFactor = clamp(_horizontalFactor, MIN, MAX)
    }

    fun onStart() {}
    fun onStop() {}
    fun onPause() {}
    fun onResume() {}
}
```

Now we can simply aggregate all sensor inputs, and then call this function to clamp it all into the valid range, before letting the game read them.

### Create VirtualJoystick.kt

We will create a class to handle the input from these views. Call it VirtualJoystick let it extend our trusty base-class InputManager.

```kotlin
class VirtualJoystick(view: View) : InputManager() {
   private val TAG = "VirtualJoystick"
   protected var maxStickTravel = dpToPixels(48 * 2).toFloat() //arbritrary! 96DP = twice the minimum hit target.
   protected var stickCenterX = 0f //the stick center is placed wherever the user put their finger down
   protected var stickCenterY = 0f //we can then calculate how far they've slide the stick from that position
```

![8e06397b-b671-4fd0-aebb-a76a0fca5c2b.png](img/8e06397b-b671-4fd0-aebb-a76a0fca5c2b.png)

**stickCenterX** and **stickCenterY** makes up the touch-down coordinate when the player puts their thumbs on the joystick are. The **maxStickTravel** member defines the radius of the virtual gamepad, or how far from the touch the user can move the "stick" before it maxes out. The smaller this distance is, the more sensitive the joystick is. A small maximum distance will allow quick reactions, while a large one will allow better precision. You will have to experiment with its size to make it work as you'd like (meaning; make this a configuration value!). In this example I am setting it to two times the size of a standard button from our previous controller.

Because it is a touch input I use **D**ensity **I**ndependent **P**ixels (DP) to define the measurement here. This ensure that the relative size of the joystick remain constant across all different types of screens. To convert pixel measurements to DP, I had to create a little conversion helper:

```kotlin
fun pixelsToDp(px: Int): Int {
    return (px / Resources.getSystem().displayMetrics.density).toInt()
}

fun dpToPixels(dp: Int): Int {
    return (dp * Resources.getSystem().displayMetrics.density).toInt()
}
```

Now let's prepare for the init section. We need it to wire up a listener to each of our two views - the button and the joystick. In our first concrete input manager - the on-screen game pad - we implemented the OnTouchListener-interface directly in the class. Let me show you another approach this time. Instead of making our joystick an OnTouchListener, we can create two internal classes (one for the button, one for the joystick) that implement all the logic for each event respectively. This keeps their logic cleanly separate and makes it easier to maintain.

Both of these classes are declared **inside** of the VirtualJoystick class.

```kotlin
private inner class ActionButtonTouchListener : OnTouchListener {
    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_DOWN) {
            _isJumping = true
        } else if (action == MotionEvent.ACTION_UP) {
            _isJumping = false
        }
        return true
    }
}
```

The ActionButtonTouchListener simply checks if that half of the screen was pressed or released, and updates _isJumping accordingly. The JoystickTouchListener is only marginally more complex:

```kotlin
private inner class JoystickTouchListener : OnTouchListener {
    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_DOWN) {
            stickCenterX = event.getX(0)
            stickCenterY = event.getY(0)
        } else if (action == MotionEvent.ACTION_UP) {
            _horizontalFactor = 0.0f
            _verticalFactor = 0.0f
        } else if (action == MotionEvent.ACTION_MOVE) {
            //get the proportion to the maxStickTravel
            _horizontalFactor = (event.getX(0) - stickCenterX) / maxStickTravel
            _verticalFactor = (event.getY(0) - stickCenterY) / maxStickTravel
            clampInputs() //nothing stops the user from pulling the joystick across the entire screen. So lets clamp the inputs. :)
        }
        return true
    }
}
```

We record the position of the touch when a down action is performed, we also reset the values when the touch goes up. But, as long as it moves, we update the values of _horizontalFactor and _verticalFactor based on the distance to the original touch:

And since we want to keep _horizontalFactor and _verticalFactor between -1 and 1 we clamp the result to that range using the handy utility we added before.

### The init-section:

With the two internal classes defined, wiring up out init-section is trivial:

```kotlin
init {
    view.findViewById<View>(R.id.joystick_region)
        .setOnTouchListener(JoystickTouchListener())
    view.findViewById<View>(R.id.button_region)
        .setOnTouchListener(ActionButtonTouchListener())

    Log.d(TAG, "Max joystick travel (pixels): $maxStickTravel")
}
```

Done! Finally time to connect this new controller to the game engine!

### Add the joystick to the game:

We just have to update the layout for **activity_main.xml**, to include **virtual_joystick.xml** instead of **touch_controller.xml**, and then update the initialization of the Game class:

```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="fill_parent"
    android:layout_height="fill_parent">

    <com.ulfbenjaminsson.platformer.Game
        android:id="@+id/game"
        android:layout_width="fill_parent"
        android:layout_height="fill_parent" />

    <!--  <include layout="@layout/touch_controller" /> -->
    <include layout="@layout/virtual_joystick" />
</FrameLayout>
```

And feed our game an instance of the proper InputManager to the game;

```kotlin
class MainActivity : AppCompatActivity() {
    private val TAG = "GameActivity"
    private lateinit var game : Game
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        game = findViewById<Game>(R.id.game)
        //val input = TouchController(findViewById(R.id.touch_controller))
        val input = VirtualJoystick(findViewById(R.id.virtual_joystick))
        game.setControls(input)
    }
```

Time to run the game and try the controller!

### General Considerations and improvements

This input method is a huge improvement over the basic keypad we did before. The touch area is as big as the screen and the player does not need to look at this area of the screen to tap on small buttons. It will work anywhere.

This system handles diagonal as well as horizontal and vertical movements and anything in between.

The player does not need to remove her finger from the screen to change directions.

There is a lack of visual feedback, which can be solved by drawing the virtual gamepad as two circles when the player is using it. A big circle will show the range of the virtual joystick, while the smaller one will show the current touch pointer. On the other hand, you may not want to, since the lack of visual clutter makes the screen cleaner.
