package net.thebrokenscript.brokencore.impl.debug.packets.s2c

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubEvent
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt

class DebugEventPacket : StreamCodecPacket<DebugEventPacket, DebugSubEvent<*>>(DebugSubEvent.STREAM_CODEC) {
    override fun handle(data: DebugSubEvent<*>, cx: PacketHandlerContext) {
        (cx.clientListener as? ClientPacketListenerDebugExt)?.`bc$handleDebugEvent`(data)
    }

    override val id: ResourceLocation = BCApi.id("debug/event")
}