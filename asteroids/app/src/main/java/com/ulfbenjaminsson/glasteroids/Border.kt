package com.ulfbenjaminsson.glasteroids

import android.opengl.GLES20


class Border(x: Float, y: Float, worldWidth: Float, worldHeight: Float) :
    GLEntity() {
    init {
        _x = x
        _y = y
        _width = worldWidth-1.0f; //-1 so the border isn't obstructed by the screen edge
        _height = worldHeight-1.0f;
        setColors(1f, 0f, 0f, 1f) //RED for visibility
        val points = 4
        val radius = 10.0f
        _mesh = Mesh(generateLinePolygon(points, radius), GLES20.GL_LINES)
        _mesh.rotateZ(45.0f * TO_RAD); //rotate 45 degrees to align with the screen corners.
        _mesh.setWidthHeight(_width, _height); //will automatically normalize the mesh!
    }
}