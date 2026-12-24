package net.thebrokenscript.brokencore.api.client.overlay

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import io.wispforest.owo.serialization.endec.MinecraftEndecs
import net.minecraft.resources.ResourceLocation

data class OverlayQueueInfo(val texture: ResourceLocation, val duration: Long, val delay: Long) {
    companion object {
        val ENDEC: Endec<OverlayQueueInfo> = StructEndecBuilder.of(
            MinecraftEndecs.IDENTIFIER.fieldOf("texture", OverlayQueueInfo::texture),
            Endec.LONG.fieldOf("duration", OverlayQueueInfo::duration),
            Endec.LONG.fieldOf("delay", OverlayQueueInfo::delay),
            ::OverlayQueueInfo
        )

        val LIST_ENDEC: Endec<List<OverlayQueueInfo>> = ENDEC.listOf()
    }
}
