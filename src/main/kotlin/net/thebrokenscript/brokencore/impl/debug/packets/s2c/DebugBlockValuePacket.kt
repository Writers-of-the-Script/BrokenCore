package net.thebrokenscript.brokencore.impl.debug.packets.s2c

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.info.DebugBlockValue
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt

class DebugBlockValuePacket :
    StreamCodecPacket<DebugBlockValuePacket, DebugBlockValue>(DebugBlockValue.STREAM_CODEC) {
    override fun handle(data: DebugBlockValue, cx: PacketHandlerContext) {
        (cx.clientListener as? ClientPacketListenerDebugExt)?.`bc$handleDebugBlockValue`(data)
    }

    override val id: ResourceLocation = BCApi.id("debug/block_value")
}