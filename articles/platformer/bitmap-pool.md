# BitmapPool.kt

This is a quick-n-dirty pool for your Bitmaps. You tell it what file to load, and at what dimensions (width / height, in meters). The pool will load the bitmap and save it in an internal map. Next time anyone asks for that same file (and dimensions) the Pool will return the already loaded file. Thus: almost all your static entities will use the exact same bitmap data. Notice the design constraint here: I assume that you load one level at a time, and that an entire level always fits in memory. Thus: this implementation is not doing reference counting on the bitmaps or anything like that - it holds all bitmaps in memory until the level is over, and can then be emptied to load the next level.

An entity that needs a Bitmap should go through the pool to get it. Entities should **not** recycle the bitmaps. The Game or LevelManager can `clear()` the entire Pool when it's time to load a new level. Make sure no entities tries to access their old Bitmap handle after the Pool has been emptied though.

As always: feel free to discuss this implementation in the forums, and improve on it!

### BitmapPool.kt

```kotlin
import android.graphics.Bitmap
import android.util.Log
import com.ulfbenjaminsson.platformer.BitmapUtils.loadScaledBitmap

class BitmapPool(private val engine: Game) {
    private val tag = "BitmapPool"
    private val bitmaps: HashMap<String, Bitmap> = HashMap()
    private var nullsprite: Bitmap = loadScaledBitmap(engine.context, "nullsprite",
        engine.worldToScreenX(1.0f).toInt(),
        engine.worldToScreenY(1.0f).toInt()
    )

    fun getBitmap(key: String) = bitmaps[key] ?: nullsprite

    fun createBitmap(sprite: String, widthMeters: Float, heightMeters: Float): Bitmap {
        val key = makeKey(sprite, widthMeters, heightMeters)
        if(bitmaps.containsKey(key)){
            return getBitmap(key)
        }
        try {
            val bmp = loadScaledBitmap(
                engine.context,
                sprite,
                engine.worldToScreenX(widthMeters).toInt(),
                engine.worldToScreenY(heightMeters).toInt()
            )
            put(key, bmp)
            return bmp
        } catch (e: Exception) {
            Log.w(tag, "Failed to createBitmap $sprite! Returning nullsprite", e)
        }
        return nullsprite
    }

    fun clear() {
        for ((key, value) in bitmaps) {
            value.recycle()
        }
        bitmaps.clear()
    }

    fun size() = bitmaps.size

    fun contains(key: String) = bitmaps.containsKey(key)
    fun contains(bmp: Bitmap) = bitmaps.containsValue(bmp)

    fun getKey(bmp: Bitmap): String {
        for ((key, value) in bitmaps) {
            if (bmp == value) {
                return key
            }
        }
        return ""
    }

    fun remove(bmp: Bitmap){
        for ((key, value) in bitmaps){
            if(bmp == value){
                value.recycle()
                bitmaps.remove(key)
                return
            }
        }
    }

    fun remove(key: String) {
        val bmp = bitmaps[key] ?: return
        bitmaps.remove(key)
        bmp.recycle()
    }

    private fun makeKey(name: String, widthMeters: Float, heightMeters: Float) = "${name}_${widthMeters}_${heightMeters}"
    private fun put(key: String, bmp: Bitmap){ bitmaps[key] = bmp }
}
```
