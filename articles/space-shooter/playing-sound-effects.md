# Playing Sound Effects

The difference between streaming music and playing back sound effects is that music is streamed from the filesystem in chunks, while sound effects are stored entirely in memory and usually last no longer than a few seconds. Android provides us with a class called [SoundPool](https://developer.android.com/reference/android/media/SoundPool) that makes playing back sound effects really easy.

To handle audio playback in our games we can create a class called Jukebox. This class will be instantiated only once throughout the application code and it will be done in the Game constructor:

```kotlin
class Game(context: Context) : SurfaceView(context), Runnable, SurfaceHolder.Callback {
    [...]
    private val jukebox = Jukebox(context.assets)

    init{
        (context as Activity).volumeControlStream = AudioManager.STREAM_MUSIC;
        [...]
    }
```

### **Setting the Volume Controls**

When a player presses their physical volume key (while our game is running) we don't want to adjust the ring tone volume - we want to control the volume of sound in our game. There are seven stream types on Android, one for each sound type; **music**, **alarms**, **notifications**, the incoming call **ringer**, **system sounds**, **in-call volume**, and **DTMF** tones. We call [setVolumeControlStream on our Context to set the volume control stream of the app](https://developer.android.com/guide/topics/media-apps/volume-and-earphones) to be music:

```kotlin
context.setVolumeControlStream(AudioManager.STREAM_MUSIC);
```

After this call, the volume buttons will control the music stream, to which we’ll later output our sound effects and music. We need to call this method only once in our activity life cycle. The Activity.**onCreate**() method is the best place to do this (which, of course, is where the Game constructor runs).

- [Read more: honor the volume controls](https://developer.android.com/guide/topics/media-apps/volume-and-earphones.html)

### **Where to put sound resources**

Once you have some sound files you need a place to put them inside our project. We *could* store the sounds as raw resources (under `res/raw`) but it is more handy to have them inside the assets folder, where we can have a hierarchical folder structure, and where there is no restriction on the file naming.

We have to manually create the **assets** folder under the `src/main` directory of the project. Inside the assets folder we will create another folder called `sfx` for all our sound effect files.

![assets_folder.PNG](img/assets_folder.PNG)

### The Jukebox class

Later on in the course our Jukebox will support both sound effects (via the SoundPool) and background music (via the MediaPlayer), but let's build it one step at a time and start with the SoundPool. SoundPool is a utility designed to play multiple short sound files with low latency playback. It does pre-loading of the files and it allows us to play several of them at the same time. The initial constructor for Jukebox will look like this:

```kotlin
class Jukebox(assetManager: AssetManager) {
    private val TAG = "Jukebox"
    private val assetManager = assetManager
    private val soundPool: SoundPool
    init {
        val attr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setAudioAttributes(attr)
            .setMaxStreams(MAX_STREAMS)
            .build()
        Log.d(TAG, "soundpool created!")
        //TODO: load some sounds!
        //eg: SFX.crash = loadSound("crash.wav")
    }
```

The relevant parameters of the AudioAttributes and SoundPool builder are;

- **Max streams:** Maximum number of simultaneous streams to be played. SoundPool tracks the number of active streams. If the maximum number of streams is exceeded, SoundPool will automatically stop a previously playing one, based first on priority and then by age within that priority.
- **Stream type:** the audio stream type as described in AudioManager. We care about [SONIFICATION](https://developer.android.com/reference/android/media/AudioAttributes.html#CONTENT_TYPE_SONIFICATION) (for sound effects), and [CONTENT_TYPE_MUSIC](https://developer.android.com/reference/android/media/AudioAttributes.html#CONTENT_TYPE_MUSIC) for the background music.

### Loading sound effects:

SoundPool has several methods for loading files, depending on where they are located. Since our sound files are in assets, we need to use the one that receives an [AssetFileDescriptor](https://developer.android.com/reference/android/content/res/AssetFileDescriptor.html). First we use the AssetManager-class to create the AssetFileDescriptor for us. We can then ask the SoundPool to load this filedescriptor, and the pool will return a sound ID for us to use when we want to play the sound later.

Note: the SoundPool::load method also receives a second parameter, for "priority". The official documentation says that this currently has no effect and we should use 1 for future compatibility, so we do.

```kotlin
private fun loadSound(fileName: String): Int{
    try {
        val descriptor: AssetFileDescriptor = assetManager.openFd(fileName)
        return soundPool.load(descriptor, 1)
    }catch(e: IOException){
        Log.d(TAG, "Unable to load $fileName! Check the filename, and make sure it's in the assets-folder.")
    }
    return 0
}
```

We return an sound ID, or 0 if loading failed. We need to keep track of these sound IDs somehow. For the next game we'll make a dynamic lookup, but for now, let's just create a singleton object to hold these IDs. Put this object in the same file as the Jukebox, but outside of the class:

`object SFX{`
 `var crash = 0`
`}`

This object will be available in only a single instance. Whenever some bit of code want to play a sound effect it will look like this1:

```kotlin
if(isColliding(enemy, player)){
    jukebox.play(SFX.crash)
[...]
```

Pretty readable, no?

Well, for this to work we need a play-method! Let's get to it:

```kotlin
fun play(soundID: Int) {
    val leftVolume = 1f
    val rightVolume = 1f
    val priority = 0
    val loop = 0
    val playbackRate = 1.0f
    if (soundID > 0) {
        soundPool.play(soundID, leftVolume, rightVolume, priority, loop, playbackRate)
    }
}
```

The parameters for the play method of SoundPool are:

- **Left volume:** Self-explanatory. A float value between 0.0 and 1.0.
- **Right volume:** Also self-explanatory. A float value between 0.0 and 1.0.
- **Priority:** 0 means lowest priority; all our sounds will have the same priority. It is used to select the sound to stop when the maximum number of streams is reached.
- **Loop:** A loop value of -1 means loop forever, a value of 0 means don't loop, and other values indicate the number of repeats. We don't want to loop our sounds, so we pass 0.
- **Rate:** A value of 1.0 means play back at the original frequency. A value of 2.0 means play back twice as fast, and a value of 0.5 means playback at half speed. The range is from 0.5 to 2.0.

The play method will return a stream ID that we could use to pause or resume this sound. Since we are using very short sounds that do not loop and are not interrupted, we can ignore this. Note that calling play may cause another sound to stop playing if the maximum number of active streams is exceeded. You need to adjust the value of MAX_STREAMS to match the need of your game.

**1Note:** in a proper engine you would avoid invoking "play" when an event happens. You might run into situations where the player is colliding with dozens of objects very quickly, and the game will sound incredibly broken if you play the same effect dozens of times in quick succession. A better design is to schedule the sound effect to play at the end of the current frame. That way you can filter out duplicate events and play only one of the crashes! Scheduling does not need to be difficult either - just keep an ArrayList of sound IDs. After updating the game state, remove all redundant IDs from the list and play the remaining ones. Empty the ArrayList and then render.

## DISABLING SYSTEM SOUNDS

Android has default sounds for button clicks. If you want to use your own sounds for the click action, you also have to disable the system sounds. This is something that we will want almost every time. Luckily it is very easy to do. We just have to modify the application style we have already defined in `res/themes.xml` and [tell it that we want to disable sound effects](http://pastebin.com/XivQ690X):

```xml
<resources>
    <style name="Theme.SpaceShooterSample" parent="Theme.MaterialComponents.DayNight.NoActionBar">
        <item name="android:soundEffectsEnabled">false</item>
    </style>
</resources>
```

## Complete Jukebox.kt (version 1.0, for sound effects)

```kotlin
package com.ulfbenjaminsson.spaceshooter

import android.content.res.AssetFileDescriptor
import android.content.res.AssetManager
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import java.io.IOException
object SFX{
    var crash = 0
}
const val MAX_STREAMS = 3
class Jukebox(assetManager: AssetManager) {
    private val TAG = "Jukebox"
    private val assetManager = assetManager
    private val soundPool: SoundPool
    init {
        val attr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setAudioAttributes(attr)
            .setMaxStreams(MAX_STREAMS)
            .build()
        Log.d(TAG, "soundpool created!")
        SFX.crash = loadSound("crash.wav")
    }

    private fun loadSound(fileName: String): Int{
        try {
            val descriptor: AssetFileDescriptor = assetManager.openFd(fileName)
            return soundPool.load(descriptor, 1)
        }catch(e: IOException){
            Log.d(TAG, "Unable to load $fileName! Check the filename, and make sure it's in the assets-folder.")
        }
        return 0
    }

    fun play(soundID: Int) {
        val leftVolume = 1f
        val rightVolume = 1f
        val priority = 0
        val loop = 0
        val playbackRate = 1.0f
        if (soundID > 0) {
            soundPool.play(soundID, leftVolume, rightVolume, priority, loop, playbackRate)
        }
    }

    fun destroy() {
        soundPool.release()
        //the soundpool can no longer be used! you have to create a new soundpool.
    }
}
```
