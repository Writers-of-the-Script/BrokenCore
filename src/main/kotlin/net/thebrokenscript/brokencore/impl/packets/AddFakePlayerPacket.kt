package net.thebrokenscript.brokencore.impl.packets

import com.mojang.authlib.GameProfile
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi.id
import net.thebrokenscript.brokencore.api.entity.fake_player.ClientCustomPlayerManager
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.util.SupportEndecs

class AddFakePlayerPacket : EndecPacket<AddFakePlayerPacket, GameProfile>(SupportEndecs.GAME_PROFILE) {
    override val id: ResourceLocation = id("add_fake_player")

    override fun handle(
        data: GameProfile, cx: PacketHandlerContext
    ) {
        if (!cx.isClientbound) return

        cx.enqueueWork {
            ClientCustomPlayerManager.add(data)
        }
    }
}
