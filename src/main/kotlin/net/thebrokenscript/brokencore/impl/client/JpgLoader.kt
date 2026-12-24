package net.thebrokenscript.brokencore.impl.client

import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.platform.TextureUtil
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.thebrokenscript.brokencore.api.dsl.MC
import java.awt.image.BufferedImage
import java.io.FileNotFoundException
import java.io.InputStream
import javax.imageio.ImageIO

class JpgLoader(private val location: ResourceLocation): AbstractTexture() {
    //fuck you for making me do this mojang
    //die so hard
    override fun load(manager: ResourceManager) {
        val resource = manager.getResource(location).orElseThrow {
            FileNotFoundException("Could not find texture: $location")
        }

        resource.open().use { stream ->
            uploadFromStream(stream)
        }
    }

    private fun uploadFromStream(stream: InputStream) {
        val image: BufferedImage = ImageIO.read(stream)
        val width = image.width
        val height = image.height

        val nativeImage = NativeImage(NativeImage.Format.RGBA, width, height, false)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val argb = image.getRGB(x,y)
                val a = (argb shr 24) and 0xFF
                val r = (argb shr 16) and 0xFF
                val g = (argb shr 8) and 0xFF
                val b = argb and 0xFF
                val abgr = (a shl 24) or (b shl 16) or (g shl 8) or r
                nativeImage.setPixelRGBA(x, y, abgr)


            }
        }

        TextureUtil.prepareImage(this.getId(), width, height)
        nativeImage.upload(0,0,0,false)
        nativeImage.close()
    }

    companion object {
        @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        @JvmName("resourceloadJpg")
        fun loadJpg(location: ResourceLocation) {
            val manager = MC.textureManager
            if (manager.getTexture(location, null) == null) {
                manager.register(location, JpgLoader(location))
            }
        }

        fun ResourceLocation.loadJpg() = loadJpg(this)
    }
}