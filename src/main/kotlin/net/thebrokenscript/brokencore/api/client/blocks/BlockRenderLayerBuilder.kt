package net.thebrokenscript.brokencore.api.client.blocks

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Holder
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.impl.compat.sodium.BCAlphaCutoff

class BlockRenderLayerBuilder {
    var id: ResourceLocation? = null
    var uniforms = UniformsBuilder()
    var renderType: RenderType? = null
    var blocks = mutableListOf<Holder<out Block>>()
    var alphaCutoff = BCAlphaCutoff.ZERO
    var mipped = true
    var allowFragmentDiscard = false
    var translucent = false
    var masquerade: (() -> RenderType)? = null
    var masqueradePass: (() -> TerrainRenderPass)? = null
    var masqueradeShaderKey: (() -> ShaderKey)? = null
    var masqueradeShadowShaderKey: (() -> ShaderKey)? = null
    var allowIris = false
    var isOpaque = false
    var sodiumShader: ResourceLocation? = null

    var irisUsePackProgram = false

    var stateBlocks = mutableListOf<Pair<Holder<out Block>, (BlockState) -> Boolean>>()

    @Suppress("DEPRECATION")
    fun block(block: Block) = blocks.add(block.builtInRegistryHolder())
    fun block(block: Holder<out Block>) = blocks.add(block)

    @Suppress("DEPRECATION")
    fun <B : Block> block(block: B, filter: (BlockState) -> Boolean) =
        stateBlocks.add(block.builtInRegistryHolder() to filter)

    fun <B : Block> block(block: Holder<B>, filter: (BlockState) -> Boolean) =
        stateBlocks.add(block to filter)

    fun uniforms(cb: UniformsBuilder.() -> Unit) = uniforms.apply(cb)

    fun build() = run {
        require(id != null) { "id must be defined." }
        require(renderType != null) { "renderType must be defined." }
        require(!irisUsePackProgram || masqueradePass != null) { "irisUsePackProgram needs a masqueradePass." }

        this
    }

    fun info() = RenderLayerInfo(
        mipped,
        alphaCutoff,
        allowFragmentDiscard,
        translucent,
        masquerade,
        masqueradePass,
        masqueradeShaderKey,
        masqueradeShadowShaderKey,
        allowIris,
        isOpaque,
        irisUsePackProgram
    )
}
