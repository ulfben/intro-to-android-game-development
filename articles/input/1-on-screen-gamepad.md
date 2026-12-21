# Making an On-Screen Game Pad

In this article, we will learn how to handle user input in a generic way than can later be expanded to deal with either an on-screen game pad, a virtual joystick, sensors, or a physical controller.

We will extend a generic InputManager class to make the simplest keypad controller possible, demonstrating a use-case for Android's layout system and showing how input is processed and used in the game engine.

I've recorded myself copy-pasting this tutorial into our shared code base. I recommend you follow the written article, and then come back and see at least the second half, from **~17:00 in the video,** for a discussion and some improvements on the Player movement code!

## THE INPUTMANAGER BASE CLASS

It does not matter how we want to control the game; it can always be abstracted as a two-axis joystick and a button to jump. For other games this could be different, but you should always be able to extract basic actions from the user and create an InputManager that handles them. The InputManager we are building is useful for any game that uses directional control.

We are going to consider a normalized horizontal and vertical axis as an input (going from -1 to 1). In the case of a controller that does not have a range, we will just set it to the maximum. This will allow us to handle user input with precision when the type of input allows us to, as is the case with virtual and real joysticks as well as with sensors.

![](img/f3c023be-63d1-4afc-9fff-710c3ce2507c.jpg)

Just as a reminder, the coordinates on a computer screen have [0,0] in the top-left corner and go positive towards to the right and down. The bottom-right corner has coordinates [width, height]. This is why moving left is -1 and moving to the top is -1 as well.

The base class for all the input controllers in our game is going to be as follows:

```kotlin
open class InputManager {
    var verticalFactor = 0.0f
    var horizontalFactor = 0.0f
    var isJumping = false
    fun onStart() {}
    fun onStop() {}
    fun onPause() {}
    fun onResume() {}
}
```

Note that this is a class with public variables. I do that to avoid reading the values via a method. I might have mentioned a couple of times that method calls are generally slower than reading member fields directly, so for trivial or frequently-read fields, I tend to make them public - despite the Java community's gasps of horror. :)

The base class will be used as a "null controller" so the Game can safely assume it always has a valid one. The child classes of this class will be responsible for having these variables populated with the updated values. The Entities can read them during update(). By doing this, we separate the action of using the values from the action of gathering the inputs.

The methods onStart, onStop, onPause, and onResume are called from the Game, when the game is started, stopped, paused, or resumed. Some input sources will need to perform special actions in such situations (eg. starting & stopping sensor callbacks).

Finally, we need to create an instance of an InputManager and pass it into the Game-engine. This, of course, can only happen in our MainActivity and will require a few changes:

- We must create a concrete InputManager.
- Our first concrete InputManager will make use of an on-screen keypad, so we will create a touch_controller layout xml defining all the buttons.
- Which in turns mean we have to re-wire MainActivity to make use of an ordered layout, with Game first and the touch_controller layout over it.
- Finally we will inflate game and touchControl from activity_main.xml, grab the Game via findViewById, initialize our InputManager, and pass the InputManager into Game.

Phew! Sounds daunting - but it's really not tea bag! Let's start with the on-screen controller!

![134e94e8-51c0-4ca5-aa0a-6417cadcfb63.png](img/134e94e8-51c0-4ca5-aa0a-6417cadcfb63.png)

## A BASIC TOUCH CONTROLLER

