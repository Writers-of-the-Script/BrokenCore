package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.network.ActionPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.client.OverlayLayer

class ClearOverlaysPacket : ActionPacket<ClearOverlaysPacket>() {
    override val id: ResourceLocation = BrokenCore.id("clear_overlays")

    override fun handle(cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            OverlayLayer.clearOverlays()
        }
    }
}
