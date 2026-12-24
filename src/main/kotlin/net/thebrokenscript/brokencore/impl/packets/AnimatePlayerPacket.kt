package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.registry.handlers.ClientPlayerAnimationHandler
import net.thebrokenscript.brokencore.impl.BrokenCore

class AnimatePlayerPacket : EndecPacket<AnimatePlayerPacket, AnimatePlayerEndecData>(AnimatePlayerEndecData.ENDEC) {
    override val id: ResourceLocation = BrokenCore.id("animate_player")

    override fun handle(data: AnimatePlayerEndecData, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return
        cx.enqueueWork { ClientPlayerAnimationHandler.trigger(data) }
    }
}