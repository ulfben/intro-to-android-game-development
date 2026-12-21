# Physical Controllers

![2fd112c1-0e1b-4ae6-87e8-38e3bc5ee964.jpg](img/2fd112c1-0e1b-4ae6-87e8-38e3bc5ee964.jpg)

Most of you probably do not have a physical controller for your Android device. The vast majority of Android users don't. But in terms bang-for-your-buck, nothing will increase your games playability for less effort than support for real game pads! (plus, it allows your games to run on Android TV and other non-touch Androids)

The best part is; we can support both touch controls and physical controls simultaneously! Let's start with building a new InputManager for game pads, and then we'll look at how we can combine different InputManager and use them at the same time!

Check the bottom of this article for some tips if you don't have a controller yourself!

These devices work in a very similar way to [HID devices](https://en.wikipedia.org/wiki/Human_interface_device), either in the form of keyboards or as directional controls based on an axis (analog joysticks). All we have to do to handle them is to set the correct listeners. Some controllers (like [the MOGA Pocket](http://uk.pcmag.com/powera-moga-pocket-controller/2375/review/powera-moga-pocket-controller)) do have their own proprietary library but we won't cover those since they are very specific and they provide their own detailed documentation on how to integrate them. This is the case with the MOGA Pocket (more advanced MOGA controllers support two modes: proprietary and HID).

We can set listeners for the controller at the Activity level or View level. In any case, we will need to extend the class. There is no way to add a listener for these methods, they must be overridden. Since we are already extending the Activity class, we'll do it this way.

There are two types of events we need to listen for:

- [KeyEvent](https://developer.android.com/reference/android/view/KeyEvent.html): For all the button presses and, in some gamepads, also the directional cross
- [MotionEvent](https://developer.android.com/reference/android/view/MotionEvent.html): Events related to the movement along an axis: joysticks

We don't want to dump the input-management into our Activity - this InputManager should be a separate and self-contained class like both our earlier ones! So we will make a special listener in our Activity, that combines the two event types and then pass it into our new InputManager. The interface we need is very simple, let's call it GamepadListener:

```kotlin
import android.view.KeyEvent
import android.view.MotionEvent

interface GamepadListener {
    fun dispatchGenericMotionEvent(event: MotionEvent): Boolean
    fun dispatchKeyEvent(event: KeyEvent): Boolean
}
```

Inside the MainActivity, we create a method to set a listener of GamepadListener type. Since we only require one listener at a time, the method is **set** instead of **add**. To remove the listener, we just need to set it to null:

```kotlin
private var gamepadListener : GamepadListener? = null

fun setGamepadListener(listener: GamepadListener?) {
    gamepadListener = listener
}
```

Finally, we have to override [dispatchGenericMotionEvent](https://developer.android.com/reference/android/app/Activity.html#dispatchGenericMotionEvent(android.view.MotionEvent)) and [dispatchKeyEvent](https://developer.android.com/reference/android/app/Activity.html#dispatchKeyEvent(android.view.KeyEvent)) inside our Activity:

```kotlin
override fun dispatchGenericMotionEvent(ev: MotionEvent): Boolean {
    if (gamepadListener != null) {
        if (gamepadListener!!.dispatchGenericMotionEvent(ev)) {
            return true
        }
    }
    return super.dispatchGenericMotionEvent(ev)
}

override fun dispatchKeyEvent(ev: KeyEvent): Boolean {
    if (gamepadListener != null) {
        if (gamepadListener!!.dispatchKeyEvent(ev)) {
            return true
        }
    }
    return super.dispatchKeyEvent(ev)
}
```

Note that these methods uses the convention of returning true if the event was consumed and false otherwise. In our case, we will return true only if the event was consumed by the listener. In other cases, we will return the result to delegate the event to the base class.

It is very important to call the corresponding method in the super class, as there is a lot of processing done inside the Activity class that we do not want to discard accidentally.

With these components in place, we can proceed to create our Gamepad, which will extend InputManager and implement GamepadListener:

```kotlin
class Gamepad(val activity: MainActivity) : InputManager(), GamepadListener {
    override fun onStart() {
        super.onStart()
        activity.setGamepadListener(this)
    }

    override fun onStop() {
        activity.setGamepadListener(null)
    }
```

```kotlin
[...]
}
```

Hooking into the key and motion events of the Activity is something we want to limit as much as possible. This is why we override the onStop and onStart methods of the InputController to only set the listener while a game is running.

There are several possible controller layouts. In general, they usually have a cross control and/or an analog joystick. Some have several analog joysticks and, of course, buttons. All in all there are some important details about the events and [how different gamepads may be configured](https://developer.android.com/training/game-controllers/controller-input.html#button):

![](img/4b383e5c-9c5a-4f35-b22f-9bd9d1fedc3d.png)

- The cross control ([d-pad](https://en.wikipedia.org/wiki/D-pad)) can be made of buttons or it can be another analog joystick. If it has buttons, it will be handled as a KeyEvent with the same constants as D-Pad. If it is an analog joystick, it will use AXIS_HAT_X and AXIS_HAS_Y.
- Analog joysticks are handled via MotionEvent and we can read them using the getAxisValue method of the MotionEvent. The default joystick will use AXIS_X and AXIS_Y.
- We are not going to map the second analog joystick, but if you wanted to make use of it, it's mapped on the AXIS_Z and AXIS_RZ.
- The buttons are mapped as KeyEvent with the name of each button.

### Handling MotionEvents

When we receive a MotionEvent, we need to first validate that the event is from [a source we should read](https://developer.android.com/training/game-controllers/controller-input.html#input). The source is part of the event and it is a composition of flags. The ones we are interested in are:

- SOURCE_GAMEPAD: It indicates that the device has gamepad buttons such as A, B, X, or Y.
- SOURCE_DPAD: It indicates that the device has a D-Pad.
- SOURCE_JOYSTICK: It indicates that the device has analog control sticks

The only motion events we should process are the ones in which the source has the joystick flag set. Both gamepad and D-Pad sources will be sent as a KeyEvent. The handling of receiving a MotionEvent is as follows:

```kotlin
override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
    if (event.source and InputDevice.SOURCE_JOYSTICK != InputDevice.SOURCE_JOYSTICK) {
        return false //we don't consume this event
    }
    _horizontalFactor = getInputFactor(event, MotionEvent.AXIS_X, MotionEvent.AXIS_HAT_X)
    _verticalFactor = getInputFactor(event, MotionEvent.AXIS_Y, MotionEvent.AXIS_HAT_Y)
    clampInputs()
    return true //we did consume this event
}

private fun getInputFactor(event: MotionEvent, axis: Int, fallbackAxis: Int): Float {
    val device = event.device
    val source = event.source
    var result = event.getAxisValue(axis)
    var range = device.getMotionRange(axis, source)
    if (Math.abs(result) <= range.flat) {
        result = event.getAxisValue(fallbackAxis)
        range = device.getMotionRange(fallbackAxis, source)
        if (Math.abs(result) <= range.flat) {
            result = 0.0f
        }
    }
    return result
}
```

First, we check the source. If it is not from a joystick, we just return false, since we won't be consuming this event.

Then we read the axis values for MotionEvent.AXIS_X and MotionEvent.AXIS_Y and assign them to our variables. This is meant to read the default joystick. But we are not done. It is possible that the controller has a cross that works as an analog joystick.

To decide whether we read the secondary joystick, we check if there was input on the default one. If not, we assign the value from the secondary one to our variables.

It is important to note that most analog joysticks are not perfectly aligned at 0, so comparing the input with 0 is not a valid way to detect if the joystick was moved! What we need to do is to read the flat value of the motion range of the device. As you can see this is trivial, since all this information is a part of the MotionEvent.

Then, if there was no input from the default axis, we assign the value of AXIS_HAT_X and AXIS_HAT_Y to our result. We also check whether the input of the axis is above its flat value and set it to 0 if it is not. If we don't do this our character will move very slowly without any input at all.

Finally, we return true to indicate that we have consumed the event.

### Handling KeyEvents

The implementation of dispatchKeyEvent is almost identical to the one we did for the basic on-screen gamepad:

```kotlin
override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    val action = event.action
    val keyCode = event.keyCode
    var wasConsumed = false
    if (action == MotionEvent.ACTION_DOWN) { // User started pressing a button
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            _verticalFactor -= 1.0f
            wasConsumed = true
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            _verticalFactor += 1.0f
            wasConsumed = true
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            _horizontalFactor -= 1.0f
            wasConsumed = true
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            _horizontalFactor += 1.0f
            wasConsumed = true
        }
        if (isJumpKey(keyCode)) {
            _isJumping = true
            wasConsumed = true
        }
    } else if (action == MotionEvent.ACTION_UP) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            _verticalFactor += 1.0f
            wasConsumed = true
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            _verticalFactor -= 1.0f
            wasConsumed = true
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            _horizontalFactor += 1.0f
            wasConsumed = true
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            _horizontalFactor -= 1.0f
            wasConsumed = true
        }
        if (isJumpKey(keyCode)) {
            _isJumping = false
            wasConsumed = true
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_B) {
            activity.onBackPressed() //backwards comp
        }
    }
    return wasConsumed
}

fun isJumpKey(keyCode: Int): Boolean {
    return keyCode == KeyEvent.KEYCODE_DPAD_UP || keyCode == KeyEvent.KEYCODE_BUTTON_A || keyCode == KeyEvent.KEYCODE_BUTTON_X || keyCode == KeyEvent.KEYCODE_BUTTON_Y
}
```

The only significant difference is that we are comparing key codes to the constants for the D-Pad instead of view ID. Apart from this, the logic is exactly the same.

We also have to take care of mapping the B-button to act as the back key. This is the standard behavior on modern Androids, but it wasn't always, so we need to handle it manually. We simply call onBackPressed() on our Activity. Speaking of default buttons, [the recommendation](https://developer.android.com/training/game-controllers/controller-input?hl=he) is to always use BUTTON_A as the primary game action.

### Detecting gamepads

It is a good practice to check whether a controller is connected when we launch the game. This allows us to display a help screen on how to play with a controller before the user starts playing. We should also check whether the controller is disconnected while the game is already running to pause it.

While checking for controllers can be done via the InputDevice class, checking for changes in the controllers was only introduced in API level 16 (Jelly Bean).

We are not going to provide a backward-compatible solution to detect the connection and disconnection of controllers. If you need to do it, there are [detailed steps in the official documentation](http://developer.android.com/training/game-controllers/compatibility.html); these basically use a polling mechanism over input devices and check for changes in the list.

We are going to check for gamepads during the onResume-callback of MainActivity. If an input device is present we will show [a Toast](https://developer.android.com/guide/topics/ui/notifiers/toasts.html) (a small pop-up) to let the user know we've detected it.

```kotlin
override fun onResume() {
    Log.d(TAG, "onResume");
    super.onResume()
    if(isGameControllerConnected()){
        Toast.makeText(this, "Gamepad detected!", Toast.LENGTH_LONG).show();
    }
    game.resume()
}
```

The method to check if there is a controller connected is as follows:

```kotlin
fun isGameControllerConnected(): Boolean {
    val deviceIds = InputDevice.getDeviceIds()
    for (deviceId in deviceIds) {
        val dev = InputDevice.getDevice(deviceId)
        val sources = dev.sources
        if (sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD ||
            sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
        ) {
            return true
        }
    }
    return false
}
```

We iterate over the input devices and, if the source of any of them is a gamepad or a joystick, we return true. If no device is found with these sources, we return false.

Note that each InputDevice also has a name. This can be useful to identify specific gamepads in case you want to show different help screens such as for Nvidia Shield. To check whether a controller gets disconnected during gameplay, we need to register an InputDeviceListener on the InputManager and process the events. We will make MainActivity implement InputDeviceListener.

```kotlin
class MainActivity : AppCompatActivity(), InputManager.InputDeviceListener{
    private val TAG = "GameActivity"
    private lateinit var game : Game

[...]
    override fun onInputDeviceAdded(p0: Int) {
        Toast.makeText(this, "Input Device Added!", Toast.LENGTH_LONG).show();
    }

    override fun onInputDeviceRemoved(p0: Int) {
        //probably pause the game and show some dialog
        Toast.makeText(this, "Input Device Removed!", Toast.LENGTH_LONG).show();
    }

    override fun onInputDeviceChanged(p0: Int) {
        Toast.makeText(this, "Input Device Changed!", Toast.LENGTH_LONG).show();
    }
[...]
}
```

You should filter these events on the device type, in the same way we did for isGameControllerConnected!

### Should you get a gamepad?

If you don't have a game pad this implementation will be difficult to test. But worse than that; you really can't understand the user benefit until you've tried playing with one! So I would really recommend picking a game pad up if you enjoy games - even if you don't play much on your Android device at the moment! From my personal experience, a physical controller is *the* convincing argument for accepting Android as a games platform.

Android Authority [reviewed a ton of controllers](http://www.androidauthority.com/best-bluetooth-gaming-controllers-403184/) a couple of years back. I personally use the [Mad Catz C.T.R.L.R](http://www.madcatz.com/gamepads/ctrlr.php) and can heartily recommend it. It is expensive, but a joy to use and completely changed my gaming habits - pushing the New 3DS aside as my primary console in favor of "premium games" on my phone.

Just make sure you do your research before purchasing games on the Play Store - as far as I can tell there is no way to filter on game pad support. So while Rockstar's [entire library of games](https://play.google.com/store/apps/dev?id=7086639890153802127&hl=en) (Max Payne, GTA, Bully etc) all work superbly with the controller, [Square Enix](https://play.google.com/store/apps/developer?id=SQUARE+ENIX+Co.,Ltd.&hl=en) often go out of their way to *disable* game pad support even when using engines that provide it out of the box (eg. Unity)!
