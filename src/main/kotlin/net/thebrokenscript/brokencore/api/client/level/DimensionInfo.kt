package net.thebrokenscript.brokencore.api.client.level

import io.wispforest.endec.StructEndec
import io.wispforest.endec.impl.StructEndecBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.util.serde.Endecs

data class DimensionInfo(
    val from: ResourceKey<Level>,
    val to: ResourceKey<Level>
) {
    companion object {
        val ENDEC: StructEndec<DimensionInfo> =
        StructEndecBuilder.of(
        Endecs.resourceKey(Registries.DIMENSION)
        .fieldOf("from", DimensionInfo::from),
        Endecs.resourceKey(Registries.DIMENSION)
        .fieldOf("to", DimensionInfo::to),
        ::DimensionInfo
        )
    }
}
