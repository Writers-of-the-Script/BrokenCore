package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry
import net.thebrokenscript.brokencore.impl.world.BiomeFillProcessor
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@Suppress("JoinDeclarationAndAssignment")
@ForceRuntimeInit
object BCStructureProcessors {
    @JvmField
    val BIOME_FILL: RegistryEntry<StructureProcessorType<*>, StructureProcessorType<BiomeFillProcessor>>

    init { // keep like this
        BIOME_FILL = BCReg.structureProcessorEntry("biome_fill", BiomeFillProcessor.CODEC)
    }
}