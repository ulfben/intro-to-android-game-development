# Going Fullscreen

We are building a game. We want to have all the screen space of the device and no distractions. There used to be primarily two items that took screen space away from us:

- **The Status bar:** The bar on the top of the screen where the time, battery, WiFi, mobile signal, and notifications are displayed.
- **The Navigation bar:** This is the bar where the back, home, and recent buttons are placed. It may be located in different places according to the orientation of the device

![d4014b8a-bcd0-46da-9369-056ba569f8d9.png](img/d4014b8a-bcd0-46da-9369-056ba569f8d9.png)

The Navigation bar was introduced on Ice Cream Sandwich as a replacement for physical buttons. But, even today, some manufacturers decide to use physical buttons instead, so it may or may not be there. The first thing we can do is to tell the system that we want to be fullscreen. There is a flag with the [SYSTEM_UI_FLAG_FULLSCREEN](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_FULLSCREEN) name, which seems to be what we are looking for. The problem is that this flag was introduced in the early versions of Android when there was no Navigation bar. Back then, it really meant fullscreen but from Ice Cream Sandwich onwards, it just means "remove the Status bar".

![5552cc75-230b-4f58-86dc-8914981a5b48-1.png](img/5552cc75-230b-4f58-86dc-8914981a5b48-1.png)

Along with the Navigation bar, some ways to handle fullscreen were added, and the approach was further refined in KitKat.

### Before KitKat – almost fullscreen

On Android 4.0, together with the Navigation bar two new flags were added to handle the Navigation bar in addition to the existing fullscreen flag:

- [SYSTEM_UI_FLAG_HIDE_NAVIGATION](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_HIDE_NAVIGATION): This tells the system to hide the Navigation bar
- [SYSTEM_UI_FLAG_LOW_PROFILE](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LOW_PROFILE): This puts the device in "low profile" mode, dimming the icons on the Navigation bar and replacing them with just dots

While it is true that the "hide navigation" flag hides the Navigation bar completely, the bar will reappear as soon as you touch anywhere on the screen, since this mode is designed to be used for non-interactive activities such as video playback. So, [SYSTEM_UI_FLAG_HIDE_NAVIGATION](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_HIDE_NAVIGATION) is not much use to us. So back then we had to be happy with just dimming the Navigation bar and getting rid of the Status bar:

![](img/3c22a4d5-da5f-4ef5-b30c-8eee6fcf622a.png)

Here's some sample code for the MainActivity to remove the Status bar and put the device in a low profile mode:

```kotlin
override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (!hasFocus) {
        return
    }
    val decorView = window.decorView
    decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LOW_PROFILE
}
```

