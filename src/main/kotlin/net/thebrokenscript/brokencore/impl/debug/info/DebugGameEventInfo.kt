package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs

@JvmRecord
data class DebugGameEventInfo(val event: Holder<GameEvent>, val pos: Vec3) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugGameEventInfo> = StreamCodec.composite(
            ByteBufCodecs.holderRegistry(Registries.GAME_EVENT),
            DebugGameEventInfo::event,
            ExtraStreamCodecs.VEC3,
            DebugGameEventInfo::pos,
            ::DebugGameEventInfo
        )
    }
}
