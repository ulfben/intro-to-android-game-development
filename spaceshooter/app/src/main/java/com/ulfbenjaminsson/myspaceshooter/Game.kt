package com.ulfbenjaminsson.myspaceshooter

import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView

class Game(context: Context?) : SurfaceView(context), Runnable, SurfaceHolder.Callback {
    private val TAG = "Game"
    private lateinit var gameThread : Thread
    @Volatile var isRunning : Boolean = false

    init{
        holder?.addCallback(this)
    }

    override fun run() {
        Log.d(TAG, "run()")
        while(isRunning){
            update()
            render()
        }
    }

    private fun render() {
        val canvas = holder?.lockCanvas() ?: return
        canvas.drawColor(Color.BLUE)
        holder.unlockCanvasAndPost(canvas)
    }

    private fun update() {
        //update all objects (entities)

    }

    fun onPause() {
        Log.d(TAG, "onPause()")
    }

    fun onResume() {
        Log.d(TAG, "onResume()")
    }

    override fun surfaceCreated(p0: SurfaceHolder) {
        Log.d(TAG, "surfaceCreated()")
        isRunning = true
        gameThread = Thread(this)
        gameThread.start()
    }

    override fun surfaceChanged(p0: SurfaceHolder, p1: Int, p2: Int, p3: Int) {
        Log.d(TAG, "surfaceChanged()")
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        Log.d(TAG, "surfaceDestroyed()")
        isRunning = false
        gameThread.join()
    }
}