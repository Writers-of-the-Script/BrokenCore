package net.thebrokenscript.brokencore.impl.debug.packets.s2c

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityValue
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt

class DebugEntityValuePacket :
    StreamCodecPacket<DebugEntityValuePacket, DebugEntityValue>(DebugEntityValue.STREAM_CODEC) {
    override fun handle(data: DebugEntityValue, cx: PacketHandlerContext) {
        (cx.clientListener as? ClientPacketListenerDebugExt)?.`bc$handleDebugEntityValue`(data)
    }

    override val id: ResourceLocation = BCApi.id("debug/entity_value")
}