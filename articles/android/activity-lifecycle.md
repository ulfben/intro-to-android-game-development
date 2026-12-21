# The Activity Lifecycle

On Android **each user interface screen is represented by an Activity class**. Each *activity* has its own life cycle. *An app* is one or more activities plus a Linux process to contain them.

**The Android Activity lifecycle** is the framework we must work within to make any type of Android app.

On your standard Linux or Windows desktop, you can have many applications running and visible at once in different windows. One of the windows has keyboard focus, but otherwise all the programs are equal. You can easily switch between them, but it's your responsibility as the user to move the windows around so you can see what you're doing and close programs you don’t need.

On Android, there is **one** foreground application, which typically takes over the whole display except for the status bar. When the user turns on their device, the first application they see is the Home application. When the user runs an application, Android starts it and brings it to the foreground. From that application, the user might invoke another application, or another screen in the same application, and then another and another. All these programs and screens are recorded on the application stack by the system's Activity Manager. At any time, the user can press the Back button to return to the previous screen on the stack. From the user's point of view, it works a lot like the history in a web browser. Pressing Back returns them to the previous "page".

What's important to note here, is that each activity of an Android program can be in one of several states (Started, Paused, Stopped etc) You, the developer, do not have control over what state your program is in. That's all managed by the system. However, you do get notified when the state is about to change through the **`onXX()`** method calls.

What this means **in practice** is; there is a class called **`Activity`** that we must derive from and is an entry point to our app. In addition, we need to be aware that this class has some methods we can override. These methods control the lifecycle of our app.

When an app is started by the user, our Activity-object is created and a number of the methods that we can override are called in sequence.

When the Activity object is created, three methods are called in sequence; **`onCreate()`**, **`onStart()`**, and **`onResume()`**. At this point the app running. In addition, when the user quits an app or the app is interrupted, perhaps by a phone call, or a device rotation, the **`onPause()`** method is called. The user may decide, perhaps after completing their phone call, to return to the app. If this happens, the **onResume** method is called, following which the app is running again.

Should the user not return to the app or the Android system decides that it wants the system resources for something else, two further methods are called to clean up. First **`onStop()`**, and then **`onDestroy()`**. The app is now destroyed and any attempt to return to the game again will result in the Activity lifecycle starting from the beginning.

Visually, it looks like this:

![activity_lifecycle.png](img/activity_lifecycle.png)

All we have to do as game programmers is be aware of this lifecycle and observe a few rules of good housekeeping.

