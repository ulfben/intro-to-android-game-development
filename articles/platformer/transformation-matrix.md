# The Transformation Matrix

The way we've modified bitmaps so far - scaling and inverting them by creating new copies - is extremely wasteful. Every time an Entity needs to change what direction its facing, or needs to scale, we would create an entirely new Bitmap in memory - aggravating the garbage collector and ruining our frame rate.

A better way to allow variety and dynamism in our bitmap rendering is to make use of a transformation [Matrix](https://developer.android.com/reference/android/graphics/Matrix). In essence it allows us to apply math to our pixels at the time of rendering, to affect where and how they appear. For example, here's an improved version of our basic Entity render()-method, using a Matrix to support **scaling**, **positioning** and **rotating** the bitmap in real time:

```kotlin
override fun render(canvas: Canvas, transform: Matrix, paint: Paint) {
    val scale = 1.0f //scale as a percentage, 1.0f = 100% scale
    val rotation = 0f //in degrees, *not* radians
    transform.postScale(scale, scale) //note: you can scale separately on x and y axis!
    transform.postTranslate(x, y) //"translate" means "move"
    transform.postRotate(rotation,
        centerX(), //rotate around the center. Can be around any point of course.
        centerY()
    )
    canvas.drawBitmap(bitmap, transform, paint)
}
```

**Note:** "*translate*" means "*move*" in graphics math. We are *translating* the bitmap coordinates from `0/0` to our `x/y` position.

The order of transformation is extremely important. They are applied in order and a rotation will change the reference axis! So, if we rotate 45 degrees and then translate 40 pixels to the right, since the initial rotation changes the reference for the coordinates, the end position will be down and left. On the other hand, if we first translate and then rotate, the coordinate system only gets affected at the end.

![rotate_translate.png](img/rotate_translate.png)

This can be counter-intuitive at first, but it's a powerful tool to describe nonlinear movements. For our Entities we first do a translation and then a rotation, using the center of the Entity at the final position as the pivot to rotate around.

### **Radians and degrees**

Always double check in which units the angles are expected. On Android the rotation of a transformation Matrix is provided in degrees, not [radians](https://en.wikipedia.org/wiki/Radian) (which most mathematical operators use). Thankfully converting between the two units is trivial.

One radian is equal to 180/π degrees. To convert from radians to degrees, multiply by 180/π. Conversely, to convert from degrees to radians, multiply by π/180.

```kotlin
const val TO_DEGREES = 180f/Math.PI
const val TO_RADIANS = Math.PI/180f

val angleInDegrees = angleInRadians * TO_DEGREES;
val angleInRadians = angleInDegrees * TO_RADIANS;
```

Since Android expects degrees we have to ensure that our rotation values are always within a valid range (0-359). One possible solution is to repeatedly adjust the value until it falls within the range:

```kotlin
while (_rotation < 0){_rotation += 360 }
while (_rotation > 359){ _rotation -= 360}
```

It has the benefit of being very easy to read and comprehend, and unless the values are incredibly large it's also highly performant. More elegant perhaps is to write a generic utility for normalizing any arbitrary range:

```kotlin
//normalizes any number to an arbitrary range
//the range wraps around when going below min or above max
fun normalizeRange(`val`: Float, min: Float, max: Float): Float {
    val width = max - min
    val offset = `val` - min
    return (offset - Math.floor((offset / width).toDouble()) * width + min).toFloat()
    //+ min to reset back to start of original range
}
```

This is useful for normalizing between any sort of range - [-180, 180], [0, 180] or [0, 360] etc.
