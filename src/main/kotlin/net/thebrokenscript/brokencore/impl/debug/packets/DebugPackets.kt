package net.thebrokenscript.brokencore.impl.debug.packets

import net.thebrokenscript.brokencore.api.network.PacketInitializer
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.debug.packets.c2s.DebugSubscriptionRequestPacket
import net.thebrokenscript.brokencore.impl.debug.packets.s2c.*

@ForceRuntimeInit
object DebugPackets : PacketInitializer() {
    @JvmField
    val S2C_BLOCK_VALUE = register(DebugBlockValuePacket())

    @JvmField
    val S2C_CHUNK_VALUE = register(DebugChunkValuePacket())

    @JvmField
    val S2C_ENTITY_VALUE = register(DebugEntityValuePacket())

    @JvmField
    val S2C_EVENT = register(DebugEventPacket())

    @JvmField
    val S2C_GAME_TEST_HIGHLIGHT_POS = register(GameTestHighlightPosPacket())

    @JvmField
    val C2S_SUBSCRIPTION_REQUEST = register(DebugSubscriptionRequestPacket())
}
