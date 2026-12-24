package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.overlay.OverlayInfo
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.client.OverlayLayer

class ShowOverlayPacket : EndecPacket<ShowOverlayPacket, OverlayInfo>(OverlayInfo.ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("show_overlay")

    fun of(texture: ResourceLocation, duration: Long): ShowOverlayPacket = of(OverlayInfo(texture, duration))

    override fun handle(data: OverlayInfo, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            OverlayLayer.activateOverlay(data.texture, data.duration)
        }
    }
}
