package net.thebrokenscript.brokencore.impl.packets

import io.wispforest.endec.Endec
import net.minecraft.client.player.LocalPlayer
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.dsl.changeFirstPersonModel
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext

class BodyVisibilityPacket: EndecPacket<BodyVisibilityPacket, Boolean>(Endec.BOOLEAN) {
    override fun handle(data: Boolean, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            val player = cx.player as? LocalPlayer ?: return@enqueueWork

            player.changeFirstPersonModel(data)
        }
    }

    override val id: ResourceLocation = BCApi.id("change_body_vis")
}