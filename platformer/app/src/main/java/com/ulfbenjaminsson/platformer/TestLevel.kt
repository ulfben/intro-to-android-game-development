package com.ulfbenjaminsson.platformer

class TestLevel: LevelData() {
    init{
        tileToBitmap[NO_TILE] = "no_tile"
        tileToBitmap[1] = PLAYER
        tileToBitmap[2] = "ground_left"
        tileToBitmap[3] = "ground"
        tileToBitmap[4] = "ground_right"
        tileToBitmap[5] = "mud_square"
        tileToBitmap[6] = "mud_right"
        tileToBitmap[7] = "mud_left"

        tiles = arrayOf(
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(5, 0, 0, 0, 0, 0, 0, 5, 0),
            intArrayOf(5, 0, 0, 0, 0, 0, 0, 5, 0),
            intArrayOf(5, 0, 0, 1, 0, 0, 0, 5, 0),
            intArrayOf(5, 0, 2, 3, 4, 0, 0, 5, 0),
            intArrayOf(5, 0, 0, 0, 0, 0, 0, 5, 0),
            intArrayOf(7, 3, 3, 3, 3, 3, 3, 6, 0),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4),
            intArrayOf(2, 3, 3, 3, 3, 3, 3, 3, 4)
        )
    }
}