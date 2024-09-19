package com.ulfbenjaminsson.platformer

import androidx.core.math.MathUtils.clamp

const val MAX_DELTA = 0.49f
const val GRAVITY = 40f

open class DynamicEntity(spriteName: String, x: Float, y: Float) : StaticEntity(spriteName, x, y) {
    var velX = 0f
    var velY = 0f
    var isOnGround = false

    override fun update(dt: Float) {
        super.update(dt)
        moveHorizontally(dt)
        moveVertically(dt)
        isOnGround = false
    }

    override fun onCollision(that: Entity) {
        val overlap = getOverlap(this, that)
        if (overlap == null) {
            return
        }
        if (overlap.x != 0f) {
            x += overlap.x
            velX = 0f
        }
        if (overlap.y != 0f) {
            y += overlap.y
            velY = 0f
            if (overlap.y < 0) {
                isOnGround = true
            }
        }
    }

    private fun moveVertically(dt: Float) {
        if (!isOnGround) {
            velY += GRAVITY * dt
        }
        val deltaY = clamp(velY * dt, -MAX_DELTA, MAX_DELTA)
        y += deltaY
        if (top > engine.levelHeight()) {
            bottom = 1f
        }
    }

    private fun moveHorizontally(dt: Float) {
        val deltaX = clamp(velX * dt, -MAX_DELTA, MAX_DELTA)
        x += deltaX
    }
}