![](img/134e94e8-51c0-4ca5-aa0a-6417cadcfb63.png)
The simplest we can go is to build a keypad in the shape of a cross on the left-hand side of the screen and a jump button on its right-hand side. For this layout, we are going to create a new file under the layout folder and call it touch_controller.xml:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_gravity="bottom"
    android:padding="@dimen/button_size"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:id="@+id/touch_controller">

    <Button
        android:id="@+id/gamepad_left"
        android:layout_width="@dimen/button_size"
        android:layout_height="@dimen/button_size"
        app:layout_constraintBottom_toTopOf="@id/gamepad_down"
        app:layout_constraintRight_toLeftOf="@id/gamepad_up"
        app:layout_constraintStart_toStartOf="parent"
        tools:ignore="SpeakableTextPresentCheck" />

    <Button
        android:id="@+id/gamepad_up"
        android:layout_width="@dimen/button_size"
        android:layout_height="@dimen/button_size"
        app:layout_constraintBottom_toTopOf="@id/gamepad_left"
        app:layout_constraintLeft_toRightOf="@id/gamepad_left"
        tools:ignore="SpeakableTextPresentCheck" />

    <Button
        android:id="@+id/gamepad_right"
        android:layout_width="@dimen/button_size"
        android:layout_height="@dimen/button_size"
        app:layout_constraintLeft_toRightOf="@id/gamepad_up"
        app:layout_constraintBottom_toTopOf="@id/gamepad_down"
        tools:ignore="SpeakableTextPresentCheck" />

    <Button
        android:id="@+id/gamepad_down"
        android:layout_width="@dimen/button_size"
        android:layout_height="@dimen/button_size"
        app:layout_constraintTop_toBottomOf="@id/gamepad_left"
        app:layout_constraintLeft_toRightOf="@id/gamepad_left"
        tools:ignore="SpeakableTextPresentCheck" />

    <Button
        android:id="@+id/gamepad_jump"
        android:layout_width="@dimen/button_size"
        android:layout_height="@dimen/button_size"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/gamepad_up"
        tools:ignore="SpeakableTextPresentCheck" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

We have a constraint layout that covers the screen's full width. It has a [layout_gravity](https://developer.android.com/reference/android/widget/LinearLayout.LayoutParams.html#attr_android:layout_gravity) set to bottom, so we are assured that it will be properly aligned.

We have our four-button pad arranged in a ConstraintLayout. The left button is aligned to the left of the layout and the up button is aligned to the top of the layout. The right one is set below and to the right of the up button. Finally, the left one is set below the up button and the down button is just below the left. Sounds a bit complicated, but the layout overview should clear things up:

![](img/2dc734a1-74ba-4ade-9ef5-649533b7d21e.jpg)

