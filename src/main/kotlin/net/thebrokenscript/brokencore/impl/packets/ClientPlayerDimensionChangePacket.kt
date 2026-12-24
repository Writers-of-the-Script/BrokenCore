package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.event.ClientPlayerEvents
import net.thebrokenscript.brokencore.api.client.level.DimensionInfo
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.call
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore

class ClientPlayerDimensionChangePacket :
    EndecPacket<ClientPlayerDimensionChangePacket, DimensionInfo>(DimensionInfo.ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("client_player_dimension_change")

    override fun handle(
        data: DimensionInfo, cx: PacketHandlerContext
    ) {
        if (cx.isClientbound) {
            cx.enqueueWork {
                ClientPlayerEvents.CHANGE_DIMENSION.call(
                    ClientPlayerEvents.ChangeDimensionClient(
                        cx.player as LocalPlayer, data.from, data.to
                    )
                )
            }
        }
    }
}