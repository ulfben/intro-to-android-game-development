# The App Components

[The three core concepts](https://developer.android.com/guide/components/fundamentals.html) of any Android application are the [components](https://developer.android.com/guide/components/fundamentals.html#Components), the [manifest](https://developer.android.com/guide/components/fundamentals.html#Manifest), and the [resources](https://developer.android.com/guide/components/fundamentals.html#Resources). Every Android application uses all of these, so you need to be at least acquianted with each of them: how they relate to each-other and how to customize each component when needed. This articles is intended to provide a superficial overview to help establish the terminology. Most of these component are not necessary for the type of small game we build in this course.

### App Components

When you write an Android application, you usually start by defining a main `Activity`. In fact Android Studio will ask you for the name and create the main `Activity` for you. For most normal apps you then continue by setting up `Services`, `BroadcastReceivers`, and `ContentProviders` and then tie them all together using the `Intents`. The common name for these parts is [app components](https://developer.android.com/guide/components/fundamentals.html#Components).

`Activities` are responsible for the user interface, `Services` implement operations running in the background, `BroadcastReceivers` listen for system events, and `ContentProviders` store application data.

They all come with a base class that you extend and a section in the application manifest XML file that exposes them to the Android system. There is also a fifth type of component with the name `Application` that, though rarely utilized, is useful in some situations.

### The `Activity` Component

User interfaces for an Android application are managed by extensions of the [`Activity`](https://developer.android.com/reference/android/app/Activity.html) class. Your application can have several `Activities` for different functions, but only one `Activity` can be displayed at any given time. As with all other components, a number of lifecycle callbacks will notify you of the current state.

The general guide regarding `Activities` is that they handle only UI-related operations. Although you can use AsyncTask or Handler to execute things off the main thread, the recommended practice is to always delegate long-running operations to a `Service` and execute them on a separate thread there. We do this because the state of an `Activity` is very much controlled by the user, and it becomes a bit complicated if you need to cancel a running operation because the user happens to press the Home button. Instead, let a `Service` handle these operations and focus on the user interface in your `Activities`.

### The `Service` Component

The second most-common component is the [`Service`](https://developer.android.com/guide/components/services.html). A service is a task that runs in the background without the user's direct interaction, similar to a Unix daemon. Basically, anything that doesn't involve normal user-interface operations goes into a `Service`. Remember that all components by default run on the same main thread, so you still have to make sure that your potentially long-running operations are executed on a separate thread using either a Handler or an AsyncTask. You want to move these operations to a `Service`, and not simply keep them in a background thread inside your `Activity`, because you want to complete the operation even if the user presses the Back or Home button during the `Activity`. By allowing a `Service` to control long-running operations, you can more easily keep track of the state of these operations.

I recommend that each task have a dedicated `Service`. You can use one `Service` for storing data and another one for communicating with an online web `Service`. For example, if you're building a music player, create one `Service` for the playback and another `Service` for tasks that aren't related to music. You want different `Services` for different operations so that `Services` can be started and restarted differently; it's easier to have multiple `Services` than to try to build one `Service` that handles everything.

---

**Tip:** If your app targets Android 5.0 (API level 21) or later, use the [JobScheduler](https://developer.android.com/reference/android/app/job/JobScheduler.html) class to schedule actions. JobScheduler has the advantage of conserving battery by optimally scheduling jobs to reduce power consumption, and by working with the [Doze API](https://developer.android.com/training/monitoring-device-state/doze-standby.html). For more information about using this class, see [the JobScheduler reference](https://developer.android.com/reference/android/app/job/JobScheduler.html) documentation.

---

### The `BroadcastReceiver` Component

[`BroadcastReceivers`](https://developer.android.com/guide/components/broadcasts.html) are special components because they are stateless, which means that the `BroadcastReceiver` object is valid only during the `onReceive()` call. Therefore, you can't keep a reference to the `BroadcastReceiver` instance that's declared in the manifest anywhere in your code. Also, you can't add the instance as a listener or callback to an asynchronous operation. Basically, the only thing you can and should do in the `onReceive()` method of a `BroadcastReceiver` is to delegate the call to another component, either through the `Context.startActivity()` or the `Context.startService()` method.

This limitation makes `BroadcastReceivers` useful for one thing only: listening to system events. Many `BroadcastIntents` are defined in the Android SDK, and they're spread out in different classes in the API. All you can do is check the part of the API you're interested in to see if a `BroadcastIntent` is there that provides what you're looking for.

![auto-complete-manifest.png](img/auto-complete-manifest.png)

The `BroadcastReceiver` component is also a bit special because it can be programmatically declared inside a `Service` or an `Activity`. These instances are manually registered and unregistered from the system in your code. Always unregister a programmatically defined `BroadcastReceiver` or you will leak a reference and waste memory.

Some `BroadcastIntents` don't allow you to register them through the manifest. Thus, a programmatically defined `BroadcastReceiver` is sometimes the only way you can listen for a certain broadcast. For instance, the broadcast defined by `Intent.ACTION_BATTERY_CHANGED` can be received only from a `BroadcastReceiver` registered with `Context.registerReceiver()`.

### The `ContentProvider` Component

A content provider is a set of data wrapped up in a custom API to read and write it. This is the best way to share global data between applications. For example, Google provides a content provider for contacts. All the information there — names, addresses, phone numbers, and so forth — can be shared by any application that wants to use it. As with Fragments, Content Providers are not not super useful to us as beginning game developers, unless you're making some data-heavy game or building persistent game worlds, multiplayer lobbies and the like.

You don't need to define a [`ContentProvider`](https://developer.android.com/guide/topics/providers/content-provider-basics.html) in order to store data for your Android application. In many cases, a simple key/value storage using SharedPreferences is sufficient, and you can store data in an SQLite database using the SQLite API directly from your `Services` and `Activities`. Storing files inside your application's data folder is another way of persisting application data.

However, if the application data you're going to store is suitable for SQL, it's usually easier to implement a `ContentProvider` even if you won't be sharing the data with other applications. Doing so becomes especially useful when you want to display the application data using an `AdapterView` (like a list or a grid) because the Loader API provides readymade implementations for loading data from a `ContentProvider`.

### The `Application` Component

There is as I said an additional *fifth* component, simply called [`Application`](https://developer.android.com/reference/android/app/Application.html), that is rarely used but can come in handy sometimes. You can consider the `Application` component as a top-level component that's created before `Activities`, `Services`, and `BroadcastReceivers`.

Your Android app will always have an `Application` component, and unless you define one, a default one will be created for you. You can always retrieve a reference to the `Application` component through the method `Context.getApplication()`. Because all Android apps will have one and only one instance of this component, you can use it to share variables and communicate across the other components within your app. Although sharing a global state can be solved using a singleton class as well, using the `Application` component has the advantage that it also implements application lifecycle callbacks.

The manifest file (`AndroidManifest.xml`) will always have an application element. In order for Android to recognize that your custom `Application` component is to be used, instead of the default, you need to declare the custom `Application` component in the `android:name` attribute (see the bold text in the following example):
 `<application android:label="@string/app_name"
 android:description="@string/app_description"
 android:icon="@mipmap/ic_launcher"
 android:theme="@style/AppTheme"
 android:name=".MyApplication"

 <!—- All other components are declared here
 eg. activities, services, receivers and providers. -->
</application>`

## Not actually components, but definetly core building blocks:

### Intents

[`Intents`](https://developer.android.com/reference/android/content/Intent.html) might not be a component, but it is highly relevant to them all. An intent is a mechanism for describing a specific action, such as "pick a photo", "phone Adam" or "scan for Bluetooth devices". For example, there is an intent for "send an email". If your application needs to send mail, you can invoke that intent. Or if you're writing a new email application, you can register an activity to handle that intent and replace the standard mail program. The next time somebody tries to send an email, they'll get the option to use your program instead of the standard one.

All components in Android are accessed using `Intents`. So, an `Intent` is an abstract description of an operation that you want to perform. `Intents` are either sent to an `Activity`, a `Service`, or a `BroadcastReceiver`. Once sent, Android's `Intent` resolution kicks in to decide where the `Intent` should be delivered. The details of the intent resolution is unimportant to us, as the only intents we use will be application internal. For the full details on `Intents`, [do check out the Android documentation](https://developer.android.com/reference/android/content/Intent.html)!

### [The View System](https://developer.android.com/guide/topics/ui/overview.html)

A **View** is an object that draws something on the screen that the user can interact with, combined with the **ViewGroup** it is the core of [how we build user interfaces](https://developer.android.com/guide/topics/ui/overview.html) and even render our games to screen!

[The View class](https://developer.android.com/reference/android/view/View.html) represents the basic building block for user interface components. A View occupies a rectangular area on the screen and is responsible for drawing and event handling. View is the base class for *widgets*, which are used to create interactive UI components (buttons, text fields, etc.). The **ViewGroup** subclass is the base class for *layouts*, which are invisible containers that hold other Views (or other ViewGroups) and define their layout properties.

For our games we will be using [SurfaceView](https://developer.android.com/reference/android/view/SurfaceView.html) and GLSurfaceView to provide us with the canvas (read: framebuffer) what we need to draw on.

- [Canvas and Drawables](https://developer.android.com/guide/topics/graphics/2d-graphics.html)
