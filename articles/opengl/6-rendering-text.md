# Rendering "Text" with OpenGL

[Rendering actual text in OpenGL](https://learnopengl.com/In-Practice/2D-Game/Render-text) is far beyond the scope of this course (though - [don't be afraid to give it a shot!](https://learnopengl.com/In-Practice/Text-Rendering)) but drawing text-shaped geometry seems to be entirely within our abilities by now! We could for example create a new entity that holds an array of meshes and renders them one after another. If the meshes look like characters, we'd have ... "text":

![text01.png](img/text01.png)

Each character is a mesh. These meshes are effectively a "pixel font" with each pixel being a GL_POINT. You'll have to tweak gl_PointSize in your shader, and the relative width/height of the mesh for this to look good. That is entirely doable!

The trickiest part here really is: how do you generate the vertex data? Good news - I'll give you some. Here's a class that contains a font definition for 46 [basic ASCII characters](https://learn.sparkfun.com/tutorials/ascii/all).

```kotlin
// GLPixelFont provides meshes to render basic ASCII characters in OpenGL.
// The font is fixed-width 5x7, and contains [0,9], uppercase [A,Z] and - . : = ?
// Ulf Benjaminsson, 2021-10-15

import android.opengl.GLES20
import java.util.*

const val GLYPH_SPACING = 1f;
const val GLYPH_WIDTH = 5 //characters are 5 units wide
const val GLYPH_HEIGHT = 7 //characters are 7 units tall
private const val CHAR_COUNT = 46 //the font definition contains 45 entries
private const val CHAR_OFFSET = 45 //it start at ASCII code 45 "-", and ends at 90 "Z".

//FONT_DEFINITION contains most of basic ASCII characters 45-90:
//Specifically: [0,9], uppercase [A,Z] and - . : = ?
private const val FONT_DEFINITION =
        /*[ind asc    sym]*/
        /*[0   45 '-']*/     "00000" + "00000" + "00000" + "11111" + "00000" + "00000" + "00000" + //-
        /*[1   46 '.']*/     "00000" + "00000" + "00000" + "00000" + "00000" + "01100" + "01100" + //.
        /*[2   47 '/']*/     "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + //
        /*[3   48 '0']*/     "01110" + "10001" + "10011" + "10101" + "11001" + "10001" + "01110" + //0
        /*[4   49 '1']*/     "00100" + "01100" + "00100" + "00100" + "00100" + "00100" + "01110" + //1
        /*[5   50 '2']*/     "01110" + "10001" + "00001" + "00010" + "00100" + "01000" + "11111" + //2
        /*[6   51 '3']*/     "01110" + "10001" + "00001" + "00110" + "00001" + "10001" + "01110" + //3
        /*[7   52 '4']*/     "00010" + "00110" + "01010" + "10010" + "11111" + "00010" + "00111" + //4
        /*[8   53 '5']*/     "11111" + "10000" + "11110" + "00001" + "00001" + "10001" + "01110" + //5
        /*[9   54 '6']*/     "01110" + "10001" + "10000" + "11110" + "10001" + "10001" + "01110" + //6
        /*[10  55 '7']*/     "11111" + "10001" + "00010" + "00010" + "00100" + "00100" + "00100" + //7
        /*[11  56 '8']*/     "01110" + "10001" + "10001" + "01110" + "10001" + "10001" + "01110" + //8
        /*[12  57 '9']*/     "01110" + "10001" + "10001" + "01111" + "00001" + "00001" + "01110" + //9
        /*[13  58 ':']*/     "00000" + "01100" + "01100" + "00000" + "01100" + "01100" + "00000" + //:
        /*[14  59 ';']*/     "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + //
        /*[15  60 '<']*/     "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + //
        /*[16  61 '=']*/     "00000" + "00000" + "11111" + "00000" + "11111" + "00000" + "00000" + //=
        /*[17  62 '>']*/     "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + //
        /*[18  63 '?']*/     "01110" + "10001" + "10001" + "00010" + "00100" + "00000" + "00100" + //?
        /*[19  64 '@']*/     "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + "11111" + //
        /*[20  65 'A']*/     "01110" + "10001" + "10001" + "11111" + "10001" + "10001" + "10001" + //A
        /*[21  66 'B']*/     "11110" + "10001" + "10001" + "11110" + "10001" + "10001" + "11110" + //B
        /*[22  67 'C']*/     "01110" + "10001" + "10000" + "10000" + "10000" + "10001" + "01110" + //C
        /*[23  68 'D']*/     "11110" + "10001" + "10001" + "10001" + "10001" + "10001" + "11110" + //D
        /*[24  69 'E']*/     "11111" + "10000" + "10000" + "11110" + "10000" + "10000" + "11111" + //E
        /*[25  70 'F']*/     "11111" + "10000" + "10000" + "11110" + "10000" + "10000" + "10000" + //F
        /*[26  71 'G']*/     "01110" + "10001" + "10000" + "10111" + "10001" + "10001" + "01110" + //G
        /*[27  72 'H']*/     "10001" + "10001" + "10001" + "11111" + "10001" + "10001" + "10001" + //H
        /*[28  73 'I']*/     "01110" + "00100" + "00100" + "00100" + "00100" + "00100" + "01110" + //I
        /*[29  74 'J']*/     "00001" + "00001" + "00001" + "00001" + "10001" + "10001" + "01110" + //J
        /*[30  75 'K']*/     "10001" + "10010" + "10100" + "11000" + "10100" + "10010" + "10001" + //K
        /*[31  76 'L']*/     "10000" + "10000" + "10000" + "10000" + "10000" + "10000" + "11111" + //L
        /*[32  77 'M']*/     "10001" + "11011" + "10101" + "10101" + "10001" + "10001" + "10001" + //M
        /*[33  78 'N']*/     "10001" + "10001" + "11001" + "10101" + "10011" + "10001" + "10001" + //N
        /*[34  79 'O']*/     "01110" + "10001" + "10001" + "10001" + "10001" + "10001" + "01110" + //O
        /*[35  80 'P']*/     "11110" + "10001" + "10001" + "11110" + "10000" + "10000" + "10000" + //P
        /*[36  81 'Q']*/     "01110" + "10001" + "10001" + "10001" + "10101" + "10010" + "01101" + //Q
        /*[37  82 'R']*/     "11110" + "10001" + "10001" + "11110" + "10100" + "10010" + "10001" + //R
        /*[38  83 'S']*/     "01111" + "10000" + "10000" + "01110" + "00001" + "00001" + "11110" + //S
        /*[39  84 'T']*/     "11111" + "00100" + "00100" + "00100" + "00100" + "00100" + "00100" + //T
        /*[40  85 'U']*/     "10001" + "10001" + "10001" + "10001" + "10001" + "10001" + "01110" + //U
        /*[41  86 'V']*/     "10001" + "10001" + "10001" + "10001" + "10001" + "01010" + "00100" + //V
        /*[42  87 'W']*/     "10001" + "10001" + "10001" + "10101" + "10101" + "10101" + "01010" + //W
        /*[43  88 'X']*/     "10001" + "10001" + "01010" + "00100" + "01010" + "10001" + "10001" + //X
        /*[44  89 'Y']*/     "10001" + "10001" + "10001" + "01010" + "00100" + "00100" + "00100" + //Y
        /*[45  90 'Z']*/     "11111" + "00001" + "00010" + "00100" + "01000" + "10000" + "11111"  //Z

private val BLANK_SPACE = Mesh(floatArrayOf(0.0f), GLES20.GL_POINTS)
object GLPixelFont {
    private val _glyphs = ArrayList<Mesh>(CHAR_COUNT) //a vertex buffer for each glyph, for rendering with OpenGL.

    init {
        for (c in 45..90) {
            _glyphs.add(createMeshForGlyph(c.toChar()))
        }
    }

    fun getString(s: String): ArrayList<Mesh> {
        val count = s.length
        val result = ArrayList<Mesh>(count)
        for (i in 0 until count) {
            val c = s[i]
            val m = getChar(c)
            result.add(m)
        }
        return result
    }

    fun getChar(c: Char): Mesh {
        var C = Character.toUpperCase(c)
        if(C.code < CHAR_OFFSET || c.code >= CHAR_OFFSET + CHAR_COUNT){
            return BLANK_SPACE;
        }
        //assert(C.code > CHAR_OFFSET && C.code <= CHAR_OFFSET + CHAR_COUNT)
        val i = C.code - CHAR_OFFSET
        return _glyphs[i]
    }

    private fun createMeshForGlyph(c: Char): Mesh {
        assert(c.code >= CHAR_OFFSET && c.code < CHAR_OFFSET + CHAR_COUNT)
        val vertices = FloatArray(GLYPH_HEIGHT * GLYPH_WIDTH * COORDS_PER_VERTEX)
        val z = 0f
        val charIndex = c.code - CHAR_OFFSET
        var i = 0
        for (y in 0 until GLYPH_HEIGHT) {
            for (x in 0 until GLYPH_WIDTH) {
                val index = GLYPH_HEIGHT * GLYPH_WIDTH * charIndex + GLYPH_WIDTH * y + x
                if (FONT_DEFINITION[index] == '0') {
                    continue
                }
                vertices[i++] = x.toFloat()
                vertices[i++] = y.toFloat()
                vertices[i++] = z
            }
        }
        val clean: FloatArray = Arrays.copyOfRange(vertices, 0, i)
        return Mesh(clean, GLES20.GL_POINTS)
    }
}
```

I'm sure, if you look at that FONT_DEFINITION for a few minutes, that you can figure out how it works. It's essentially a bitmap, only, I made it out of a String to make the layout clear to you. Let's take index 45, the character 'Z' and put the "bits" in order:

```kotlin
"11111" +
"00001" +
"00010" +
"00100" +
"01000" +
"10000" +
"11111";
```

Can you see the Z in there? Every '1' becomes a "pixel" (GL_POINT) in the mesh, and the '0's are ignored. If you want some exercise, try replacing the String-based FONT_DEFINITION with an Byte-array, where the 'pixels' are actual bits in memory instead of string characters. :)

Oh, one thing you should know: these meshes do *not* like being normalized. Here's what happens if you call setWidthHeight on these:

![1bb6b2a2-6dc1-4e13-bf5a-2b061bdb20a8.png](img/1bb6b2a2-6dc1-4e13-bf5a-2b061bdb20a8.png)

Look at that third string. It's supposed to look like:  `, - . : = ? [ ~`. But normalization removes all empty space around the "pixels" and pushes them towards the extreme edges of the glyph. Ergo: don't normalize your glyphs. I cheat and simply scale them slightly instead, to make them look neat.

## CREATE A TEXT-ENTITY

```kotlin
import android.opengl.Matrix
import com.ulfbenjaminsson.glasteroids.GLManager.draw

class Text(s: String, x: Float, y: Float) : GLEntity() {
    var _meshes = ArrayList<Mesh>()
    private var _spacing = GLYPH_SPACING //spacing between characters
    private var _glyphWidth = GLYPH_WIDTH.toFloat()
    private var _glyphHeight = GLYPH_HEIGHT.toFloat()
    init {
        setString(s)
        _x = x
        _y = y
        //we can't use setWidthHeight, because normalization will break
        //the layout of the pixel-font. So we resort to simply scaling the text-entity
        setScale(0.75f); //TO DO: magic value. scaling to 75%
    }

    fun setString(s: String) {
        _meshes = GLPixelFont.getString(s)
    }

    override fun render(viewportMatrix: FloatArray) {
        for (i in _meshes.indices) {
            if (_meshes[i] == BLANK_SPACE) {
                continue
            }
            Matrix.setIdentityM(modelMatrix, OFFSET) //reset model matrix
            Matrix.translateM(modelMatrix, OFFSET, _x + (_glyphWidth + _spacing) * i, _y, _depth)
            Matrix.scaleM(modelMatrix, OFFSET, _scale, _scale, 1f)
            Matrix.multiplyMM(
                viewportModelMatrix,
                OFFSET,
                viewportMatrix,
                OFFSET,
                modelMatrix,
                OFFSET
            )
            draw(_meshes[i], viewportModelMatrix, _color)
        }
    }

    fun setScale(factor: Float) {
        _scale = factor
        _spacing = GLYPH_SPACING * _scale
        _glyphWidth = GLYPH_WIDTH * _scale
        _glyphHeight = GLYPH_HEIGHT * _scale
        _height = _glyphHeight
        _width = (_glyphWidth + _spacing) * _meshes.size
    }
}
```

Then add a couple of Text-entities to our **Game class:**

```kotlin
class Game(ctx: Context, attrs: AttributeSet? = null) : GLSurfaceView(ctx, attrs),
[...]
    private val _texts = ArrayList<Text>()

    init {
[...]
        val s1 = "HELLO WORLD"
        val s2 = "0123456789"
        val s3 = ", - . : = ? [ ~"
        val s4 = "ABCDEFGHIJKLMNOPQRSTUVXYZ"
        _texts.add(Text(s1, 8f, 8f))
        _texts.add(Text(s2, 8f, 16f))
        _texts.add(Text(s3, 8f, 24f))
        _texts.add(Text(s4, 8f, 32f))

        setEGLContextClientVersion(2)
        setRenderer(this)
    }

    private fun render() {
[...]
        _player.render(_viewportMatrix)
        for (t in _texts) {
            t.render(_viewportMatrix)
        }
    }
}
```

![text02.png](img/text01.png)

Pretty neat!

Now you can try to add some performance statistics to the screen! There are a few things you might want to keep track of:

- How many update() are we able to run for each frame that we render()?
  - This only makes sense if you've decoupled the updates() from the render(), for example by [following Fix Your Timestep](https://gafferongames.com/post/fix_your_timestep/) (which I did for this game, if you're using my code you're already decoupled and ready to go)
- [How many milliseconds are we spending per frame](http://www.opengl-tutorial.org/miscellaneous/an-fps-counter/)?
- And for completion; how many frames per second is that?
