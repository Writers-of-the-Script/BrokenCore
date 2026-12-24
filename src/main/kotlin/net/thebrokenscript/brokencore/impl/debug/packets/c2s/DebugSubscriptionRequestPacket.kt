package net.thebrokenscript.brokencore.impl.debug.packets.c2s

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.network.StreamCodecPacket
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerGamePacketListenerDebugExt

class DebugSubscriptionRequestPacket :
    StreamCodecPacket<DebugSubscriptionRequestPacket, MutableSet<DebugSubscription<*>>>(SET_STREAM_CODEC) {
    override fun handle(data: MutableSet<DebugSubscription<*>>, cx: PacketHandlerContext) {
        (cx.serverListener as? ServerGamePacketListenerDebugExt)?.`bc$handleDebugSubscriptionRequest`(data)
    }

    override val id: ResourceLocation = BCApi.id("debug/subscription_request")

    companion object {
        private val SET_STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, MutableSet<DebugSubscription<*>>> =
            ByteBufCodecs
                .registry(DebugRegistries.DEBUG_SUBSCRIPTION_KEY)
                .apply(ByteBufCodecs.collection(::ReferenceOpenHashSet))
    }
}