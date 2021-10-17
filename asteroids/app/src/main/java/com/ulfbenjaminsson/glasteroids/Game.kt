package com.ulfbenjaminsson.glasteroids

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.util.AttributeSet
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.random.Random
import android.R.attr.right




const val WORLD_WIDTH = 160f //all dimensions are in meters
const val WORLD_HEIGHT = 90f
const val METERS_TO_SHOW_X = 160f //160m x 90m, the entire game world in view
const val METERS_TO_SHOW_Y = 90f //TO DO: calculate to match screen aspect ratio
const val STAR_COUNT = 100
const val ASTEROID_COUNT = 13
const val SECOND_IN_NANOSECONDS: Long = 1000000000
const val MILLISECOND_IN_NANOSECONDS: Long = 1000000
const val NANOSECONDS_TO_MILLISECONDS = 1.0f / MILLISECOND_IN_NANOSECONDS
const val NANOSECONDS_TO_SECONDS = 1.0f / SECOND_IN_NANOSECONDS

const val TIME_BETWEEN_SHOTS = 0.25f //seconds. TO DO: game play setting!
const val BULLET_COUNT = (TIME_TO_LIVE / TIME_BETWEEN_SHOTS).toInt()+1

lateinit var engine: Game

class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
    GLSurfaceView.Renderer {
    //additions you'll need in Game.java:
    //storage
    private val _stars = ArrayList<Star>()
    private val _asteroids = ArrayList<Asteroid>()
    private val _texts = ArrayList<Text>()
    var _bullets = ArrayList<Bullet>(BULLET_COUNT)
    var _inputs = InputManager() //empty but valid default


    fun setControls(input: InputManager) {
        _inputs.onPause()
        _inputs.onStop()
        _inputs = input
        _inputs.onResume()
        _inputs.onStart()
    }

    private val TAG = "Game"
    private val BG_COLOR = floatArrayOf(135f / 255f, 206f / 255f, 235f / 255f, 1f) //RGBA
    //center the player in the world
    val _player = Player(WORLD_WIDTH/2f, 10f)
    val _border = Border(WORLD_WIDTH/2f, WORLD_HEIGHT/2f, WORLD_WIDTH, WORLD_HEIGHT)

    // Create the projection Matrix. This is used to project the scene onto a 2D viewport.
    private val _viewportMatrix = FloatArray(4 * 4) //In essence, it is our our Camera




    init {
        engine = this
        //creation
        for (i in 0 until STAR_COUNT) {
            val x = Random.nextInt(WORLD_WIDTH.toInt()).toFloat()
            val y = Random.nextInt(WORLD_HEIGHT.toInt()).toFloat()
            _stars.add(Star(x, y))
        }
        for (i in 3 until ASTEROID_COUNT) {
            val x = Random.nextInt(WORLD_WIDTH.toInt()).toFloat()
            val y = Random.nextInt(WORLD_HEIGHT.toInt()).toFloat()
            _asteroids.add(Asteroid(x, y, i))
        }
        for (i in 0 until BULLET_COUNT) {
            _bullets.add(Bullet())
        }

        val s1 = "HELLO WORLD"
        val s2 = "0123456789"
        val s3 = ", - . : = ? [ ~ -"
        val s4 = "ABCDEFGHIJKLMNOPQRSTUVXYZ"
        _texts.add(Text(s1, 8f, 8f))
        _texts.add(Text(s2, 8f, 16f))
        _texts.add(Text(s3, 8f, 24f))
        _texts.add(Text(s4, 8f, 32f))

        setEGLContextClientVersion(2)
        setRenderer(this)
    }

    fun maybeFireBullet(source: GLEntity): Boolean {
        for (b in _bullets) {
            if (b.isDead()) {
                b.fireFrom(source)
                return true
            }
        }
        return false
    }

    private fun collisionDetection() {
        for (b in _bullets) {
            if (b.isDead()) { continue } //skip dead bullets
            for (a in _asteroids) {
                if (b.isColliding(a)) {
                    if (a.isDead()) { continue } //skip dead asteroids
                    b.onCollision(a) //notify each entity so they can decide what to do
                    a.onCollision(b)
                }
            }
            for (a in _asteroids) {
                if (a.isDead()) { continue }
                if (_player.isColliding(a)) {
                    _player.onCollision(a)
                    a.onCollision(_player)
                }
            }
        }
    }

    fun removeDeadEntities() {
        var temp: Asteroid
        val count = _asteroids.size
        for (i in count - 1 downTo 0) {
            temp = _asteroids[i]
            if (temp.isDead()) {
                _asteroids.removeAt(i)
            }
        }
    }


    fun hexColorToFloat(hex: Int) = hex / 255f

    override fun onSurfaceCreated(unused: GL10, p1: EGLConfig) {
        GLManager.buildProgram() //compile, link and upload our shaders to the GPU
        GLES20.glClearColor(BG_COLOR[0], BG_COLOR[1], BG_COLOR[2], BG_COLOR[3]) //set clear color
    }

    override fun onSurfaceChanged(unused: GL10, width: Int, height: Int) {
        // Set the OpenGL viewport to the same size as the surface.
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(unused: GL10?) {
        update()
        render()
    }

    //trying a fixed time-step with accumulator, courtesy of
    //   https://gafferongames.com/post/fix_your_timestep/
    val dt = 0.01f
    var accumulator = 0.0f
    var currentTime = (System.nanoTime() * NANOSECONDS_TO_SECONDS).toFloat()
    private fun update() {
        val newTime = (System.nanoTime() * NANOSECONDS_TO_SECONDS).toFloat()
        val frameTime = newTime - currentTime
        currentTime = newTime
        accumulator += frameTime
        while (accumulator >= dt) {
            for (a in _asteroids) {
                a.update(dt)
            }
            for (b in _bullets) {
                if (b.isDead()) { continue }
                b.update(dt)
            }
            _player.update(dt)

            collisionDetection();
            removeDeadEntities();

            accumulator -= dt
        }
    }

    private fun render() {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT) //clear buffer to background color
        val offset = 0
        val left = 0f
        val right = METERS_TO_SHOW_X
        val bottom = METERS_TO_SHOW_Y
        val top = 0f
        val near = 0f
        val far = 1f
        Matrix.orthoM(_viewportMatrix, offset, left, right, bottom, top, near, far)
        _border.render(_viewportMatrix)
        for (b in _bullets) {
            if (b.isDead()) { continue }
            b.render(_viewportMatrix)
        }
        for (s in _stars) {
            s.render(_viewportMatrix)
        }
        for (a in _asteroids) {
            a.render(_viewportMatrix)
        }
        _player.render(_viewportMatrix)
        for (t in _texts) {
            t.render(_viewportMatrix)
        }
    }
}