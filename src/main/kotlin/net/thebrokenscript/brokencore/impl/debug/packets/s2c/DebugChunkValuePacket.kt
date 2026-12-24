package net.thebrokenscript.brokencore.impl.debug.packets.s2c

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.info.DebugChunkValue
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt

class DebugChunkValuePacket : StreamCodecPacket<DebugChunkValuePacket, DebugChunkValue>(DebugChunkValue.STREAM_CODEC) {
    override fun handle(data: DebugChunkValue, cx: PacketHandlerContext) {
        (cx.clientListener as? ClientPacketListenerDebugExt)?.`bc$handleDebugChunkValue`(data)
    }

    override val id: ResourceLocation = BCApi.id("debug/chunk_value")
}