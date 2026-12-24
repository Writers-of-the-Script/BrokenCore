package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.pathfinder.Path
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs

@JvmRecord
data class DebugPathInfo(val path: Path, val maxNodeDistance: Float) {
    companion object {
        val STREAM_CODEC: StreamCodec<FriendlyByteBuf, DebugPathInfo> = StreamCodec.composite(
            ExtraStreamCodecs.PATH_DEBUG,
            DebugPathInfo::path,
            ByteBufCodecs.FLOAT,
            DebugPathInfo::maxNodeDistance,
            ::DebugPathInfo
        )
    }
}
