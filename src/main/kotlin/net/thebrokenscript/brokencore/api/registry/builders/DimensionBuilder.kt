package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.ChunkGenerator
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.dimension.LevelStem
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.DynamicContext
import net.thebrokenscript.brokencore.api.registry.objects.DynamicEntry

/**
 * DSL for a dimension ([LevelStem]), registered at runtime (no JSON).
 */
class DimensionBuilder internal constructor(private val reg: BrokenReg, val name: String) {
    private var typeKey: ResourceKey<DimensionType>? = null
    private var generatorFactory: ((DynamicContext) -> ChunkGenerator)? = null

    fun type(key: ResourceKey<DimensionType>) {
        typeKey = key
    }

    fun type(entry: DynamicEntry<DimensionType>) = type(entry.key)

    /**
     * Creates the chunk generator. Runs on every world load.
     */
    fun generator(factory: (DynamicContext) -> ChunkGenerator) {
        generatorFactory = factory
    }

    internal fun register(): ResourceKey<Level> {
        val type = checkNotNull(typeKey) { "Dimension '${reg.id(name)}' has no type" }
        val generator = checkNotNull(generatorFactory) { "Dimension '${reg.id(name)}' has no generator" }

        reg.dynamic(Registries.LEVEL_STEM, name) { ctx -> LevelStem(ctx.holder(type), generator(ctx)) }
        return ResourceKey.create(Registries.DIMENSION, reg.id(name))
    }
}
