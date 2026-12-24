package net.thebrokenscript.brokencore.impl.packets

import net.thebrokenscript.brokencore.api.learner.util.PlayerBase
import net.thebrokenscript.brokencore.api.network.ActionPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.impl.BrokenCore

class ClearPlayerBaseDataPacket : ActionPacket<ClearPlayerBaseDataPacket>() {
    override val id = BrokenCore.id("player_base_clear")
    override fun handle(cx: PacketHandlerContext) {
        if (!cx.isServerbound) PlayerBase.clientBaseObjectDisplay = null
    }
}