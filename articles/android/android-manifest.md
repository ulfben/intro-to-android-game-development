# AndroidManifest.xml

[The three core concepts](https://developer.android.com/guide/components/fundamentals.html) of any Android application are the [components](https://developer.android.com/guide/components/fundamentals.html#Components), the [manifest](https://developer.android.com/guide/components/fundamentals.html#Manifest), and the [resources](https://developer.android.com/guide/components/fundamentals.html#Resources). Every Android application uses all of these, so you need to understand them. Android Studio will help you setting up the basics, but it's important to know how they relate to each-other and how to customize each component when needed.

### The ApplicationManifest.xml

The manifest is the core of any Android application - it is an XML file where you define each component and declare everything else about your application, such as:

- any user permissions the app requires, such as Internet access or read-access to the user's contacts.
- the minimum API level required by the app
- hardware and software features used or required by the app, such as a camera, bluetooth services, or a multitouch screen.

Fortunately, the lint tool in the Android SDK provides inspections for the manifest file, so your IDE will let you know about areas in the file that need to be fixed. In this section, I provide some tips that you can use to optimize your application and that will be useful when you start doing more advanced development.

### The Manifest Element

The top-level element in the `AndroidManifest.xml` file is named "manifest". This is where the package name, the unique identifier for your application, is defined. You can also define the Linux user ID and name that your application will be running under, the version information about your application, and where the APK file should be installed.

The following example shows the `manifest` tag with all the possible attributes set. The first attribute, `package`, defines the unique identifier for you application in the Android system, the name of the application process, and the name of the default task affinity for `Activities`. Be sure to choose the `package` name well because it cannot be changed after the application is released.

`<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
 package="com.ulfben.spaceshooter"
 android:sharedUserId="com.ulfben.userid"
 android:sharedUserLabel="@string/userLabel"
 android:installLocation="auto"
 android:versionCode="1"
 android:versionName="1.0">
</manifest>`

When deciding on the package name, it's best to use the domain name of the company or organization that publishes the application and append a shortened, lowercase version of the name the application will have on Google Play. If you're working as a consultant or a freelance developer, be sure to use a name based on your customer's domain name, and not your own.

The `android:sharedUserId` and `android:sharedUserLabel` are the Linux user ID and name that your application will run on. By default, these are assigned by the system, but if you set them to the same value for all the applications you publish using the certificate, you can access the same data and even share the process of these applications. If you're building a suite of applications or if you have a free and a paid version, this can be very helpful.

*In regard to free and paid versions of your game, when people try your free version and decide to purchase the paid version, they don't want to lose all the progress they achieved before the purchase. To solve this issue, make sure that both your versions share the same user ID and simply synchronize the data from the free to the paid version on startup.*

When multiple applications share the same process, you can minimize the total amount of RAM your applications use. However, all the applications that share the same process will also crash if one of the applications experiences a runtime error.

You can use the `android:installLocation` attribute to control where the application is installed. You can install it either on the device's internal storage (the data partition) or the external storage (for instance, the SD card). Note: You control only the location of the APK file through this attribute. The application data is still stored safely on the internal storage. [Some applications should never be installed on external storage](https://developer.android.com/guide/topics/data/install-location.html#ShouldNot)!

The version information is important when you publish your application on Google Play. `android:versionCode` is the value that is read by the Google Play Store, whereas `android:versionName` is what is presented to the user. My recommendation is to use a version code that makes it easy for you. The simplest solution is to start at 1 and simply increment it with 1 with every new version. You can set up your build script on your continuous integration system to increment this for each nightly build (highly recommended!), or you can increase it manually before you commit new code to your repository. Either way, increment the value before trying to publish a new version to Google Play.

### Google Play Filters and Permissions

The next part of your manifest should contain the details about how it is made visible in Google Play and the features in the platform you're using. Here, you also declare the permissions you use as well as the new permissions that your application requires when providing interfaces for other applications.

Always remember to declare the permissions you need, or you'll get errors when your application tries to access a restricted API. If your application will provide an interface (through a `Service`, content provider, or custom `BroadcastIntent`), be sure to define your own permissions in the manifest.

One of the most important parts of your `AndroidManifest.xml` file, but which is also often forgotten, is [the uses-features element](https://developer.android.com/guide/topics/manifest/uses-feature-element.html). This is what Google Play uses when it filters which applications will be visible on each device. For example, if your application needs the capability to send SMS, you probably want to exclude the devices that lack support for this (Wi-Fi–only tablets), and add an element saying that you need telephony support.

Also, with new types of Android devices appearing, some features we've come to expect on an Android device aren't always there. For instance, although most Android devices have a touch screen, you won't find one on a device that runs on TV. If your application requires a touch screen and cannot work via a mouse pointer, be sure to declare this in your manifest. The following example shows how to specify that an application **requires** touchscreen, and optionally will make use of sensors, speakers, bluetooth and gamepads if they are available (and the user gives us permission):

`<uses-feature android:name="android.hardware.sensor.accelerometer" android:required="false" />
<uses-feature android:name="android.sensor.magnetic_field" android:required="false" />
<uses-feature android:name="android.hardware.audio.output" android:required="false" />
<uses-feature android:name="android.hardware.bluetooth" android:required="false" />
<uses-feature android:name="android.hardware.gamepad" android:required="false" />
<uses-feature android:name="android.hardware.touchscreen" android:required="true" />`

Here's [a reference of all standard features](https://developer.android.com/guide/topics/manifest/uses-feature-element.html#features-reference) available to use on Android.

### SDK Versioning

Another important function of the manifest is determining the API levels your application supports. You can define minimum, target and maximum levels: Minimum defines the lowest Android version you support, whereas maximum defines the highest. My recommendation is to avoid the `android:maxSdkVersion` attribute if possible.

The `targetSdkVersion` value tells Android which API level your app was designed to run on, and to not enable any compatibility behaviors with the target version. `targetSdkVersion` will almost always be the latest Android release. You might keep it at a lower SDK until you have had time to test your app on any new releases. In other words, this option exists to make sure that newer versions of Android doesn't change the look-and-feel of your app, until you have tested and increased the `targetSdkVersion`.

`<uses-sdk android:minSdkVersion="23" android:targetSdkVersion="27"/>`

I recommend that you always specify `android:minSdkVersion` and `android:targetSdkVersion`, as shown in the preceding example. Unless you specify `android:minSdkVersion`, it will default to Android version 1, which you probably want to avoid. By specifying `android:targetSdkVersion`, you avoid breaking on new releases.

[The documentation on uses-sdk has more details on API levels and which Android version they represent.](https://developer.android.com/guide/topics/manifest/uses-sdk-element.html)

---

### The `Application` Element

We don't often need a custom `Application` class, but if you wanted to you could register a custom class by by setting the `android:name` attribute of [the application element](https://developer.android.com/guide/topics/manifest/application-element.html). There are a few "advanced" attributes that can be useful; enabling a larger heap, setting a shared process ID etc. But for our purposes the most useful attributes are the informational ones, as shown here:

`<application
 android:label="@string/app_name"
 android:description="@string/app_description"
 android:icon="@drawable/app_icon"
 android:theme="@style/AppTheme">

 <!-- activities, services, receivers and providers go here. -->
</application>`

Because users may have hundreds of different applications installed, it helps if you provide as much information about your application as possible to the system. I recommend that you set both the `android:label` and the `android:description` attributes to values that are localized (that is, with translations in different languages). The description attribute should also contain detailed text about what your application does so that when the user looks at your app in the settings, she knows what the app does.

The `android:theme` attribute can be set either for the entire application (in the applications element) or on individual `Activities`.

### Other Component Elements

Each of the standard components (`Activity`, `Service`, `BroadcastReceiver`, and `ContentProvider`) has its own elements in the manifest. The default attributes created by Android Studio are usually good enough for most situations and we won't use most of these components in the course anyway. When you get to the point that you are adding these components to your app, take a peek at the google documentation for the manifest-file for all the details!
