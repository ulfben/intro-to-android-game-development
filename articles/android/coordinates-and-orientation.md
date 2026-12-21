# Coordinates and orientation

When we draw an object on the screen we have to pass in the coordinates (x / y) we want to draw the object at. The available coordinates of a given Android device depend on the resolution of its screen. For example, my Virtual Device has a screen resolution of 1920x1080 pixels. That's 1920 on the **x-axis** (left-to-right) by 1080 pixels on the **y-axis** (top-to-bottom) *when held in a landscape mode*.

![carteesian coordinates of the screen](img/origin.jpg)

Android uses cartesian coordinate system which originates at the top-left corner at (x:0, y:0) and increases as we go left (x axis) and down (y axis), with the bottom right corner being pixel x:1919, y:1079 on my device. The only thing to keep in mind, really, is that **value of y increase** the further **down** we draw!

So; when we draw a bitmap or any other drawable to the screen, we must specify x and y coordinates. A bitmap is, of course, comprised of many pixels. So which pixel of a given bitmap is drawn at the x, y screen coordinate that we will specify? The answer is the top-left pixel of the Bitmap object.

![bitmap_coordinates.png](img/bitmap_coordinates.png)

### Detecting the screen resolution

It is frequently necessary to know the size of the "stage" available to us. This has becomes somewhat more complex since the introduction of folding screens, but here's a utility method showing one way to get it done. It returns a point with x = width and y = height.

```kotlin
private fun getDisplaySize(): Point {
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val windowMetrics = wm.currentWindowMetrics
        val insets = windowMetrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.navigationBars() or WindowInsets.Type.displayCutout()
        )
        val bounds = windowMetrics.bounds
        Point(
            bounds.width() - insets.left - insets.right,
            bounds.height() - insets.top - insets.bottom
        )
    } else {
        @Suppress("DEPRECATION")
        val display = wm.defaultDisplay //deprecated in API 30
        val size = Point()
        @Suppress("DEPRECATION") //deprecated in API 30
        display?.getSize(size)
        size
    }
}
```

You can call this from the onCreate method, to find your resolution before the Activity's view has been instantiated.

### Locking or checking the orientation

The default orientation for a phone is portrait, and on a tablet it's landscape. When rotating the device our Activity is generally destroyed and re-created from scratch - as per the Activity lifecycle. This is so that apps can build specific interfaces for landscape and portrait modes. For games we generally want to lock the orientation into either landscape or portrait, and have it be fixed for the duration of the play session.

There are two ways to specify that an activity should run in a specific orientation - in code by calling setRequestedOrientation in your onCreate-method:

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    requestedOrientation =
        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE //or ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
}
```

Or in the <activity> tag in the AndroidManifest.xml:

`<activity android:name=".TestActivity"
 android:theme="@android:style/Theme.NoTitleBar.Fullscreen"
 android:screenOrientation="landscape">`
(or "portrait", "sensor", "nosensor")

We can check the current orientation with;

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    //get the current display info
    val displayInfo = resources.configuration.orientation
    if (displayInfo == Configuration.ORIENTATION_LANDSCAPE) {
        Log.d(TAG, "Orientation: Landscape mode")
    } else {
        Log.d(TAG, "Orientation: Portrait mode")
    }
}
```
