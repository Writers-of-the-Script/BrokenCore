package net.thebrokenscript.brokencore.impl.packets

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.thebrokenscript.brokencore.api.learner.util.PlayerBase
import net.thebrokenscript.brokencore.api.network.EndecPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs
import net.thebrokenscript.brokencore.impl.BrokenCore

class SendPlayerBaseDataPacket : EndecPacket<SendPlayerBaseDataPacket, CompoundTag>(ExtraEndecs.COMPOUND_TAG) {
    override val id = BrokenCore.id("player_base_data")
    override fun handle(
        data: CompoundTag,
        cx: PacketHandlerContext
    ) {
        if (!cx.isClientbound) return
        cx.enqueueWork {
            val base = data.getList("b", Tag.TAG_COMPOUND.toInt())
            val uuid = data.getUUID("u")
            PlayerBase.clientBaseObjects[uuid] = PlayerBase.fromNbt(base)
            PlayerBase.clientBaseObjectDisplay = uuid
        }
    }
}