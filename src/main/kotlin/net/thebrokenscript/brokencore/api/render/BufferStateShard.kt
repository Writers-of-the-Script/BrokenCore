package net.thebrokenscript.brokencore.api.render

import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderStateShard
import net.minecraft.client.renderer.ShaderInstance
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL30

class BufferStateShard private constructor(
    name: String,
    private val holder: Holder,
    clear: Boolean,
) : RenderStateShard.OutputStateShard(
    name,
    {
        holder.previousFbo = currentFbo()
        holder.get()?.let { buffer ->
            if (clear) buffer.clear(Minecraft.ON_OSX)
            buffer.bindWrite(false)
        }
    },
    {
        if (holder.getIfCreated() != null) {
            bindFbo(holder.previousFbo)
        }
    },
) {
    constructor(name: String, buffer: TextureTarget, clear: Boolean = true) :
        this(name, Holder.Provided(buffer), clear)

    constructor(name: String, clear: Boolean = true) :
        this(name, Holder.Lazy(), clear) {
        shards += { w, h -> holder.resize(w, h) }
    }

    fun setDiffuseSampler(name: String, shaderInstance: ShaderInstance) {
        shaderInstance.setSampler(name, requireBuffer())
    }

    fun setDepthSampler(name: String, shaderInstance: ShaderInstance) {
        shaderInstance.setSampler(name, LiveDepthTexture.of(requireBuffer()))
    }

    fun textureId() = requireBuffer().colorTextureId
    fun depthId() = requireBuffer().depthTextureId

    private fun requireBuffer(): TextureTarget =
        checkNotNull(holder.get()) { "BufferStateShard has no buffer (datagen?)" }

    private sealed class Holder {
        var previousFbo = 0

        abstract fun get(): TextureTarget?
        abstract fun getIfCreated(): TextureTarget?
        open fun resize(w: Int, h: Int) {}

        class Provided(private val target: TextureTarget) : Holder() {
            override fun get() = target
            override fun getIfCreated() = target
        }

        class Lazy : Holder() {
            private var target: TextureTarget? = null

            override fun get(): TextureTarget? {
                if (PlatformUtil.isDataGen()) return null

                val main = MC.mainRenderTarget
                val w = main.width
                val h = main.height

                target?.let { t ->
                    if ((t.width != w || t.height != h) && w > 0 && h > 0) {
                        preservingFbo { t.resize(w, h, Minecraft.ON_OSX) }
                    }
                    return t
                }

                return preservingFbo { TextureTarget(w, h, true, Minecraft.ON_OSX) }
                    .also { target = it }
            }

            override fun getIfCreated() = target

            override fun resize(w: Int, h: Int) {
                if (w > 0 && h > 0) target?.let { t -> preservingFbo { t.resize(w, h, Minecraft.ON_OSX) } }
            }
        }
    }

    @ForceRuntimeInit
    companion object {
        @get:JvmName("getShards")
        internal val shards = mutableListOf<(w: Int, h: Int) -> Unit>()

        private fun currentFbo(): Int = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING)

        private fun bindFbo(id: Int) = GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, id)

        private inline fun <T> preservingFbo(block: () -> T): T {
            val prev = currentFbo()
            return block().also { bindFbo(prev) }
        }
    }
}