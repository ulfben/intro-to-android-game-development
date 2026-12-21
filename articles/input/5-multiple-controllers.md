# Supporting Multiple Controllers

It is common for games to ask the user to select the control mode they prefer, but it is also a good practice to avoid friction as much as possible by not asking what is not necessary. There is no need to ask the user which one she wants if we can simply support them all at the same time.

A naive solution would be to edit our Game to support more than one InputManager. But a better solution is to create a new, *[composite](https://en.wikipedia.org/wiki/Composite_pattern)* inputmanager!

```kotlin
package com.ulfbenjaminsson.platformer

import java.util.ArrayList

class CompositeControl(vararg inputs: InputManager) :  InputManager() {
    private val _inputs = ArrayList<InputManager>()
    init {
        for (im in inputs) {
            _inputs.add(im)
        }
    }
    fun addInput(im: InputManager) {
        _inputs.add(im)
    }

    fun setInput(im: InputManager) {
        onPause()
        onStop()
        _inputs.clear()
        addInput(im)
    }

    fun update(dt: Float) {
        _isJumping = false
        _horizontalFactor = 0f
        _verticalFactor = 0f
        for(im in _inputs){
            im.update(dt)
            _isJumping = _isJumping || im._isJumping
            _horizontalFactor += im._horizontalFactor
            _verticalFactor += im._verticalFactor
        }
        clampInputs()
    }

    override fun onStart() {
        for (im in _inputs) {
            im.onStart()
        }
    }

    override fun onStop() {
        for (im in _inputs) {
            im.onStop()
        }
    }

    override fun onPause() {
        for (im in _inputs) {
            im.onPause()
        }
    }

    override fun onResume() {
        for (im in _inputs) {
            im.onResume()
        }
    }
}
```

The constructor takes a [vararg](https://docs.oracle.com/javase/8/docs/technotes/guides/language/varargs.html) - meaning that the argument may be passed as an array or as a sequence of InputManagers. This means we can construct our new InputManager in MainActivity like this:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    game = findViewById<Game>(R.id.game)
    val input = CompositeControl(
        VirtualJoystick(findViewById(R.id.virtual_joystick)),
        Gamepad(this),
        Accelerometer(this)
    )
    game.setControls(input)
}
```

To synchronize the readings from all the input controllers, we are going to use the update()-function that we created to accommodate our Accelerometer. So override update in CompositeControl and make sure you call it first in the game loop. We'll use it to populate the values of mHorizontalFactor, mVerticalFactor, and mJump with the ones read from the other controllers.

```kotlin
fun update(dt: Float) {
    _isJumping = false
    _horizontalFactor = 0f
    _verticalFactor = 0f
    for(im in _inputs){
        im.update(dt)
        _isJumping = _isJumping || im._isJumping
        _horizontalFactor += im._horizontalFactor
        _verticalFactor += im._verticalFactor
    }
    clampInputs()
}
```

We now have a game that can be controlled with a virtual joystick and a gamepad and sensors, all at the same time if you'd like. :)
