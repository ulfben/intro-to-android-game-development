# Resources and Assets

[The three core concepts](https://developer.android.com/guide/components/fundamentals.html) of any Android application are the [components](https://developer.android.com/guide/components/fundamentals.html#Components), the [manifest](https://developer.android.com/guide/components/fundamentals.html#Manifest), and the [resources](https://developer.android.com/guide/components/fundamentals.html#Resources). Every Android application uses all of these, so let's make sure you have a clear overview of them all.

### Resources and Assets

Although most of your development work for an application will go into the source code, there is also the embedded content like XML layouts, icons, and text values, to name a few. This static content is either stored as resources or assets in your application's APK file. All resources belong to a certain type (such as layout, drawable, and so on), whereas assets are simply generic files stored inside your application. Most of your application's content that is not code will be represented as resources because they are tightly integrated into the Android APIs.

The resource feature in Android is one of the most powerful features of the platform from a developer's standpoint. The resources are "baked" during compilation, meaning they are compressed and packed (and optionally transcoded) to ideally suit your target platform. The compiler then generates a class named **R** that contains simple numerical identifiers to use when referencing the resources from our code.

The resource system provides so much more though. It allows you to provide multiple versions of each resource depending on screen size, localization parameters, device capabilities, and so on. The most common solution is to use the resource feature to support multiple languages by having several versions of the text strings in different files and to support various screen sizes through different layouts and icons of varying sizes.

For example; if you want to provide a high-resolution icon and background for devices with high-density displays, you can do so by storing a separate set of them in a directory named drawable-hdpi.

`res/
 drawable/
 icon.png
 background.png
 drawable-hdpi/
 icon.png
 background.png`

The **hdpi** qualifier indicates that the resources in that directory are for devices with a high-density screen. The images in each of these drawable directories are sized for a specific screen density, but the filenames are exactly the same. This way, the resource ID that you use to reference the icon.png or background.png image is always the same, but Android selects the version of each resource that best matches the current device, by comparing the device configuration information with the qualifiers in the resource directory name.

![example of layout and appearance problems that may occur when density specify resources are not provided](img/density_problem.png)

example of layout and appearance problems that may occur when density specify resources are not provided

![a layout that is designed with density specific resources](img/density_solution.png)

the same layout, but using density specific resources

The most common qualifiers are for screen rotation and size, language, and region. Android supports several [configuration qualifiers](https://developer.android.com/guide/topics/resources/providing-resources.html) and you can add multiple qualifiers to one directory name, by separating each qualifier with a dash. It's important to name the directory with the resource qualifiers in [the correct order](https://developer.android.com/guide/topics/resources/providing-resources.html#QualifierRules); otherwise, Android will ignore that directory.

### Recommended practice

When you start to define your resources in an application, you need to keep a few rules in mind.

- **Only design and develop for what you actually need** – there are a lot of different devices out there, but some exist in rare form factors that may take a lot of effort to support. The [Screen Size and Density dashboard](http://developer.android.com/resources/dashboard/screens.html) can give you information on the install base of various screen size/screen density combinations. Let those number inform your decision on what to support and what to disable.
- **Use DPs rather than Pixels** - pixels become troublesome as screen density changes. Do not hardcode pixel values in your layouts. Avoid pixels in favor of dp (density independent pixels). For in-game rendering (particularly if you are rendering into a fixed-sized buffer) this is less of a concern.
- **Pick one layout orientation as your default** – For example, instead of providing the alternate resources **layout-land** and **layout-port**, put the resources for landscape in **layout**, and the resources for portrait into **layout-port**.
- Stated more generally: **always have a default resource** for every resource type in your application. Ergo: always keep default images and icons, text strings, and layouts in a resource directory *without any qualifiers*. Doing so ensures that your application won't crash if it runs on a device with a resource qualifier that doesn't match those you've provided. The easiest way to ensure this is to start with the default resources and create the alternate versions once you know which variations you need.
- **Use resources whenever possible** and avoid hard-coded strings and values. Don't keep strings in your application's code that will be printed in the user interface; instead, externalize them by putting them in the `strings.xml` file. Values that **can** be placed in a resource file **should** be moved there.

Localization, game balancing, adding support for more languages etc. becomes much easier if everything is defined as resources from the start. Changing sizes on fonts, margins, paddings, and other properties also becomes easier if they're all defined in one place. Plus: other developers that have to work on your project will thank you for keeping all settings in the expected place. It's simply good manners. :)

Speaking expected places, here's a table outlining all the resource folders that you might use.

### Resource directories supported inside `res/`

Directory

Resource Type

`animator/`

XML files that define [property animations](https://developer.android.com/guide/topics/graphics/prop-animation.html).

`anim/`

XML files that define [tween animations](https://developer.android.com/guide/topics/graphics/view-animation.html#tween-animation). (Property animations can also be saved in this directory, but the `animator/` directory is preferred for property animations to distinguish between the two types.)

`color/`

XML files that define a state list of colors. See [Color State List Resource](https://developer.android.com/guide/topics/resources/color-list-resource.html)

`drawable/`

Bitmap files (`.png`, `.9.png`, `.jpg`, `.gif`) or XML files that are compiled into the following drawable resource subtypes:

- Bitmap files
- Nine-Patches (re-sizable bitmaps)
- State lists
- Shapes
- Animation drawables
- Other drawables

See [Drawable Resources](https://developer.android.com/guide/topics/resources/drawable-resource.html).

`mipmap/`

Drawable files for different launcher icon densities. For more information on managing launcher icons with `mipmap/` folders, see [Managing Projects Overview](https://developer.android.com/tools/projects/index.html#mipmap).

`layout/`

XML files that define a user interface layout. See [Layout Resource](https://developer.android.com/guide/topics/resources/layout-resource.html).

`menu/`

XML files that define application menus, such as an Options Menu, Context Menu, or Sub Menu. See [Menu Resource](https://developer.android.com/guide/topics/resources/menu-resource.html).

`raw/`

Arbitrary files to save in their raw form. To open these resources with a raw `InputStream`, call `Resources.openRawResource()` with the resource ID, which is `R.raw.filename`.

However, if you need access to original file names and file hierarchy, you might consider saving some resources in the `assets/` directory (instead of `res/raw/`). Files in `assets/` aren't given a resource ID, so you can read them only using `AssetManager`.

`values/`

XML files that contain simple values, such as strings, integers, and colors.

Whereas XML resource files in other `res/` subdirectories define a single resource based on the XML filename, files in the `values/` directory describe multiple resources. For a file in this directory, each child of the element defines a single resource. For example, a element creates an `R.string` resource and a element creates an `R.color` resource.

Because each resource is defined with its own XML element, you can name the file whatever you want and place different resource types in one file. However, for clarity, you might want to place unique resource types in different files. For example, here are some filename conventions for resources you can create in this directory:

- arrays.xml for resource arrays ([typed arrays](https://developer.android.com/guide/topics/resources/more-resources.html#TypedArray)).
- colors.xml for [color values](https://developer.android.com/guide/topics/resources/more-resources.html#Color)
- dimens.xml for [dimension values](https://developer.android.com/guide/topics/resources/more-resources.html#Dimension).
- strings.xml for [string values](https://developer.android.com/guide/topics/resources/string-resource.html).
- styles.xml for [styles](https://developer.android.com/guide/topics/resources/style-resource.html).

See [String Resources](https://developer.android.com/guide/topics/resources/string-resource.html), [Style Resource](https://developer.android.com/guide/topics/resources/style-resource.html), and [More Resource Types](https://developer.android.com/guide/topics/resources/more-resources.html).

`xml/`

Arbitrary XML files that can be read at runtime by calling `Resources.getXML()`. Various XML configuration files must be saved here, such as a [searchable configuration](https://developer.android.com/guide/topics/search/searchable-config.html).

`font/`

Font files with extensions such as `.ttf`, `.otf`, or `.ttc`, or XML files that include a element. For more information about fonts as resources, go to [Fonts in XML](https://developer.android.com/preview/features/fonts-in-xml.html).

### Using Assets

Until Android 2.3 the maximum limit of a resource file was 1MB! That is why you also had the option of storing arbitrary files in your project's **assets** directory. This limitation is no longer a problem, so you can now safely store arbitrary files in the **raw** resource directory. However, because the **assets** directory supports organising files in subfolders, I often prefer to use it instead of raw.

For example, we might want to add some sound effects to our games. You start by creating a directory in the assets folder named **"soundfx"** and place all your audio files for the effect there.

The following snippet shows how to use the `SoundPool` API and the `AssetManager` to load the audio files contained in the **"soundfx"** directory of your assets. Remember that you need to close the files that you open from the `AssetManager`, or your application will leak memory.

```kotlin
@Throws(IOException::class)
private fun loadSoundFX(context: Context): HashMap<String, Int> {
    val assetManager: AssetManager = context.getAssets()
    val soundEffectFiles = assetManager.list("soundfx")
    val soundEffectMap = HashMap<String, Int>()
    for (fileName in soundEffectFiles!!) {
        val fileDescriptor = assetManager.openFd("soundfx/$fileName")
        val id: Int = soundPool.load(fileDescriptor, 1)
        soundEffectMap[fileName] = id
        fileDescriptor.close()
    }
    return soundEffectMap
}
```
