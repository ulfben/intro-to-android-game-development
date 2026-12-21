# A Better Sound Engine

We have already built a basic Jukebox-class to handle sound effects in our games. Let's re-visit that implementation and improve it! Specifically, I want to introduce you to the MediaPlayer (for background music), the Android stream volume controls, using "GameEvents" to trigger specific sound effects, and a bit of life cycle management for our audio subsystems. I will start from the beginning, re-building our Jukebox from the ground up.

## Where to put your audio files

![where_to_put_assets.jpg](img/where_to_put_assets.jpg)

I usually separate background music and sound effects. For large-ish projects I further organize the directory tree by keeping assets for each level in their own subfolder. Inside the assets-folder, you are free to use the filesystem as you whish. Just make sure that you keep your file paths and names correct in your source code. :)

## JUKEBOX, REBUILT REBETTERED

To manage sounds and music, we are going to have a class called Jukebox. Create a new Kotlin file and let the Jukebox constructor take a reference to the Game-class as an argument. The Game reference will make it easy for the Jukebox to access the necessary contexts for our app:

```kotlin
class Jukebox(private val engine: Game) {
    private val tag = "Jukebox"

}
```

In the **Game-class** we will add a few convenient getters (for: `context`, `activity`, `assets and preferences`) and setters (`preferences`). These will help us avoid breaking [the Law of Demeter](https://wiki.c2.com/?LawOfDemeter=) and thus help improve the robustness of our code. We'll also add a bunch of constants for a few important default values:

```kotlin
const val PREFS = "com.ulfbenjaminsson.platformer_preferences"
const val SOUNDS_PREF_KEY = "sounds_pref_key"
const val MUSIC_PREF_KEY = "music_pref_key"
const val DEFAULT_MUSIC_VOLUME = 0.1f
const val DEFAULT_SFX_VOLUME = 0.8f
const val MAX_STREAMS = 5
lateinit var engine: Game
class Game(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), Runnable,
    SurfaceHolder.Callback {

    init{
        engine = this
        holder?.addCallback(this)
        holder?.setFixedSize(screenWidth(), screenHeight())
    }

    [...]
    private val jukebox = Jukebox(this);

    [...]
    fun getActivity() = context as MainActivity
    fun getAssets() = context.assets
    fun getPreferences() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun getPreferencesEditor() = getPreferences().edit()
    fun putBoolean(key: String, v: Boolean) = getPreferencesEditor().putBoolean(key, v).apply()
    fun getBoolean(key: String, fallback:Boolean) = getPreferences().getBoolean(key, fallback)
```

## GAMEEVENTS

As I mentioned, we are going to link sound effects to GameEvents, so we also need our game engine to define a few such GameEvents. For that we create an enum that contains the GameEvents we are interested in. You can add as many as you want!

```kotlin
enum class GameEvent {
    LevelStart, Jump, SpikesUpDown, CoinPickup, LevelGoal
}
```

You can put this declaration in the Jukebox.kt file, or in your Game.kt file - it doesn't matter as long as it's available within the package.

Any Entity can generate events, so let's create a new method in Game that they can submit their events to. The Game class decides how to deal with these events. One robust and performant option is to add them all to a list, and only play the *unique* events once per frame, at the end of your update. For now, we do the easiest thing - when a GameEvent arrives, we pass it straight to the Jukebox to be played:

```kotlin
fun onGameEvent(event: GameEvent, e: Entity? /*can be null!*/) {
    //TODO: really should schedule these by adding to an list, avoiding duplicates, and then start all unique sounds once per frame.
    jukebox.playEventSound(event);
}
```

Just remember that you could do a lot more - including running game logic! You could for example notify Entities whenever an interesting event is triggered.

Back to the business at hand. We have an (empty) Jukebox, the Game class can recieve GameEvents and pass them on. Now we need to trigger events as they happen. Here's an example from the Player:

```kotlin
override fun update(dt: Float) {
    val controls: InputManager = engine.getControls()
    val direction: Float = controls._horizontalFactor
    velX = direction * PLAYER_RUN_SPEED
    facing = getFacingDirection(direction)
    if (controls._isJumping && isOnGround) {
        velY = PLAYER_JUMP_FORCE
        isOnGround = false
        engine.onGameEvent(GameEvent.Jump, this)
    }
    super.update(dt) //parent will integrate our velocity and time with our position
}

override fun onCollision(that: Entity) {
    if(that is Coin) {
        engine.onGameEvent(GameEvent.CoinPickup, this)
        //the Game might count a score, play a sound effect, or render a graphical effect.
        //the Coin's onCollision should set isDead = true, so the entity will stop updating,
            // stop rendering, and can be removed at the end of the frame
    }
    super.onCollision(that)
}
```

Now that the events are triggered and they reach the Jukebox, we have to actually play the specific sound when the event arrives. For that we need to create and configure the SoundPool!

## SOUNDPOOL, REVISITED

We've already made use of SoundPool in our first iteration of the Jukebox-class. But let's take a second look and go through some details. SoundPool is a utility designed to play multiple short sound files with low latency playback. It does pre-loading of the files and it allows us to play several of them at the same time. The new Jukebox will support both sound effects (via the `SoundPool`) and background music (via the `MediaPlayer`), but let's build it one step at a time. The initial constructor for Jukebox will look like this:

```kotlin
class Jukebox(private val engine: Game) {
    private val tag = "Jukebox"
    private var soundEffects: SoundPool? = null
   private val soundsMap = mutableMapOf<GameEvent, Int>()
    private var soundEnabled: Boolean = true

    init {
        engine.getActivity().volumeControlStream = AudioManager.STREAM_MUSIC
        loadIfNeeded()
    }

    private fun loadIfNeeded() {
        if (soundEnabled) loadSounds()
    }
```

The first line in our init-section calls [`setVolumeControlStream(AudioManager.STREAM_MUSIC);`](https://developer.android.com/guide/topics/media-apps/volume-and-earphones.html)

There are seven stream types on Android, one for each sound type; music, alarms, notifications, the incoming call ringer, system sounds, in-call volume, and DTMF tones. When a player presses their physical volume key (while our game is running) we don't want to adjust the ring tone volume - we want to control the volume of music in our game. The call to setVolumeControlStream sets the volume control stream of the app to be music, and will ensure that the volume key modify the music volume instead of the default volume.

Since we will be playing sound, this small tweak is *very important* to allow the user to control the volume of sounds during the course of the game.

The second line simply calls a function to load sounds (and later, music) if they are needed. We put the loading into a separate function instead the constructor because you might want to let the player turn sound on and off during game play, and we can't re-use the SoundPool instance, it needs to be created from scratch each time. So:

```kotlin
private fun loadSounds() {
    unloadSounds() //ensure we release any previously loaded sounds, in case this method is called out-of-order.
    val attr = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    soundEffects = SoundPool.Builder()
        .setAudioAttributes(attr)
        .setMaxStreams(MAX_STREAMS)
        .build()

    loadEventSound(GameEvent.Jump, "sfx/jump.mp3") //not implemented yet
    // Load additional sound effects as needed
}

private fun unloadSounds() {
    soundEffects?.release()
    soundEffects = null
    soundsMap.clear()
}
```

The official documentation [tells us](https://developer.android.com/reference/android/media/SoundPool.html) to release the SoundPool and set it to null; then create a new one when loading a new set of sounds instead of unloading each of the sound effects. That is why a new SoundPool is created every time we call loadSounds instead of creating it in the constructor of Jukebox.

When we load a file into the SoundPool, it will return a sound ID, which we need to use to play the sound later. In our first implementation we simply declared some package-accessible variables to hold on to these IDs for us. For our improved version we will be a bit more dynamic, and use a map to associate each sound effect ID to a GameEvent:

```kotlin
private fun loadEventSound(event: GameEvent, fileName: String) {
    try {
        val afd = engine.getAssets().openFd(fileName)
        soundEffects?.load(afd, 1)?.let { soundId ->
            soundsMap[event] = soundId //associate the ID with the GameEvent for easy lookup later
        }
    } catch (e: IOException) {
        Log.e(tag, "Error loading sound: ${e.message}")
    }
}
```

SoundPool has several methods for loading files, depending on where they are located. Since our sound files are in assets, we need to use the one that receives an [AssetFileDescriptor](https://developer.android.com/reference/android/content/res/AssetFileDescriptor.html). The load method also receives the priority as a parameter. The official documentation says that this currently has no effect and we should use 1 for future compatibility, so we do.

Finally we store the sound ID into the map.

We can get an `IOException` if the file we are trying to open does not exist. It is important that we log this to be notified if we miss some sounds, to catch possible typos or broken builds.

At last we are ready to play a sound when a GameEvent arrives:

```kotlin
fun playEventSound(event: GameEvent) {
    if (!soundEnabled) return
    soundsMap[event]?.let { soundId ->
        soundEffects?.play(soundId, DEFAULT_SFX_VOLUME, DEFAULT_SFX_VOLUME, 1, 0, 1.0f)
    }
}
```

We get the sound ID from the map and, if it is not null we play it. This check is important to make the Jukebox safe to use - allowing it to gracefully ignore request to play non-existing sounds.

[The play method will return a stream ID that we could use to pause or resume this sound](https://developer.android.com/reference/android/media/SoundPool#play(int,%20float,%20float,%20int,%20int,%20float)). Since we are using very short sounds that do not loop and are not interrupted, we can ignore this.

Note that calling play may cause another sound to stop playing if the maximum number of active streams is exceeded. You need to adjust the value of MAX_STREAMS to match the need of your game.

With this new architecture of Jukebox, it is very easy to add new sound effects by just associating them to a GameEvent and triggering the event from whatever Entity produces it. Now, let's move on to the real new stuff - music!

## PLAYING MUSIC

Another type of audio found in games is background music. These tracks are typically longer than sound effects and are played on a loop. In some cases, there may be multiple tracks, such as a different piece for the menu and another for the gameplay level, or various levels featuring distinct background music. While we will focus on using a single track, it's easy to extend this setup to accommodate multiple tracks. We will utilize [MediaPlayer](https://developer.android.com/reference/android/media/MediaPlayer.html) to play the background music in our game and abstract it through a Jukebox, which will provide methods to pause and resume the music when the activity is paused and resumed.

[MediaPlayer](https://developer.android.com/reference/android/media/MediaPlayer.html#StateDiagram) has an unnecessarily complicated life cycle and it is very strict in its usage. It can cause a lot of problems if not used exactly as intended. The life cycle consists of several states and methods. While in a state, only a few methods can be called. Because of this, the invocation of the method calls must be done in precise sequence to move from one state to the next. If you call a method that is not allowed in the current state of MediaPlayer, it will crash with a cryptic error. Also, there is no method to know the current state of the MediaPlayer. Because of course there isn't. :D

![](img/001aa475-0f35-4e62-98ca-357419f3b8e4.gif)

But don't worry, we are going to use it in the simplest way possible. What we are going to do is take the following actions to load the track:

1. Create the MediaPlayer object, so it is in the Idle state.
2. Set the data source, so it becomes Initialized.
3. Call prepare. This moves MediaPlayer to the Prepared state.
4. From Prepared, we will call start, so it moves to Started.
5. While playing we may pause the stream, moving to Paused.
6. And from Paused we can call start again to go back to Started

We will also have a method to unload the track so the music can be enabled and disabled at any moment. To unload the track we just have to:

1. Call stop. This will work from either Started or Paused. This call will make the music stop.
2. Call release. This will move to the End status from any other state.

**Note** that there is no way to get out of the End state, so when we want to load the music again, we need to create a new MediaPlayer and start again from the beginning.

The situation we most need to watch out for is to avoid calling pause while in the Prepared or Paused states. That method is not allowed there, and will leave MediaPlayer in to a non-working state. However, if you follow the steps provided here, you will not have to worry about it. Let's look at the methods we need in Jukebox to handle background music:

```kotlin
class Jukebox(private val engine: Game) {
    private var backgroundMusic: MediaPlayer? = null
    private var musicEnabled: Boolean = true

    private fun loadIfNeeded() {
        if (soundEnabled) loadSounds()
        if (musicEnabled) loadMusic()
    }

    private fun loadMusic() {
        try {
            backgroundMusic = MediaPlayer().apply {
                val afd = engine.getAssets().openFd("sfx/sometrack.mp3")
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                isLooping = true
                setVolume(DEFAULT_MUSIC_VOLUME, DEFAULT_MUSIC_VOLUME)
                prepare()
            }
        } catch (e: IOException) {
            Log.e(tag, "Unable to load music: ${e.message}")
        }
    }

    fun pauseMusic() {
        if (musicEnabled) backgroundMusic?.pause()
    }

    fun resumeMusic() {
        if (musicEnabled) backgroundMusic?.start()
    }

    private fun unloadMusic() {
        backgroundMusic?.run {
            stop()
            release()
        }
        backgroundMusic = null
    }
```

```kotlin
    fun destroy() {
        unloadSounds()
        unloadMusic()
    }
```

The only points we haven't covered yet are the calls to setLooping and setVolume. They are quite clear on their own: setLooping sets the media player into looping or not-looping mode based on the parameter; setVolume sets the left and right volumes for this instance of MediaPlayer. For the volume we are using a constant DEFAULT_MUSIC_VOLUME that we have set to a value of 0.6, so the music is played more softly than the sound effects. We can get an IOException when loading the music for the same reason we might have one with the sound effects: if the file does not exist. As we did earlier, if that happens we just log it and continue.

## MUSIC AND ACTIVITY LIFE CYCLE

Remember that we create the Jukebox in the Game constructor, which runs during onCreate. Now we add the method calls to pause the music when the activity calls onPause and resume it when the activity calls onResume. This allows us to pause the music when another app comes to the foreground (or when the game is put to the background) and then resume it when it returns to the foreground.

```kotlin
//lifecycle callbacks in the Game class
```

```kotlin
fun onPause() {
    Log.d(tag, "onPause()")
    inputs.onPause()
    isRunning = false
    jukebox.pauseMusic();
}

fun onResume() {
    Log.d(tag, "onResume()")
    inputs.onResume()
    jukebox.resumeMusic()
}

fun onDestroy() {
    Log.d(tag, "onDestroy()")
    jukebox.destroy()
}
```

**Do not** allow the user to manually pause or resume the background music; this can put MediaPlayer into an inconsistent state. Instead of pausing the music, we will allow the user to disable music, which is a different process and one that we will cover in the next section

## TOGGLING AUDIO ON/OFF

Now we have music and sound effects working, but we are missing a very important point: allowing the user to disable them! If you add sounds to a game, you need to provide a way to disable them. Many people like to play in silence. Always provide a way for the user to disable music and sound effects individually.

I will leave the user-interface implementation as an exercise to the reader, but a good start would be to create a start menu and two buttons for it (one for music and one for sounds), to enable and disable each one independently. These options should also be present on the pause-screen if you make one of those. The buttons can read their current state from SharedPreferences, which will be used by Jukebox to read and store the current settings.

Whether you build a UI or not, let's add the functionality to enable and disable sfx and music to our Jukebox implementation.

## SOUND PREFERENCES

So our Jukebox will have to manage one final responsibility: to read, change, and reset the values of the sound and music preferences. To do that we read them from SharedPreferences on construction and provide a method to change the setting that also takes care of the loading and unloading of the sound files as needed.

```kotlin
class Jukebox(private val engine: Game) {
    private val tag = "Jukebox"
    private var soundEffects: SoundPool? = null
    private var backgroundMusic: MediaPlayer? = null
    private val soundsMap = mutableMapOf<GameEvent, Int>()
    private var soundEnabled: Boolean = engine.getBoolean(SOUNDS_PREF_KEY, true)
    private var musicEnabled: Boolean = engine.getBoolean(MUSIC_PREF_KEY, true)

    init {
        engine.getActivity().volumeControlStream = AudioManager.STREAM_MUSIC
        loadIfNeeded()
    }

    private fun loadIfNeeded() {
        if (soundEnabled) loadSounds()
        if (musicEnabled) loadMusic()
    }
```

With this initialization, we read the values from SharedPreferences and store them in the member variables soundEnabled and musicEnabled, which can be accessed at any time and don't need to be read from disk. Once the values are read, we load the sounds and music only if they are enabled.

Now let's add some function to toggle sound effects and music on and off, while ensuring that our SharedPreferences are always updated to reflect the current state of each:

```kotlin
fun toggleSound() {
    soundEnabled = !soundEnabled
    if (soundEnabled) loadMusic() else unloadMusic()
    engine.putBoolean(SOUNDS_PREF_KEY, soundEnabled)
}

fun toggleMusic() {
    musicEnabled = !musicEnabled
    if (musicEnabled) loadSounds() else unloadSounds()
    engine.putBoolean(MUSIC_PREF_KEY, musicEnabled)
}
```

These method simply switches the value of the member, then it loads or unloads the sounds based on the new value. Finally it stores the updated value in SharedPreferences so the member variable and the stored one are in sync.

## DISABLING SYSTEM SOUNDS

Android has default sounds for button clicks. If you want to use your own sounds for the click action, you also have to disable the system sounds. This is something that we will want almost every time. Luckily it is very easy to do. Edit your theme or `res/styles.xml` and [tell the system that we want to disable sound effects](http://pastebin.com/XivQ690X):

```xml
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Base application theme. -->
    <style name="Base.Theme.Platformer" parent="Theme.Material3.DayNight.NoActionBar">
        <item name="android:soundEffectsEnabled">false</item>
    </style>
    <style name="Theme.Platformer" parent="Base.Theme.Platformer" />
</resources>
```
