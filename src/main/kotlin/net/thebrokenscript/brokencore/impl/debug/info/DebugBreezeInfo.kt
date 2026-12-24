package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import java.util.*

@JvmRecord
data class DebugBreezeInfo(val attackTarget: Optional<Int>, val jumpTarget: Optional<BlockPos>) {
    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, DebugBreezeInfo> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs::optional),
            DebugBreezeInfo::attackTarget,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional),
            DebugBreezeInfo::jumpTarget,
            ::DebugBreezeInfo
        )
    }
}