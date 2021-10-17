package com.ulfbenjaminsson.glasteroids

import android.os.SystemClock
import kotlin.math.sin
import android.graphics.PointF
import kotlin.math.cos


const val ROTATION_VELOCITY = 360f //TODO: game play values!
const val THRUST = 8f
const val DRAG = 0.99f
class Player(x: Float, y: Float) : GLEntity() {
    private  val TAG = "Player"
    private var _bulletCooldown = 0f
    init {
        _x = x
        _y = y
        _width = 8f; //TO DO: gameplay values! move to configs
        _height = 12f;
        _mesh = Triangle.mesh
        _mesh.setWidthHeight(_width, _height);
        _mesh.flipY();
    }
    override fun update(dt: Float) {
        _rotation += dt * ROTATION_VELOCITY * engine._inputs._horizontalFactor
        if (engine._inputs._pressingB) {
            val theta = _rotation * TO_RADIANS
            _velX += sin(theta) * THRUST
            _velY -= cos(theta) * THRUST
        }
        _velX *= DRAG
        _velY *= DRAG

        _bulletCooldown -= dt;
        if(engine._inputs._pressingA && _bulletCooldown <= 0f){
            setColors(1f, 0f, 1f, 1f);
            if(engine.maybeFireBullet(this)){
                _bulletCooldown = TIME_BETWEEN_SHOTS;
            }
        }else{
            setColors(1.0f, 1f, 1f,1f);
        }
        super.update(dt)
    }

    override fun isColliding(that: GLEntity): Boolean {
        if (!areBoundingSpheresOverlapping(this, that)) {
            return false
        }
        val shipHull = getPointList()
        val asteroidHull = that.getPointList()
        if (polygonVsPolygon(shipHull, asteroidHull)) {
            return true
        }
        return polygonVsPoint(asteroidHull, _x, _y) //finally, check if we're inside the asteroid
    }
}