package net.thebrokenscript.brokencore.neoforge

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ServerGamePacketListener
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.network.PacketDistributor
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.network.handling.IPayloadContext
import net.neoforged.neoforge.network.registration.PayloadRegistrar
import net.thebrokenscript.brokencore.api.network.BasePacket
import net.thebrokenscript.brokencore.api.network.PacketDirection
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.platform.PlatformNetworking


class PlatformNetworkingImpl : PlatformNetworking {
    override fun sendToAllPlayers(packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PacketDistributor.sendToAllPlayers(packet, *packets)

    override fun sendToPlayer(player: ServerPlayer, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PacketDistributor.sendToPlayer(player, packet, *packets)

    override fun sendToPlayersInLevel(
        level: ServerLevel, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) = PacketDistributor.sendToPlayersInDimension(level, packet, *packets)

    override fun sendToPlayersTrackingEntityAndSelf(
        entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) = PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, packet, *packets)

    override fun sendToPlayersTrackingEntity(
        entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) = PacketDistributor.sendToPlayersTrackingEntity(entity, packet, *packets)

    override fun sendToServer(packet: CustomPacketPayload) = PacketDistributor.sendToServer(packet)

    override fun isClient(): Boolean = FMLEnvironment.dist.isClient

    private fun wrapContext(cx: IPayloadContext): PacketHandlerContext {
        val dir = when {
            cx.flow().isClientbound -> PacketDirection.CLIENTBOUND
            cx.flow().isServerbound -> PacketDirection.SERVERBOUND
            else -> throw IllegalArgumentException("Could not determine direction of packet!")
        }

        return PacketHandlerContext(
            playerOrNull(cx),
            dir,
            cx::enqueueWork,
            cx.listener() as? ClientGamePacketListener,
            cx.listener() as? ServerGamePacketListener
        )
    }

    private fun playerOrNull(cx: IPayloadContext): Player? {
        if (cx.protocol().isConfiguration) return null
        return try {
            cx.player()
        } catch (_: UnsupportedOperationException) {
            null
        }
    }

    override fun <P : BasePacket<P>> registerPacket(packet: P): P {
        PlatformNetworkingEvents.registrationQueue.add {
            it.playBidirectional(packet.type(), packet.streamCodec()) { received, cx ->
                received.handle(received, wrapContext(cx))
            }
        }

        return packet
    }
}

@EventBusSubscriber
object PlatformNetworkingEvents {
    internal val registrationQueue = mutableListOf<(PayloadRegistrar) -> Unit>()

    @JvmStatic
    @SubscribeEvent
    fun register(event: RegisterPayloadHandlersEvent) {
        val registrar = event.registrar("1")

        for (func in registrationQueue) func(registrar)
    }
}
