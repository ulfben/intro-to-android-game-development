# Loading Large Bitmaps Efficiently

There are a number of reasons why loading bitmaps in your Android app is tricky: loading bitmaps on the UI thread can degrade responsiveness, and the devices are often memory constrained - meaning we have to manage memory and disk caching skillfully. The API for handling this stuff is... very bad and overly complicated! For most cases, google recommend that you use the [Glide](https://github.com/bumptech/glide) library to fetch, decode, and display bitmaps in your app. Glide abstracts out most of the complexity in handling these and other tasks related to working with bitmaps on Android.

Glide is tailored toward app development more than games, and since we're drawing out own pixels straight to a surfaceview (eg: our game entities are not ImageViews or anything like that) we're going to get our hands dirty and use the lower-level APIs of the Android framework. Any decent game engine will hide this complexity for you, and knowing the details fully is truly not worth it. Therefore I'm providing you with an example implementation based on Google's documentation on [Loading Large Bitmaps Efficiently](https://developer.android.com/topic/performance/graphics/load-bitmap#java) (and the video above). This is not production-ready code, but it's enough for the simple games we're making.

Feel free to use this in your projects, and if you want the details on how it works - read through [Loading Large Bitmaps Efficiently](https://developer.android.com/topic/performance/graphics/load-bitmap#java).

## EXAMPLE IMPLEMENTATION:

```kotlin
package com.ulfbenjaminsson.platformer

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Point

object BitmapUtils {
    private const val TAG = "BitmapUtils"

    fun scaleBitmap(bmp: Bitmap, targetWidth: Int, targetHeight: Int, useBilinearFiltering: Boolean = true): Bitmap {
        if (targetWidth == bmp.width && targetHeight == bmp.height) return bmp

        val newDimensions = scaleToTargetDimensions(
            targetWidth.toFloat(),
            targetHeight.toFloat(),
            bmp.width.toFloat(),
            bmp.height.toFloat()
        )
        return Bitmap.createScaledBitmap(bmp, newDimensions.x, newDimensions.y, useBilinearFiltering)
    }

    @Throws(OutOfMemoryError::class)
    fun loadScaledBitmap(
        context: Context, bitmapName: String,
        targetWidth: Int, targetHeight: Int
    ): Bitmap {
        val res = context.resources
        val resID = res.getIdentifier(bitmapName, "drawable", context.packageName)
        return loadScaledBitmap(res, resID, targetWidth, targetHeight)
    }

    @Throws(OutOfMemoryError::class)
    fun loadScaledBitmap(
        res: Resources, resID: Int,
        targetWidth: Int, targetHeight: Int
    ): Bitmap {
        val options = readBitmapMetaData(res, resID)
        val newDimensions = scaleToTargetDimensions(
            targetWidth.toFloat(),
            targetHeight.toFloat(),
            options.outWidth.toFloat(),
            options.outHeight.toFloat()
        )
        var bitmap = loadSubSampledBitmap(res, resID, newDimensions.x, newDimensions.y, options)

        // Pixel-perfect scaling if dimensions don't match
        if (bitmap.height != newDimensions.y || bitmap.width != newDimensions.x) {
            bitmap = Bitmap.createScaledBitmap(bitmap, newDimensions.x, newDimensions.y, true)
        }
        return bitmap
    }

    private fun loadSubSampledBitmap(
        res: Resources,
        resId: Int,
        targetWidth: Int,
        targetHeight: Int,
        opts: BitmapFactory.Options
    ): Bitmap {
        opts.inSampleSize = calculateInSampleSize(opts, targetWidth, targetHeight)
        opts.inJustDecodeBounds = false
        opts.inScaled = true
        opts.inDensity = opts.outHeight
        opts.inTargetDensity = targetHeight * opts.inSampleSize

        return BitmapFactory.decodeResource(res, resId, opts)
            ?: throw IllegalArgumentException("Failed to decode resource with id $resId")
    }

    private fun calculateInSampleSize(
        opts: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = opts.outHeight
        val width = opts.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2

            // Calculate the largest inSampleSize value that is a power of 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    private fun readBitmapMetaData(res: Resources, resID: Int): BitmapFactory.Options {
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeResource(res, resID, options)
        options.inJustDecodeBounds = false
        return options
    }

    private fun scaleToTargetDimensions(
        targetWidth: Float, targetHeight: Float,
        srcWidth: Float, srcHeight: Float
    ): Point {
        require(targetWidth > 0 || targetHeight > 0) { "At least one of targetWidth or targetHeight must be non-zero" }

        val aspectRatio = srcWidth / srcHeight
        val newWidth = if (targetWidth > 0) targetWidth else targetHeight * aspectRatio
        val newHeight = if (targetHeight > 0) targetHeight else targetWidth / aspectRatio

        return Point(newWidth.toInt(), newHeight.toInt())
    }

    fun rotate(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix().apply {
            postRotate(angle)
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun flip(source: Bitmap, horizontally: Boolean): Bitmap {
        val matrix = Matrix()
        val centerX = source.width * 0.5f
        val centerY = source.height * 0.5f
        matrix.postScale(if (horizontally) 1.0f else -1.0f, if (horizontally) -1.0f else 1.0f, centerX, centerY)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun scaleToHeight(source: Bitmap, height: Int): Bitmap {
        val ratio = height / source.height.toFloat()
        val newWidth = (source.width * ratio).toInt()
        return Bitmap.createScaledBitmap(source, newWidth, height, true)
    }
}
```
