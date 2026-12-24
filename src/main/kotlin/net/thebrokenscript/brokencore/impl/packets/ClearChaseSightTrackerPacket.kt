package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.ActionPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.registry.util.ChaseSightTracker

class ClearChaseSightTrackerPacket : ActionPacket<ClearChaseSightTrackerPacket>() {
    override fun handle(cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            ChaseSightTracker.clearAll()
        }
    }

    override val id: ResourceLocation = BCApi.id("clear_sight")
}