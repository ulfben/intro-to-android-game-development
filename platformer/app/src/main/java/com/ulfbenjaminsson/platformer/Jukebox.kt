package com.ulfbenjaminsson.platformer

import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import java.io.IOException

enum class GameEvent {
    LevelStart, Jump, SpikesUpDown, CoinPickup, LevelGoal
}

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

        loadEventSound(GameEvent.Jump, "sfx/jump.mp3")
        // Load additional sound effects as needed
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

    fun playEventSound(event: GameEvent) {
        if (!soundEnabled) return
        soundsMap[event]?.let { soundId ->
            soundEffects?.play(soundId, DEFAULT_SFX_VOLUME, DEFAULT_SFX_VOLUME, 1, 0, 1.0f)
        }
    }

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

    fun destroy() {
        unloadSounds()
        unloadMusic()
    }

    fun pauseMusic() {
        if (musicEnabled) backgroundMusic?.pause()
    }

    fun resumeMusic() {
        if (musicEnabled) backgroundMusic?.start()
    }

    private fun loadEventSound(event: GameEvent, fileName: String) {
        try {
            val afd = engine.getAssets().openFd(fileName)
            soundEffects?.load(afd, 1)?.let { soundId ->
                soundsMap[event] =
                    soundId //associate the ID with the GameEvent for easy lookup later
            }
        } catch (e: IOException) {
            Log.e(tag, "Error loading sound: ${e.message}")
        }
    }

    private fun unloadSounds() {
        soundEffects?.release()
        soundEffects = null
        soundsMap.clear()
    }

    private fun unloadMusic() {
        backgroundMusic?.run {
            stop()
            release()
        }
        backgroundMusic = null
    }
}
