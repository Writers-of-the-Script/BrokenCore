package net.thebrokenscript.brokencore.impl.packets

import io.wispforest.endec.impl.BuiltInEndecs
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi.id
import net.thebrokenscript.brokencore.api.entity.fake_player.ClientCustomPlayerManager
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import java.util.*

class RemoveFakePlayerPacket : EndecPacket<RemoveFakePlayerPacket, UUID>(BuiltInEndecs.UUID) {
    override val id: ResourceLocation = id("remove_fake_player")

    override fun handle(data: UUID, cx: PacketHandlerContext) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            ClientCustomPlayerManager.remove(data)
        }
    }
}