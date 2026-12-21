# Accelerometer Controls

Sensors are a common way to control games on smart phones. They work fine when the only controls in the game are left and right (like a car racing game). If you plan to also move up and down, you need to ask the player to do a calibration at the beginning of the game to make it usable. Note that, when you are using only one axis, such calibration is not necessary.

In addition to this, the up and down movement tends to interfere with the sensorLandscape orientation. So, make sure you lock the orientation of your app if you're going to be using sensor inputs to steer with.

Let's create an InputManager that can track device motion and orientation. We will be using both the accelerometer and magnetometer for accurate readings. Since "accelerometer controls" is an established term (blame the Wii) we might as well call our new class `Accelerometer`.

`class Accelerometer(val _activity: MainActivity) : InputManager() {`

`}`

### Listening to sensor events:

You need to register a listener for the accelerometer and another one for the magnetic field (= gravity sensor!). You should only listen to the sensors while the game is running, so we will override the life cycle methods to register and unregister sensors accordingly:

```kotlin
private fun registerListeners() {
    val sm = _activity.getSystemService(Activity.SENSOR_SERVICE) as SensorManager
    sm.registerListener(
        _accelerometerListener,
        sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
        SensorManager.SENSOR_DELAY_GAME
    )
    sm.registerListener(
        _magneticListener,
        sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
        SensorManager.SENSOR_DELAY_GAME
    )
}

private fun unregisterListeners() {
    val sm = _activity.getSystemService(Activity.SENSOR_SERVICE) as SensorManager
    sm.unregisterListener(_accelerometerListener)
    sm.unregisterListener(_magneticListener)
}

override fun onResume() {
    registerListeners()
}

override fun onPause() {
    unregisterListeners()
}
```

Sensors can report values very very often. The default data delay (SENSOR_DELAY_NORMAL) is suitable for monitoring typical screen orientation changes and uses a delay of 200 000 microseconds. You can specify other data delays, such as SENSOR_DELAY_UI (60 000 microsecond delay), SENSOR_DELAY_FASTEST (0 microsecond delay) or, as in our case, SENSOR_DELAY_GAME (20 000 microsecond delay). As of Android 3.0 (API Level 11) you can also specify the delay as an absolute value (in microseconds). We are using SensorManager.SENSOR_DELAY_GAME is often a good default for real-time games.

The delay that you specify is only a suggested delay. The Android system can (and will!) alter this delay. As a best practice, you should specify the largest delay that you can live with (that is, you should choose the slowest sampling rate that still meets the needs of your application). Using a larger delay keep your CPU load lower and therefore uses less power.

We are setting objects as listeners. Each listener will just copy the values of the sensor into a local array that we will process later on. It is *crucial* that we avoid blocking in the sensor listeners as they might be called incredibly frequently. So just copy the data and filter later! For example, in the case of an accelerometer, we do;

```kotlin
private const val LENGTH = 3 //azimuth (z), pitch (z), roll (y)
private val _lastAccels = FloatArray(LENGTH)
```

```kotlin
private val _accelerometerListener: SensorEventListener = object : SensorEventListener {
    override fun onSensorChanged(event: SensorEvent) {
        System.arraycopy(event.values, 0, _lastAccels, 0, LENGTH)
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
}
```

And for the magnetic sensor we do:

```kotlin
private val _lastMagFields = FloatArray(LENGTH)
```

```kotlin
private val _magneticListener: SensorEventListener = object : SensorEventListener {
    override fun onSensorChanged(event: SensorEvent) {
        System.arraycopy(event.values, 0, _lastMagFields, 0, LENGTH)
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
}
```

### Processing the sensor data:

As I mentioned, these listeners are only copying the raw sensor data into some local arrays. These will need processing, which will happen later in an update() method. But first we need to implement the processing logic!

There are some things we must take into consideration when processing data from the accelerometer and the geomagnetic sensor. First: some devices lack a magnetic field sensor. The first Nvidia Shield and specific versions of Nook are some examples. In those cases we use a simplified version by faking the magnetic readings using the accelerometer.

Second: the sensors report data relative to the default orientation of the device (either landscape or portrait). We have to take this into consideration while processing the values.

With that said, here's how you can process the horizontal axis:

