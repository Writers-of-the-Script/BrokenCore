package net.thebrokenscript.brokencore.api.registry.handlers

import net.thebrokenscript.brokencore.api.client.level.DimensionInfo
import net.thebrokenscript.brokencore.api.dsl.trySendCustomPacket
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.registry.BCPackets

@ForceRuntimeInit
@Suppress("unused")
object UpdateClientDimensionHandler {
    init {
        PlayerEvents.CHANGE_DIMENSION.on {
            player.trySendCustomPacket(BCPackets.CHANGE_DIMENSION_CLIENT_PACKET.of(DimensionInfo(from, to)))
        }
    }
}