- [Managing the activity lifecycle](https://developer.android.com/guide/components/activities/intro-activities.html#mtal)
- [The Activity Lifecycle](https://developer.android.com/guide/components/activities/activity-lifecycle.html)

Here's a quick overview of the callback methods we can override in our Activity-classes, but please refer to the links above for more details!

- **`onCreate(Bundle)`**: This is called when the activity first starts up. You can use it to perform one-time initialization such as creating the user interface. onCreate() takes one parameter that is either null or some state information previously saved by the onSaveInstanceState() method.
- **`onStart()`**: This indicates the activity is about to be displayed to the user.
- **`onResume()`**: This is called when your activity can start interacting with the user. This is a good place to start animations and music.
- **`onPause()`**: This runs when the activity is about to go into the background, usually because another activity has been launched in front of it. This is where you should save your program's persistent state, like player progress and current position.
- **`onStop()`**: This is called when your activity is no longer visible to the user and it won't be needed for a while. If memory is tight, onStop() may never be called (the system may simply terminate your process).
- **`onRestart()`**: If this method is called, it indicates your activity is being re-displayed to the user from a stopped state.
- **`onDestroy()`**: This is called right before your activity is destroyed. This is where you release all resources that you have allocated. If memory is tight, onDestroy() may never be called (the system may simply terminate your process).
- **`onSaveInstanceState(Bundle)`**: Android will call this method to allow the activity to save per-instance state, such as a cursor position within a text field. Usually you won’t need to override it because the default implementation saves the state for all your user interface controls automatically.
- **`onRestoreInstanceState(Bundle)`**: This is called when the activity is being reinitialized from a state previously saved by the onSaveInstanceState() method. The default implementation restores the state of your user interface.

The Activity lifecycle is especially important because whenever an activity leaves the screen, the activity can be destroyed. When an activity is destroyed and the user returns to the activity, the activity will be re-created and the lifecycle methods will be called again. Activities are also re-created whenever the orientation changes (i.e the screen is rotated). The destruction of your activity can not reasonably be avoided so we have to design our application to handle it correctly. In some cases, the **onPause() method may be the last method called in your activity**, so that’s where you should save any data you want to keep around for next time!

Read more about [saving and restoring activity state](https://developer.android.com/guide/components/activities/activity-lifecycle.html#saras), and [handling configuration changes](https://github.com/codepath/android_guides/wiki/Handling-Configuration-Changes).

Fragments (introduced with Android 3.0 (Honeycomb)) have a similar life cycle, but independent from the Activity that hosts them. We won't cover fragments in this course.

### Calling the super class

When overriding any of the lifecycle callbacks, you need to call the superclass implementation. The rule of thumb is that during initialization, you should always call the superclass first:

```kotlin
override fun onCreate(savedInstanceState: Bundle){
      super.onCreate(saveInstanceState)
      // do our own work after the parent
     setContentView(R.layout.main);
}
```

During de-initialization, you should do the work first before calling the super class:

```kotlin
override fun onDestroy(){
            // do work first, before the parent is called
            LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
            super.onDestroy();
}

```

See [this Stack Overflow article for more context](http://stackoverflow.com/questions/16925579/android-implementation-of-lifecycle-methods-can-call-the-superclass-implementati).

### Process != Application

To re-iterate: each user interface screen is represented by an Activity class. Each activity has its own life cycle. An app is one or more activities plus a Linux process to contain them.

Thus: all Activities in an app share the same process and VM. Each app has an activity stack. Every time we start a new activity, it gets pushed onto that stack. When we close the new activity, the last activity that got pushed onto the stack will get popped and resumed, becoming the new active activity on the screen. **This has some important implications.**

Since all of the activities of the application (those on the stack that are paused and the one that is active) share the same VM they also share the same memory heap. **If you have static fields in your activities**, they will get memory on the heap as soon as they are started. Being static fields, **they will survive the destruction of the activity and the subsequent garbage collection of the activity instance**. This can lead to some bad memory leaks if you carelessly use static fields.

Also notice that, in Android, an app can be "alive" even if its *process* has been killed. Put another way, the *activity* life cycle is not tied to the *process* life cycle. Processes are just disposable containers for activities.

### Kristin Marsicano on the Activity Lifecycle

### **Take-aways:**

Here are the big lessons we should take away from this:

1. Before our activity enters the running state, the onResume() method is always called, whether or not we resume from a stopped state or from a paused state. We can thus safely ignore the onRestart() and onStart() methods. We don’t care whether we resumed from a stopped state or a paused state. For our games, we only need to know that we are now actually running, and the onResume() method signals that to us.
2. The activity can be destroyed silently after onPause(). We should never assume that onStop() or onDestroy() get called. We also know that onPause() will always be called before onStop(). We can therefore safely ignore the onStop() and onDestroy() methods and just override onPause(). In this method, we have to make sure that all the states we want to persist, like high scores and level progress, get written to external storage. After onPause(), all bets are off, and we won’t know whether our activity will ever get the chance to run again.
3. We know that onDestroy() might never be called if the system decides to kill the activity after onPause() or onStop(). However, sometimes we’d like to know whether the activity is actually going to be killed. So how do we do that if onDestroy() is not going to get called? The Activity class has a method called [**isFinishing**](https://developer.android.com/reference/android/app/Activity.html#isFinishing())**()** that we can call at any time to check whether our activity is going to get killed. We are at least guaranteed that the onPause() method is called before the activity is killed. All we need to do is call this [isFinishing()](https://developer.android.com/reference/android/app/Activity.html#isFinishing()) method inside the onPause() method to decide whether the activity is going to die after the onPause() call.

This makes life a lot easier! We only override the onCreate(), onResume(), onPause() and onDestroy() methods.

- In onCreate(), we set up our window and the UI component to which we render and from which we receive input.
- In onResume(), we (re)start our main thread (executing the core loop)
- In onPause(), we simply pause our main loop thread, and if Activity.**isFinishing()** returns true, we also save to disk any state we want to persist.
- In onDestroy() we make sure to clear out any static members, so as to not break garbage collection of our Activity.

Many developers struggle with the activity life cycle, but if we follow these simple rules, our game will be capable of handling pausing, resuming, and cleaning up.
