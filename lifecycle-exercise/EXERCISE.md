# Exercise: The Activity Lifecycle

You have read the theory behind the Activity lifecycle, so let's walk through an example to demonstrate the full lifecycle, including how to save activity state and as a bonus I'll also show how to format string resources. I'm attaching a sample project for you to follow along in. **Import it** with Android Studio to follow along.

- lifecycledemo_start_2024-1.zip

**Lifecycle demo** project is a very simple project that has two activities to demonstrate the activity lifecycle and how the various lifecycle methods are called. When you run the application, the screen of `MainActivity` is displayed:

![Main Activity](img/MainActivity.PNG)

## VIEWING STATE TRANSITIONS

Each method in this sample writes to the Android debug log (check your logcat output window) to indicate activity state. When the app first starts, the output window displays the state changes of **Activity A**:

```kotlin
MainActivity: Activity A - onCreate
MainActivity: Activity A - onStart
MainActivity: Activity A - onResume
```

When we click the **Start Activity B** button, we see **Activity A** pause and stop while **Activity B** goes through its state changes:

```kotlin
MainActivity: Activity A - onPause
SecondActivity: Activity B - onCreate
SecondActivity: Activity B - onStart
SecondActivity: Activity B - onResume
MainActivity: Activity A - onStop
```

As a result, **Activity B** is started and displayed in place of **Activity A**:

![Second Activity](img/secondactivity.PNG)

When we click the **Back button**, **Activity B** is first paused, **Activity A** is resumed, and then **Activity B** is destroyed:

```kotlin
SecondActivity: Activity B - onPause
MainActivity: Activity A - onRestart
MainActivity: Activity A - onStart
MainActivity: Activity A - onResume
SecondActivity: Activity B - onStop
SecondActivity: Activity B - onDestroy
```

## ADDING A CLICK COUNTER

Next, we're going to change the application so that we have a button that counts and displays the number of times it is clicked. First, let's add an integer clickCounter member variable to `MainActivity`:

```kotlin
var clickCounter = 0
```

Next, let's edit the **res/layout/activity_main.xml** layout file and add a new `clickButton` that displays the number of times the user has clicked the button. The resulting **activity_main.xml** should resemble the following:

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/main"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    tools:context=".MainActivity">

    <Button
        android:id="@+id/myButton"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/myButtonText"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <Button
        android:id="@+id/clickButton"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="@string/clickbutton_label"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/myButton" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

### Formatting Strings

The clickButton needs a label, and as with all user-facing strings we should define it in `/res/values/strings`, right? But those are static values - so how can we update the label with the click count at runtime? Open your `/res/values/strings.xml` and it should look something like this:

```xml
<resources>
    <string name="app_name">LifecycleDemo</string>
    <string name="myButtonText">Start Activity B</string>
    <string name="clickbutton_label">I\'ve been touched %1$d times.</string>
    <string name="activity_b">Activity B</string>
</resources>
```

Notice that odd "`%1$d`"? That's called a "format argument" and allows us to perform variable substitution at runtime. In this sample the format string has one argument; `%1$d`. `%1` means it's the first variable, and `$d` means it's a decimal number. You could have any number of arguments, [of any type](https://developer.android.com/reference/java/util/Formatter.html); *"Touched `%1$d` times. Time since last: `%2$s`"* - for example, has two arguments and the second one is a string.

So at runtime we simply grab the string from our resources, and pass it to [String.format](https://developer.android.com/reference/java/lang/String.html#format(java.lang.String,%20java.lang.Object...)) together with all the variables we want to insert;

```kotlin
val label = String.format(getString(R.string.clickbutton_label), clickCounter)
```

Now that we know how to format string resources, let's add the following code to the end of the `onCreate` method in `MainActivity` – this code inflates the Button-widget, sets its label and create a listener to perform an action when the button is clicked:

```kotlin
val clickButton = findViewById<View>(R.id.clickButton) as Button
clickButton.text = String.format(getString(R.string.clickbutton_label), clickCounter)
clickButton.setOnClickListener {
    clickCounter++
    clickButton.text = String.format(getString(R.string.clickbutton_label), clickCounter)
}
```

When we build and run the app again, a new button appears that increments and displays the value of `clickCounter` on each click:

![touched_4.PNG](img/touched_4.PNG)

But when we rotate the device to portrait mode, this count is lost:

![touched_4_rotated.PNG](img/touched_4_rotated.PNG)

Examining the application output, we see that **Activity A** was paused, stopped, destroyed, *recreated*, restarted, then resumed during the rotation from landscape to portrait mode:

```kotlin
MainActivity: Activity A - onPause
MainActivity: Activity A - onStop
MainActivity: Activity A - onDestroy

MainActivity: Activity A - onCreate
MainActivity: Activity A - onStart
MainActivity: Activity A - onResume
```

Rotation always destroys (and re-creates) an Activity, losing all of its instance state. But rotation is not the only thing that triggers life-cycle events. Activity destruction is common, expected and *entirely out of our control*. The operating system (or user) can pause, stop or destroy our app *at any point*, so we must learn to handle the application life cycle correctly.

Let's add some code to save and restore the instance state!

## PRESERVING INSTANCE STATE

Before Activity A is destroyed, Android automatically calls `onSaveInstanceState` and passes in a `Bundle` that we can use to store instance state. We can use that to save our click count! The Bundle uses a key-value pair system so let's start with declaring our key. Add this member to the class;

```kotlin
private val CLICK_COUNT = "click_count"
```

Then, let's use the Bundle and our key to save the `clickCounter` value as an integer, in `onSaveInstanceState`:

```kotlin
override fun onSaveInstanceState(outState: Bundle) {
    outState.putInt(CLICK_COUNT, clickCounter)
    Log.d(tag, "Activity A - Saving instance state")
    // always call the base implementation!
    super.onSaveInstanceState(outState)
}
```

When **Activity A** is recreated and resumed, Android passes this Bundle back into our `onCreate` method. Let's add code to `onCreate` restore the clickCounter value from the passed-in `Bundle`. Add the code just before the line where `clickButton` is defined and initialized:

```kotlin
if(savedInstanceState != null){
    clickCounter = savedInstanceState.getInt(CLICK_COUNT, 0);
    Log.d(tag, "Activity A - Recovered instance state");
}
```

Build and run the app again, then click the second button a few times. When rotating the device to portrait mode, the count is preserved!

![touched_rotated_preserved.PNG](img/touched_rotated_preserved.PNG)

Let's take a look at the output window to see what happened:

```kotlin
MainActivity: Activity A - onPause
MainActivity: Activity A - Saving instance state
MainActivity: Activity A - onStop
MainActivity: Activity A - onDestroy

MainActivity: Activity A - onCreate
MainActivity: Activity A - Recovered instance state
MainActivity: Activity A - onStart
MainActivity: Activity A - onResume
```

Before the `onStop` method was called, our new `onSaveInstanceState` method was called to save the clickCounter value in a `Bundle`. Android passed this `Bundle` back to us when it called our `onCreate` method, and we were able to used it to restore the clickCounter value to where we left off.

The Bundle is an efficient way of maintaining session-data - it is *not* permanent. When the app lifecycle ends the session data goes away to. If you want *persistent* storage you can use [Shared Preferences](https://developer.android.com/guide/topics/data/data-storage.html#pref) (for storing small amounts of information in key-value pairs) or [SQLite](https://developer.android.com/guide/topics/data/data-storage.html#db) (a database to read and write structured data). You can also [save arbitrary files](https://developer.android.com/training/basics/data-storage/files.html) in Android's file system.
