package net.thebrokenscript.brokencore.api.render

import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.server.packs.resources.ResourceManager
import java.util.*

class LiveDepthTexture private constructor(private val target: RenderTarget) : AbstractTexture() {
    override fun getId(): Int = target.depthTextureId

    override fun load(resourceManager: ResourceManager) {}

    override fun releaseId() {}

    override fun close() {}

    companion object {
        private val views = WeakHashMap<RenderTarget, LiveDepthTexture>()

        @JvmStatic
        fun of(target: RenderTarget): LiveDepthTexture = views.getOrPut(target) { LiveDepthTexture(target) }
    }
}
