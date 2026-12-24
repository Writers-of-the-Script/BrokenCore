package net.thebrokenscript.brokencore.api.window

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import org.joml.Vector2i
import org.joml.Vector4i
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import java.io.IOException
import java.nio.file.StandardOpenOption
import javax.imageio.ImageIO
import kotlin.io.path.inputStream

open class TextureWindow(path: ResourceLocation) : AbstractWindow() {
    var path = path
        set(v) {

            field = v
            image = ImageIO.read(
                (PlatformUtil.getFile(v) ?: throw IOException("No image at $path")).inputStream(
                    StandardOpenOption.READ
                )
            )
            update()
        }
    var image: BufferedImage
    private var drawCheck = false

    var uMin = 0; set(v) {val prev = field; field = v; if (!drawCheck && prev != v) update()}
    var vMin = 0; set(v) {val prev = field; field = v; if (!drawCheck && prev != v) update()}
    var uMax: Int = 0; set(v) {val prev = field; field = v; if (!drawCheck && prev != v) update()}
    var vMax: Int = 0; set(v) {val prev = field; field = v; if (!drawCheck && prev != v) update()}
    var uvMin: Vector2i
        set(v) {
            drawCheck = true
            uMin = v.x
            vMin = v.y
            drawCheck = false
        }
        get() = Vector2i(uMin, vMin)
    var uvMax: Vector2i
        set(v) {
            drawCheck = true
            uMax = v.x
            vMax = v.y
            drawCheck = false
        }
        get() = Vector2i(uMax, vMax)
    var uv: Vector4i
        set(v) {
            drawCheck = true
            uMin = v.x
            vMin = v.y
            uMax = v.z
            vMax = v.w
            drawCheck = false
        }
        get() = Vector4i(uMin, vMin, uMax, vMax)

    init {
        isUndecorated = true
        background = Color(0, 0, 0, 0)
        image = ImageIO.read(
            (PlatformUtil.getFile(path) ?: throw IOException("No image at $path")).inputStream(
                StandardOpenOption.READ
            )
        )
        hasAlpha = image.colorModel.hasAlpha()

        w = image.width
        h = image.height
        uMax = image.width
        vMax = image.height
        update()
    }

    override fun postInit() {
        update()
    }

    override fun onPaint(graphics2D: Graphics2D) {
        graphics2D.drawImage(image, 0, 0, w, h, uMin, vMin, uMax, vMax, null)
    }
}