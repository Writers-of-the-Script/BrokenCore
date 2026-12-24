package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.overlay.OverlayQueueInfo
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.client.BCClient
import net.thebrokenscript.brokencore.impl.client.OverlayLayer

class OverlayQueuePacket : EndecPacket<OverlayQueuePacket, List<OverlayQueueInfo>>(OverlayQueueInfo.LIST_ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("overlay_queue")

    override fun handle(data: List<OverlayQueueInfo>, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            for (item in data) {
                BCClient.queue.add(item.delay) {
                    OverlayLayer.activateOverlay(item.texture, item.duration)
                }
            }
        }
    }
}