We are overriding the [onWindowFocusChanged](https://developer.android.com/reference/android/app/Activity.html#onWindowFocusChanged) method in the main Activity. This is the recommended place to handle the flags, since it is called whenever the window focus changes. When the app regains focus, we don't know in which status the bars are. So, it is a good practice to ensure that things are the way we want them. There are two more flags we haven't mentioned yet. They were introduced in API level 16 and are designed to take care of how the layout reacts to the appearance and disappearance of elements.

- The [SYSTEM_UI_FLAG_LAYOUT_STABLE](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LAYOUT_STABLE) flag means that the layout will be consistent, independent of the elements being shown or hidden.
- The [SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN) flag tells the system that our stable layout will be the one in the fullscreen mode — without the navigation bar.

This means that if/when the status bar is shown, the layout will not change positions, which is good, otherwise it will look like a glitch. It also means that we need to be careful with margins, so nothing important gets covered by the Status bar. **Note:** stable layout only exists from the Jelly Bean version onwards (API level 16+). For Ice Cream Sandwich, [SYSTEM_UI_FLAG_LAYOUT_STABLE](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LAYOUT_STABLE) does not work. But there are very few devices with this version and the Status bar is shown on very few occasions, so it is acceptable. The real fullscreen mode was introduced in KitKat.

### Android 4.4 until Android 10 – [immersive mode](https://developer.android.com/training/system-ui/navigation.html)

On KitKat, a new mode was introduced: [the immersive mode](https://developer.android.com/training/system-ui/immersive.html). Immersive mode hides the Status and Navigation bars completely. It is designed, as the name indicates, for fully-immersive experiences, which means games mostly. Even when the Navigation bar appears again, it is semitransparent instead of black and overlaid on top of the game. Immersive mode can be used in two ways: normal and sticky. Both of them are fullscreen and the user is shown a tip the first time the app is put in this mode with an explanation of how to get out of it:

![de9feb63-4c76-4a98-9d06-056f5b5c97b3.jpg](img/de9feb63-4c76-4a98-9d06-056f5b5c97b3.jpg)

The immersive *nonsticky* mode will keep the Status and Navigation bars visible once they are shown - it will effectively forget the flag. The immersive *sticky* mode will remember and return the flag a few seconds after the user asked to see the bars, returning to the real fullscreen. The recommended mode for games is to use sticky immersion. The code to put the app in the fullscreen sticky immersion mode was as follows:

```kotlin
override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (!hasFocus) {
        return
    }
    val decorView = window.decorView
    decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
}
```

In this case, as in the previous one, we are requesting the use of a stable layout, and we are making it as if it is fullscreen. This time, we include a flag to make the stable layout the one with no Navigation bar ([SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)). We also add the flags to hide the Status bar (fullscreen) and the Navigation bar (hide navigation). Finally, we ask for the immersive sticky mode. The result is a real fullscreen game:

![fb8cf191-856a-41a5-a1e1-e10ce757d0e5.png](img/fb8cf191-856a-41a5-a1e1-e10ce757d0e5.png)

With this configuration, even when the user does a gesture to show the Status and Navigation bars, they are shown in a semitransparent way overlaid on top of our game:

![0d64a6e4-03dd-4b44-a8be-2a3fd779e530.png](img/0d64a6e4-03dd-4b44-a8be-2a3fd779e530.png)

Unfortunately, the sticky mode requires us to add the [SYSTEM_UI_FLAG_HIDE_NAVIGATION](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_HIDE_NAVIGATION) flag to put the Navigation bar in the sticky mode. This has a very bad side-effect in older versions of Android, making the Navigation bar appear and disappear continuously as soon as you touch the screen, since this flag without the immersive mode means something different. In addition to this, the [SYSTEM_UI_FLAG_LOW_PROFILE](https://developer.android.com/reference/android/view/View.html#SYSTEM_UI_FLAG_LOW_PROFILE) flag does not have any effect on the versions in which the immersive mode is available. This makes sense, since it is considered a replacement and an improvement on it.

### Putting fullscreen together (pre-Android 10):

Since we have two different modes for requesting fullscreen, one prior to KitKat ("low profile") and one from KitKat until Android R ("immersive mode"), and the flags for hiding the Navigation bar do not play together nicely, we need to make a different configuration based on which version of Android the device is running on:

```java
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if(!hasFocus) {
            return;
        }
        View decorView = getWindow().getDecorView();
        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.KITKAT){
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LOW_PROFILE
            );
        } else {
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        }
    }
```

With this code, we give the expected game experience to each one of the Android versions; a low profile with a dimmed Navigation bar on the versions older than KitKat and the full-immersive mode on devices up to Android 10.

However, if you were using this code and have updated your compile SDK version to **30**, you will soon notice that all of these APIs are now deprecated!

# Edge-to-edge with Android R

[In 2019 Google introduced the concept of going edge to edge](https://medium.com/androiddevelopers/gesture-navigation-going-edge-to-edge-812f62e4e83e), as a way supports fully gesture-based navigation in Android 10.

![e2e-intro.gif](img/e2e-intro.gif)

*Going edge-to-edge* describes apps expanding their content to extend across the entire screen to achieve a more immersive look.

By default, apps are laid out below the status bar at the top (on the y-axis), and above the navigation bar at the bottom. Together, the status bar and the navigation bar are called the *system bars*. "Normal" apps have three things they should do to play well in this modern system: they have to layout the app in fullscreen, they have to change the colors and transparency of the system bars, and they have to handle visual overlaps.

For once, game developers have it easier. because we don't have a view hierarchy and because we don't really care about (system) gestures, we can "simply" request to be laid out in immersive mode and hide all overlaps (so called *insets*). The new immersive mode disables the system gestures while the user is interacting with the game, but allows the user to re-enable the system gestures by swiping from the bottom of the screen.

So, the modern way of going full-screen for games:

### Laying out your game edge-to-edge:

```kotlin
override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus){
        // Tell the Window that our app is going to responsible for fitting for any system windows.
        // This is similar to: view.setSystemUiVisibility(LAYOUT_STABLE | LAYOUT_FULLSCREEN)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        // the decor view is the true root of the Window's view hierarchy. It contains both the "decor" (i.e. the window's title (action bar) and also contains the app-supplied content view.
        //we need the root view so we can get its insetController
        val insetsController = window.decorView.windowInsetsController ?: return
        //Hide the keyboard (IME = "input method editor")
        insetsController.hide(WindowInsets.Type.ime())
        // set the modern equivalent to Sticky Immersive Mode:
        insetsController.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        // hide both the system bars (eg. the status and navigation bars):
        insetsController.hide(WindowInsets.Type.systemBars())
    }
}

Use BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE to only show systemBars temporarily when when swiping, BEHAVIOR_SHOW_BARS_BY_SWIPE will show them permanently after swiping.
```

### A complete solution, with backwards compatibility:

Place this in the Activity that you want to run in fullscreen:

```kotlin
override fun onWindowFocusChanged(hasFocus: Boolean) {
     super.onWindowFocusChanged(hasFocus)
     if (hasFocus) hideSystemUI()
 }

 private fun hideSystemUI() {
     if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) { //handle older SDKs, using the deprecated systemUiVisbility API
         @Suppress("DEPRECATION")
         window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                 // Set the content to appear under the system bars so that the
                 // content doesn't resize when the system bars hide and show.
                 or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                 or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                 or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                 // Hide the nav bar and status bar
                 or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                 or View.SYSTEM_UI_FLAG_FULLSCREEN)
     } else {
         // Tell the Window that our app is going to responsible for fitting for any system windows.
         // This is similar to: view.setSystemUiVisibility(LAYOUT_STABLE | LAYOUT_FULLSCREEN)
         WindowCompat.setDecorFitsSystemWindows(window, false)
         // the decor view is the true root of the Window's view hierarchy. It contains both the "decor" (i.e. the window's title (action bar) and also contains the app-supplied content view.
         //we need the root view so we can get its insetController
         val insetsController = window.decorView.windowInsetsController ?: return
         //Hide the keyboard (IME = "input method editor")
         insetsController.hide(WindowInsets.Type.ime())
         // set the modern equivalent to Sticky Immersive Mode:
         insetsController.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
         // hide both the system bars (eg. the status and navigation bars):
         insetsController.hide(WindowInsets.Type.systemBars())
     }
 }
```

### More Reading:

- [Using Immersive Mode](https://developer.android.com/training/system-ui/immersive.html)
