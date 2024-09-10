package com.ulfbenjaminsson.myspaceshooter

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint

class Enemy(game: Game) : Entity() {
    private val bitmap : Bitmap

    init{
        var id = R.drawable.tm_2
        when(RNG.nextInt(6)){
            0 -> id = R.drawable.tm_2
            1 -> id = R.drawable.tm_3
            2 -> id = R.drawable.tm_4
            3 -> id = R.drawable.tm_5
            4 -> id = R.drawable.tm_6
            5 -> id = R.drawable.tm_7
        }
        bitmap = createScaledBitmap(game, id)
        width = bitmap.width.toFloat()
        height = bitmap.height.toFloat()
        respawn()
    }

    override fun onCollision(that: Entity) {
        super.onCollision(that)
        respawn()
    }

    private fun createScaledBitmap(game: Game, resId : Int) : Bitmap{
        val orig = BitmapFactory.decodeResource(game.resources, resId)
        val ratio = PLAYER_HEIGHT.toFloat() / orig.height
        val newH = (orig.height * ratio).toInt()
        val newW = (orig.width * ratio).toInt()
        val scaled = Bitmap.createScaledBitmap(orig, newW, newH, true)
        return flipVertically(scaled)
    }

    fun flip(src: Bitmap, horizontally: Boolean) : Bitmap {
        val matrix = Matrix()
        val cx = src.width / 2f
        val cy = src.height / 2f
        if(horizontally){
            matrix.postScale(1f, -1f, cx, cy)
        }else{
            matrix.postScale(-1f, 1f, cx, cy)
        }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    }
    fun flipVertically(src:Bitmap) = flip(src, horizontally = false)
    fun flipHorizontally(src:Bitmap) = flip(src, horizontally = true)

    fun update(playerVelocity: Float) {
        super.update()
        x -= playerVelocity
        if(right < 0){
            respawn()
        }
    }

    fun respawn(){
        left = STAGE_WIDTH.toFloat() + RNG.nextInt(STAGE_WIDTH)
        centerY = RNG.nextInt(STAGE_HEIGHT).toFloat()
    }

    override fun render(canvas: Canvas, paint: Paint) {
        super.render(canvas, paint)
        canvas.drawBitmap(bitmap, x, y, paint)
    }
}