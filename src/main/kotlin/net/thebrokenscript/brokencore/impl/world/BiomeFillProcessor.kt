package net.thebrokenscript.brokencore.impl.world

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.PrimitiveCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
import net.thebrokenscript.brokencore.api.dsl.expand
import net.thebrokenscript.brokencore.api.dsl.fillBiome
import net.thebrokenscript.brokencore.api.dsl.maxPos
import net.thebrokenscript.brokencore.api.dsl.minPos
import net.thebrokenscript.brokencore.impl.registry.BCStructureProcessors

class BiomeFillProcessor(val biome: ResourceKey<Biome>, val range: Int) : StructureProcessor() {
    override fun finalizeProcessing(
        serverLevel: ServerLevelAccessor,
        offset: BlockPos,
        pos: BlockPos,
        originalBlockInfos: List<StructureTemplate.StructureBlockInfo?>,
        processedBlockInfos: List<StructureTemplate.StructureBlockInfo?>,
        settings: StructurePlaceSettings
    ): List<StructureTemplate.StructureBlockInfo?> {
        val ret = super.finalizeProcessing(serverLevel, offset, pos, originalBlockInfos, processedBlockInfos, settings)
        val level = serverLevel.level
        val box = settings.boundingBox?.expand(range)

        if (box != null) {
            level.fillBiome(box.minPos, box.maxPos.subtract(BlockPos(1, 1, 1)), biome)
        }

        return ret
    }

    override fun getType(): StructureProcessorType<BiomeFillProcessor> = BCStructureProcessors.BIOME_FILL.get()

    companion object {
        val CODEC: MapCodec<BiomeFillProcessor> = RecordCodecBuilder.mapCodec { obj ->
            obj
                .group(
                    ResourceKey.codec(Registries.BIOME).fieldOf("biome").forGetter { it.biome },
                    PrimitiveCodec.INT.fieldOf("range").forGetter { it.range })
                .apply(obj) { biome, range -> BiomeFillProcessor(biome, range) }
        }
    }
}