```kotlin
private const val DEGREES_PER_RADIAN = 57.2957795f

private val _rotationMatrix = FloatArray(4 * 4)
private val _orientation = FloatArray(LENGTH)
private val _lastMagFields = FloatArray(LENGTH)
private val _lastAccels = FloatArray(LENGTH)
private val _rotation: Int //default orientation of the device

private fun getHorizontalAxis(): Float {
    if (!SensorManager.getRotationMatrix(_rotationMatrix, null, _lastAccels, _lastMagFields)) {
        // Case for devices that DO NOT have magnetic sensors
        if (_rotation == Surface.ROTATION_0) {
            return -_lastAccels[0] * 5
        } else {
            return -_lastAccels[1] * -5
        }
    } else { //we have a geomagnetic sensor and are not in free fall! Jay! :D
        if (_rotation == Surface.ROTATION_0) {
            SensorManager.remapCoordinateSystem(
                _rotationMatrix,
                SensorManager.AXIS_Y,
                SensorManager.AXIS_MINUS_X,
                _rotationMatrix
            )
            SensorManager.getOrientation(_rotationMatrix, _orientation)
            return _orientation[1] * DEGREES_PER_RADIAN
        } else {
            SensorManager.getOrientation(_rotationMatrix, _orientation)
            return -_orientation[1] * DEGREES_PER_RADIAN
        }
    }
}
```

`getHorizontalAxis` works like this:

- Calculates the rotation matrix using the last data from the accelerometer and the magnetic sensor.
- If it could not be calculated (lack of a magnetic field sensor), the method returns false. We have to rely on an approximation using the accelerometer values. Based on the rotation of the device, we use one axis or the other
- If it returns true, all goes well. Based on the rotation of the device, we decide whether we need to remap the coordinate system or not and then return the orientation, converted into degrees.
- You can compare this code to [Google's sample code](https://developer.android.com/guide/topics/sensors/sensors_position.html#sensors-pos-orient) for all details.

The default rotation of the device can be read in the constructor of the Accelerometer-class like this:

```kotlin
init {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        _rotation = _activity.display?.rotation ?: 0
    } else {
        _rotation = activity.windowManager.defaultDisplay.rotation
    }
}
```

### Adding `update(dt: float)` to our InputManager hierarchy

Since we need to regularly process the sensor data, it's a good idea to expand our InputManager's interface with an update()-method. The game engine will call this at the start of every frame so our controllers can have all their values ready before the game world start updating. Once you have added an `open fun update(dt: float)` to the InputManager, you can override it in the Accelerometer class:

```kotlin
override fun update(dt: Float) {
    _horizontalFactor = clamp(getHorizontalAxis() / MAX_ANGLE, MIN_INPUT, MAX_INPUT)
    _verticalFactor = 0.0f
}
```

The method converts the reading (in degrees) into values in the range [-1, 1] by using the maximum angle at which we consider it to be fully tilted. I recommend you to play with this constant and start with 30 degrees. For more information on handling sensors, you can [check the official documentation](https://developer.android.com/guide/topics/sensors/sensors_overview.html).

### Adding waggle actions!

Rotation isn't the only thing we can detect with our Accelerometer class. An action that saw heavy use in many Wii games was the Wiimote shake. It's a bit frustrating to shake your controller when it is also the primary screen, but for occasional spice (... maybe the teleportation action in Asteroids, to increase the disorientation factor? Hm...) it can be great! One way to implement basic shaking could be;

```kotlin
private const val SHAKE_THRESHOLD = 3.25f // m/S^2
private const val SHAKE_COOLDOWN: Long = 300 //ms

private var _lastShake: Long = 0 //avoid constant jumping for minor movements of the device

private fun isJumping(): Boolean {
    if (System.currentTimeMillis() - _lastShake < SHAKE_COOLDOWN) {
        return _isJumping //return the old value until cooldown time has passed.
    }
    val x = _lastAccels[0]
    val y = _lastAccels[1]
    val z = _lastAccels[2]
    val acceleration = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
    if (acceleration > SHAKE_THRESHOLD) {
        _lastShake = System.currentTimeMillis()
        return true
    }
    return false
}
```

We first check if enough time has passed since last time we detected a shake, otherwise we'd be very jittery indeed!

After the cooldown check we read out the acceleration of the device. The sensor always provides three values, for acceleration along the three axis. The easiest way to think about this is to imagine three masses on springs all at right angles to each other; as you move the device around and the springs stretch and contract, x, y and z contain their lengths.

We take the square root to calculate the magnitude of the acceleration. Imagine if, instead of the three masses on springs, you had just one, always pointing exactly in the direction the device is being accelerated in. It's actually possible to work out what that system would look like from the values we have, and that's what's being done here: **acceleration** is how much such a spring would get stretched.

Both the SHAKE_THRESHOLD and COOLDOWN values are completely arbitrary - you must play test and find what values works best for your game!

The complete update, with horizontal movement and jumping, now looks like this:

```kotlin
override fun update(dt: Float) {
        _horizontalFactor = clamp(getHorizontalAxis() / MAX_ANGLE, MIN_INPUT, MAX_INPUT)
        _verticalFactor = 0.0f
        _isJumping = isJumping()
}
```

Don't forget to add `open fun update(dt: Float){}` to your base InputManager. :)