On the other side of the screen, aligned to the right of the parent and to the top of the left button, we have a jump button. You may have noticed that all the buttons are using a special dimension named button_size. This is a very important point, not only to make them all look the same, but for usability in general. We are setting it (in /res/values/dimens.xml of course!) to **48dp** (**D**ensity-inpendent **P**ixels), which is [the recommended minimum size for a touch target](https://material.io/guidelines/layout/metrics-keylines.html#metrics-keylines-touch-target-size)!

Feel free to play with the size of the buttons and observe by yourself that a smaller size button is very hard to touch. In fact, for a game, we should always use large sized touch targets, sometimes larger than the area that provides visual feedback. The bigger you can make the touch area for a control, the better it is. In this example, the touch area of the jump button could be as large as the right half of the screen.

## CODING THE TOUCHCONTROLLER

Create a new class called TouchController, let it take a View (our touch_controller layout) and hook up a touch-listener to each button in that view:

```kotlin
package com.ulfbenjaminsson.platformer

import android.annotation.SuppressLint
import android.view.MotionEvent
import android.view.View
import android.widget.Button

@SuppressLint("ClickableViewAccessibility")
class TouchController(view: View) : InputManager(), View.OnTouchListener {

    init {
        // Set touch listener for gamepad buttons
        listOf(R.id.gamepad_up, R.id.gamepad_down, R.id.gamepad_left, R.id.gamepad_right, R.id.gamepad_jump)
            .forEach { buttonId ->
                view.findViewById<Button>(buttonId).setOnTouchListener(this)
            }
    }

    override fun onTouch(v: View, event: MotionEvent): Boolean {
        val action = event.actionMasked
        when (action) {
            MotionEvent.ACTION_DOWN -> handleActionDown(v.id)
            MotionEvent.ACTION_UP -> handleActionUp(v.id)
        }
        return false
    }

    private fun handleActionDown(buttonId: Int) {
        when (buttonId) {
            R.id.gamepad_up -> verticalFactor -= 1
            R.id.gamepad_down -> verticalFactor += 1
            R.id.gamepad_left -> horizontalFactor -= 1
            R.id.gamepad_right -> horizontalFactor += 1
            R.id.gamepad_jump -> isJumping = true
        }
    }

    private fun handleActionUp(buttonId: Int) {
        when (buttonId) {
            R.id.gamepad_up -> verticalFactor += 1
            R.id.gamepad_down -> verticalFactor -= 1
            R.id.gamepad_left -> horizontalFactor += 1
            R.id.gamepad_right -> horizontalFactor -= 1
            R.id.gamepad_jump -> isJumping = false
        }
    }
}
```

onTouch is our listener / callback for button interactions. We have two cases that we care about. When the action is MotionEvent.ACTION_DOWN, it means that the user has pressed a button, so we check for the ID of the view that was touched and act accordingly. If the view is up or down, we subtract or add 1 to the vertical factor. Similarly, we subtract or add 1 to the horizontal factor if the touched button was left or right.

The second part, where we handle the MotionEvent.ACTION_UP action, reverses the addition or subtraction to the corresponding factor.

We are adding and subtracting instead of setting the value to 1 or -1 for multi-touch. For example, if you first tap on right and then on left, the character should stop, since you are pressing on both buttons at the same time. Once you release one of them, the movement is restored.

For the jump button, we set `isJumping` to true when it is down and to false when it is up. Simple.

Finally, we return false. This is important, because it tells the system that the event was not consumed by our listener and, therefore, the chain of listeners can continue. This chain of listeners includes the button's own click listener, which is responsible for changing the background image to one consistent with the button's state. If we return true, updating the button graphics will not happen.

That's all we need for input! Next, we need to update our MainActivity and then write some form of in-game test of the controls. :)

## CREATE ACTIVITY_MAIN.XML

We are currently not using a layout for our MainActivity - opting instead to simply fill the activity using our custom SurfaceView;

```kotlin
class MainActivity : AppCompatActivity() {
    private val TAG = "GameActivity"
    private lateinit var game : Game

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = Game(this)
        setContentView(game)
    }
```

```kotlin
[...]
```

Since SurfaceView does not support a view hierarchy we're going to have to change this set-up. We will let the activity hold two views - the Game and the touch_controller. Start by creating or editing [activity_main.xml](http://pastebin.com/aXHHrGkY):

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

    <include layout="@layout/touch_controller" />
</FrameLayout>
```

Notice the include-statement which brings in the entire view with ID "touch_controller", which we defined in a `touch_controller.xml`.

Next, we need to update the onCreate method of our MainActivity to make use of this new layout:

```kotlin
private lateinit var game : Game
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    game = findViewById<Game>(R.id.game)
    val input = TouchController(findViewById(R.id.touch_controller))
    game.setControls(input)
}
```

## Updating the Game constructor

At this point your application should be crashing in onCreate, due to an InflateException. The problem is our game's constructor. Our game is a View, and when we create those with code it's fine to use the single-argument constructor that we currently have:

```kotlin
class Game(context: Context) : SurfaceView(context), Runnable, SurfaceHolder.Callback {
    private val TAG: String = "Game"
```

However, when asking the view system to "inflate" a View for us, it will do so providing at least two arguments. Both a `Context`, and an `AttributeSet` (containing metadata from the XML file). So, for our Game-class to work in this new context, we need to either change our constructor, or add a secondary constructor. Easiest is to simply add the second argument to our existing constructor:

```kotlin
class Game(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), Runnable, SurfaceHolder.Callback {
    private val TAG: String = "Game"
```

## Testing the Input

First, add an InputManager member to our Game.kt, some public getter- and setters, and the lifecycle callbacks:

```kotlin
var inputs = InputManager() // a valid null-controller
```

```kotlin
fun setControls(control: InputManager){
    inputs.onPause(); //give the previous controller
    inputs.onStop(); //a chance to clean up
    inputs = control;
    inputs.onStart();
}
fun getControls() = inputs
```

```kotlin
//lifecycle callbacks
fun pause() {
    Log.d(TAG, "pause")
    inputs.onPause();
    isRunning = false
}
fun resume() {
    Log.d(TAG, "resume")
    inputs.onResume();
}
```

### Create a Player!

Next, create a Player class inheriting from DynamicEntity, and let it read the inputs:

```kotlin
package com.ulfbenjaminsson.platformer

const val PLAYER_RUN_SPEED = 6.0f //meters per second
val PLAYER_JUMP_FORCE: Float = -(GRAVITY / 2f) //whatever feels good!

class Player(spriteName: String, xpos: Float, ypos: Float) :
    DynamicEntity(spriteName, xpos, ypos) {
    val TAG = "Player"

    override fun update(dt: Float) {
        val controls: InputManager = engine.getControls()
        val direction: Float = controls._horizontalFactor
        velX = direction * PLAYER_RUN_SPEED

        if (controls._isJumping /*&& isOnGround*/) {
            velY = PLAYER_JUMP_FORCE
            /*isOnGround = false*/
        }
        super.update(dt) //parent will integrate our velocity and time with our position
    }
}
```

And that's it! You still need a bunch of polish - like turning the player in the direction she's moving, and figuring out if we're on the ground or not. But the player should now move in response to the button presses!

This is the general way of scaling a Entity's velocity with the input-factor. The input goes between -1 to 1, meaning full speed left to full speed right. We then scale the resulting velocity (which, in our game, is always given as "meters per second") with how many seconds have passed since last update. This will almost always be some small fraction of a second, and will yield almost exact results no matter how much your frame-rate jumps around.

![](img/b8fb7d34-0c47-4b10-a1eb-e678475bc119.png)

I encourage you to test this assertion! With PLAYER_RUN_SPEED set at 2 meters per second, and each tile being 1 meter wide, you can easily validate that the Player does indeed move exactly 2 blocks in a second - despite your unstable frame rate. Nice!

Floating point values are inherently unable to represent certain values, and will incur rounding errors limiting their precision at the extremes. At very low- and very high frame rates our integration is too simplistic to be robust, and can yield odd results. This is hardly a concern for a slow-moving and large-scale platformer like ours, but would cause problem for something like a physics engine. Robust (and fast!) integration is an area of active research in the games industry and we won't delve deeper into it.

## LIMITATIONS AND PROBLEMS

There are several limitations and problems with such a simple keypad. Apart from the fact that the buttons are quite small and hard to handle, the rest of the issues come from when users move the touch pointer. If the user moves outside the button, Android versions before API level 17 will trigger an event of the MotionEvent.ACTION_DOWN type, but from this API level onwards they will not.

If you want to handle this situation properly, you need to check on every move or action and validate whether it gets out of the rectangle for the original view to do a manual cancel. But this is not the only problem with move. If you tap on one button and move towards the opposite one, a new tap on the other button will not be detected, since it is an ACTION_MOVE and not an ACTION_DOWN. The solution for this is to check the position of each pointer in each event, see whether it is inside the rectangle of a button, and act accordingly.

There is also the problem of not being able to handle diagonal movements well. However, instead of trying to solve that issue with our virtual game pad, we will go ahead and create other input methods later in the course. Including, perhaps, an on-screen joystick? In other words - we'll return to the InputManager soon enough!

### Potential movement bugs:

Are you getting stuck on the ground or sticking to the ceiling? Make sure that your reset your velocity when colliding. Avoid getting the player stuck in tight spaces - consider making the Player slightly smaller than the standard tile size - 0.9f for example - so the Player doesn't end up oscillating in between (tight) floors and ceilings.

## **Recommended "reading":**
