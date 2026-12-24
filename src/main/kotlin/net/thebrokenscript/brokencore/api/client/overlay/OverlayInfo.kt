package net.thebrokenscript.brokencore.api.client.overlay

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import io.wispforest.owo.serialization.endec.MinecraftEndecs
import net.minecraft.resources.ResourceLocation

class OverlayInfo(
    /**
     * The texture to display.
     */
    val texture: ResourceLocation,

    /**
     * The length of time (in ticks) to display the overlay for.
     */
    val duration: Long
) {
    companion object {
        val ENDEC: Endec<OverlayInfo> = StructEndecBuilder.of(
            MinecraftEndecs.IDENTIFIER.fieldOf("texture", OverlayInfo::texture),
            Endec.LONG.fieldOf("duration", OverlayInfo::duration),
            ::OverlayInfo
        )
    }
}
