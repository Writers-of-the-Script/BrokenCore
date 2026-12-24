package net.thebrokenscript.brokencore.api.client.shader

import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.profiling.ProfilerFiller
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor

enum class ShaderStage { LEVEL, WORLD, OVERLAY }

/**
 * Manages post-processing shaders in the game.
 */
object PostShaderManager : Iterable<PostChain> {
    private val postShaders = mutableSetOf<PostShader>()

    // DO NOT CHANGE, THIS FOR INTERNAL USE ONLY BETWEEN BROKEN CORE AND PORTALS
    @JvmField
    var suppress: () -> Boolean = { false }

    fun register(id: ResourceLocation, enabled: Boolean = true, stage: ShaderStage = ShaderStage.WORLD) {
        postShaders.add(PostShader(id, enabled, stage))
    }

    fun forStage(stage: ShaderStage): Iterable<PostChain> {
        if (suppress()) return emptyList()
        return postShaders.asSequence().filter { it.enabled && it.stage == stage }.map { it.chain }.asIterable()
    }

    // lazy iterator, chains will be resolved when iterated.
    override fun iterator(): Iterator<PostChain> = forStage(ShaderStage.WORLD).iterator()

    fun get(id: ResourceLocation): PostChain? = postShaders.firstOrNull { it.id == id }?.chain

    fun setEnabled(id: ResourceLocation, enabled: Boolean) {
        val shader = postShaders.firstOrNull { it.id == id } ?: error("Shader with ID $id not found")
        shader.enabled = enabled
    }

    fun invalidateAll() {
        for (shader in postShaders) shader.invalidate()
    }

    fun ids(): Set<ResourceLocation> = postShaders.map { it.id }.toSet()

    private class PostShader(
        val id: ResourceLocation, var enabled: Boolean, val stage: ShaderStage
    ) {
        private var cached: PostChain? = null
        private var screen: RenderTarget? = null
        private var width = -1
        private var height = -1

        val chain: PostChain
            get() {
                val chain = cached ?: create().also { cached = it }
                val target = screen!!
                if (target.width != width || target.height != height) {
                    if (target.width > 0 && target.height > 0) {
                        chain.resize(target.width, target.height)
                        width = target.width
                        height = target.height
                    }
                }
                return chain
            }

        fun invalidate() {
            cached?.close()
            cached = null
            screen = null
            width = -1
            height = -1
        }

        private fun create(): PostChain {
            val mc = Minecraft.getInstance()
            val target = mc.mainRenderTarget
            screen = target
            return PostChain(mc.textureManager, mc.resourceManager, target, id)
        }
    }

    object PostShaderReloadListener : PreparableReloadListener {

        private val subs = mutableListOf<() -> Unit>()

        fun subscribe(func: () -> Unit) {
            subs.add(func)
        }

        override fun reload(
            preparationBarrier: PreparableReloadListener.PreparationBarrier,
            resourceManager: ResourceManager,
            prepareProfiler: ProfilerFiller,
            applyProfiler: ProfilerFiller,
            backgroundExecutor: Executor,
            gameExecutor: Executor
        ): CompletableFuture<Void> {
            return CompletableFuture
                .supplyAsync({ }, backgroundExecutor)
                .thenCompose(preparationBarrier::wait)
                .thenAcceptAsync({
                    invalidateAll()
                    subs.forEach {
                        it()
                    }
                }, gameExecutor)
        }
    }
}