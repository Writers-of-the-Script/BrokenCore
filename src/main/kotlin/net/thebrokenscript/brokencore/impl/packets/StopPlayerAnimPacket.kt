package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.registry.handlers.ClientPlayerAnimationHandler

class StopPlayerAnimPacket : EndecPacket<StopPlayerAnimPacket, StopPlayerAnimEndecData>(StopPlayerAnimEndecData.ENDEC) {
    override fun handle(
        data: StopPlayerAnimEndecData,
        cx: PacketHandlerContext
    ) {
        if (!cx.isClientbound) return

        cx.enqueueWork { ClientPlayerAnimationHandler.stopAll(data.playerUUID) }
    }

    override val id: ResourceLocation = BCApi.id("stop_player_anim")
}