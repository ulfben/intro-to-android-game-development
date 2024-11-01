package com.ulfbenjaminsson.platformer

import android.content.Context
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.os.SystemClock.uptimeMillis
import android.util.AttributeSet
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import kotlin.random.Random

var RNG = Random(uptimeMillis())
lateinit var engine : Game
const val NANOS_TO_SECOND = 1.0f / 1000000000.0f
const val METERS_TO_SHOW_X = 8f
const val METERS_TO_SHOW_Y = 0f //will be calculated by the camera

const val PREFS = "com.ulfbenjaminsson.platformer_preferences"
const val SOUNDS_PREF_KEY = "sounds_pref_key"
const val MUSIC_PREF_KEY = "music_pref_key"
const val DEFAULT_MUSIC_VOLUME = 0.1f
const val DEFAULT_SFX_VOLUME = 0.8f
const val MAX_STREAMS = 5

class Game(context: Context, attrs: AttributeSet? = null) : SurfaceView(context, attrs), Runnable,
    SurfaceHolder.Callback {
    private val tag = "Game"
    init{
        engine = this
        holder?.addCallback(this)
        holder?.setFixedSize(screenWidth(), screenHeight())
    }

    private lateinit var gameThread : Thread
    @Volatile var isRunning : Boolean = false
    var inputs = InputManager() // a valid null-controller
    private val camera = Viewport(screenWidth(), screenHeight(), METERS_TO_SHOW_X, METERS_TO_SHOW_Y)
    val bitmapPool = BitmapPool(this)
    private val level: LevelManager = LevelManager(TestLevel())
    private val jukebox = Jukebox(this);
    fun worldToScreenX(worldDistance: Float) = camera.worldToScreenX(worldDistance)
    fun worldToScreenY(worldDistance: Float) = camera.worldToScreenY(worldDistance)
    fun screenWidth() = context.resources.displayMetrics.widthPixels
    fun screenHeight() = context.resources.displayMetrics.heightPixels
    fun levelHeight() = level.levelHeight
    fun getActivity() = context as MainActivity
    fun getAssets() = context.assets
    fun getPreferences() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun getPreferencesEditor() = getPreferences().edit()
    fun putBoolean(key: String, v: Boolean) = getPreferencesEditor().putBoolean(key, v).apply()
    fun getBoolean(key: String, fallback: Boolean) = getPreferences().getBoolean(key, fallback)

    fun onGameEvent(event: GameEvent, e: Entity? /*can be null!*/) {
        //TODO: really should schedule these by adding to an list, avoiding duplicates, and then start all unique sounds once per frame.
        jukebox.playEventSound(event);
    }

    override fun run() {
        Log.d(tag, "run()")
        var lastFrame = System.nanoTime()
        while(isRunning){
            val dt = (System.nanoTime() - lastFrame) * NANOS_TO_SECOND
            lastFrame = System.nanoTime()
            //handle input
            update(dt)
            render()
        }
    }

    private fun update(dt: Float) {
        level.update(dt)
        camera.lookAt(level.player)
    }

    private fun render() {
        val canvas = holder?.lockCanvas() ?: return
        canvas.drawColor(Color.BLUE)
        val paint = Paint()
        val transform = Matrix()
        var position: PointF
        val visible = buildVisibleSet()
        visible.forEach{
            transform.reset()
            position = camera.worldToScreen(it)
            transform.postTranslate(position.x, position.y)
            it.render(canvas, transform, paint)
        }
        holder.unlockCanvasAndPost(canvas)
    }

    private fun buildVisibleSet() : List<Entity>{
        return level.entities.filter {  camera.inView(it) }
    }

    fun setControls(control: InputManager) {
        inputs.onPause() //give the previous controller
        inputs.onStop() //a chance to clean up
        inputs = control
        inputs.onStart()
    }

    fun getControls() = inputs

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

    override fun surfaceCreated(holder: SurfaceHolder) {
        Log.d(tag, "surfaceCreated()")
        isRunning = true
        gameThread = Thread(this)
        gameThread.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        Log.d(tag, "surfaceChanged(width:$width, height:$height)")
        Log.d(tag, "screen width: ${screenWidth()}, screen height: ${screenHeight()}")
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        Log.d(tag, "surfaceDestroyed()")
        isRunning = false
        try {
            gameThread.join()
        } catch (e: InterruptedException) {
            Log.e(tag, "", e) //log the error and move on, we are exiting anyway.
        }
    }
}