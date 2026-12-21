# Debugging

If you have been programming for any length of time, you know that some (most?) of the time, things don't go the way you expect. What do you do then? Luckily, the same techniques you use to diagnose problems on other platforms can be applied to Android. These include printing messages to the log (LogCat), stepping through your programming in the debugger and (preventative) running static analysis of your code (Lint).

### Debugging with Log Messages

The Log class provides several static methods to print messages of various severity levels to the Android system log:

- **Log.e()**: Errors
- **Log.w()**: Warnings
- **Log.i()**: Information
- **Log.d()**: Debugging
- **Log.v()**: Verbose
- **Log.wtf()**: What a Terrible Failure

Users will never see this log, but as a developer you can view it in a couple ways. In Android Studio open the LogCat view by selecting View > Tool Windows > Android Monitor, and you'll see a LogCat-tab in the window that opens up.

Simply add lines to the program such as:

`Log.d("MyApplicationTag", "Got to point A");`

And next time you run the program they'll show up in the log. The view can be filtered by severity or by the tag you specified on the method call.

I can't stress enough how useful the Android log will be during development. Always make sure you to keep an eye on the log-output when something breaks.

### Debugging with the Debugger

The ultimate way to diagnose a problem with your app is the debugger in Android Studio. To start the debugger, select Run -> Debug (Shift+F9) instead of Run -> Run.

When running under the debugger, the app will stop whenever an exception occurs or it reaches a breakpoint. A breakpoint is like a stop sign that you put in your code. In the Java editor, click the gutter to the left of the line where you want to stop. A red icon appears, and the next time the program gets to that line it will pause execution.

![breakpoint.png](img/breakpoint.png)

Once stopped, a debug window will appear at the bottom of the screen. It displays your current location and the values of all your variables.

![debugger.png](img/debugger.png)

From there you can examine variables and class members, see the sequence of calls that got you to this point (the stack trace), continue until the next breakpoint, or single step through the program one line at a time.

### Exceptions and Stack Traces

When an app crashes it will dump you back to Android Studio with a ton of angry error messages in the output window. If you scroll up and down in LogCat you should eventually find an expanse of red text. This is a standard AndroidRuntime exception report. If you are unable to see this exception in LogCat, you may need to tweak LogCat’s filters. Select the No Filters option in the filter dropdown. You can also adjust the Log Level to Error, which will show only the most severe log messages.

![stacktrace.png](img/stacktrace.png)

The report tells you the top-level exception and its stack trace, then the exception that caused that exception and its stack trace, and so on and so forth until it finds an exception with no cause. In most of the code you will write, that last exception with no cause is the interesting one. Here the exception without a cause is a java.lang.IllegalArgumentException. The line just below this exception is the first line in its stack trace. This line tells you the class and method where the exception occurred as well as what file and line number the exception occurred on. Click the blue link, and Android Studio will take you to that line in your source code.

Here's the above stack trace as text:

`/com.ulfben.sample E/AndroidRuntime: FATAL EXCEPTION: Thread-153
 Process: com.ulfben.sample, PID: 3026
 java.lang.IllegalArgumentException
 at com.ulfben.sample.EnemyShip.setX(EnemyShip.java:70)
 at com.ulfben.sample.GameView.checkCollisions(GameView.java:123)
 at com.ulfben.sample.GameView.update(GameView.java:96)
 at com.ulfben.sample.GameView.run(GameView.java:81)
 at java.lang.Thread.run(Thread.java:818)`

As you can see the exception occurred in the call to **setX()** of the EnemyShip-class. The call was made from **checkCollisions()**, which was called from **update()** which was called from **run()**. An IllegalArgumentException, of course, tells us that we passed some bad data at the site of the call, so we would probably want to a) go to setX and check what parameters it expects and b) go to checkCollisions and find out what parameters we are trying to pass in to setX.

In general when you encounter runtime exceptions, remember to look for the last exception in LogCat and the first line in its stack trace that refers to code that you have written. That is where the problem occurs, and it is the best place to start looking for answers.

If a crash occurs while a device is not plugged in, all is not lost. The device will store the latest lines written to the log. The length and expiration of the stored log depends on the device, but you can usually count on retrieving log results within 10 minutes. Just plug in the device and select your device in the Devices view. LogCat will fill itself with the stored log.

### Diagnosing misbehaviors

Problems with your apps will not always be crashes. In some cases, they will be misbehaviors. These bugs are trickier to solve - they're not throwing an exception, so fixing the bug is not a simple matter of making the exception go away. We can either throw in a few log-lines to output values throughout the code paths we suspect are broken, or we could launch the debugger and step through the execution flow - watching the entire state of the program as we go. There is also a sweet little middle ground that is sometimes useful (particularly when running the app away from the development environment) - logging stack traces!

`public void setX(int x) {
 Log.d(TAG, "Set enemy x position: " + x, new Exception());
 _x = x;
}`

The **Log.d(String, String, Throwable)** version of **Log.d** logs the entire stack trace just like with the AndroidRuntime exception you saw earlier. The stack trace will tell you where the call to setX() was made. The exception that you pass to Log.d(…) does not have to be a thrown exception that you caught. You can create a brand new Exception and pass it to the method without ever throwing it, and you will get a report of where the exception was created.

Logging out stack traces is a powerful tool, but it is also a verbose one. Leave a bunch of these hanging around, and soon LogCat will be an unmanageable mess. On the other hand, sometimes a stack trace showing what your code does is exactly what you need. If you are seeking help with a problem at [stackoverflow.com](http://stackoverflow.com/) or in the course forums, it often helps to include a stack trace. You can copy and paste lines directly from LogCat.

## ASSERT(), REQUIRE(), EXPECT()

I habitually put [assert()-statements](https://en.wikipedia.org/wiki/Assertion_(software_development)) in my code to check for programmer errors. When an assert() triggers it crashes the application immediately so the programmer error can be fixed. Problem is: assert() doesn't actually exist in the Android Java runtime (ART)! You can try it yourself - put assert(false) in your (Java) Game constructor and run it - nothing happens! Not in debug mode, not on the emulator nor on the physical device.

Kotlin **does** provide an [**assert()**](https://kotlinlang.org/api/latest/jvm/stdlib/kotlin/assert.html) in its standard library, but it doesn't make it easy to provide a helpful message. So I use two of my own utility functions to provide assertion with messaging: require() and expect().

`import android.util.Log
fun expect(condition: Boolean, tag: String) {
 expect(condition, tag, "Expectation was broken.")
}

fun expect(condition: Boolean, tag: String, message: String) {
 if (!condition) {
 Log.e(tag, message)
 }
}

fun require(condition: Boolean) {
 require(condition, "Assertion failed!")
}

fun require(condition: Boolean, message: String) {
 if (!condition) {
 throw AssertionError(message)
 }
}`

[(code on pastebin)](https://pastebin.com/0dsZAgKz)

**requires**() will throw an AssertionError and thus be functionally equivalent to the standard assert(). Your application will crash, and the debugger will give you a stack trace to show where the fault was.

**expects()** logs the error but won't crash the app. This is good for documenting non-critical expectations.
