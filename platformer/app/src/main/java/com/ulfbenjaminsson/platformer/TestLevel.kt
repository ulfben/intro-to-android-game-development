package com.ulfbenjaminsson.platformer

class TestLevel: LevelData() {
    init{
        tileToBitmap[NO_TILE] = "no_tile"
        tileToBitmap[1] = PLAYER
        tileToBitmap[2] = "ground_left"
        tileToBitmap[3] = "ground"
        tileToBitmap[4] = "ground_right"

        tiles = arrayOf(
            intArrayOf(2,0,1,0,4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2, 0, 0, 0, 4),
            intArrayOf(2,3,3,3,4)
        )
    }
}