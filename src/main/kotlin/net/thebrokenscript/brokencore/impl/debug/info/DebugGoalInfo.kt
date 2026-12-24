package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

@JvmRecord
data class DebugGoalInfo(val goals: List<DebugGoal>) {
    @JvmRecord
    data class DebugGoal(val priority: Int, val isRunning: Boolean, val name: String) {
        companion object {
            val STREAM_CODEC: StreamCodec<ByteBuf, DebugGoal> = StreamCodec.composite(
                ByteBufCodecs.VAR_INT,
                DebugGoal::priority,
                ByteBufCodecs.BOOL,
                DebugGoal::isRunning,
                ByteBufCodecs.stringUtf8(255),
                DebugGoal::name,
                ::DebugGoal
            )
        }
    }

    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, DebugGoalInfo> = StreamCodec.composite(
            DebugGoal.STREAM_CODEC.apply(ByteBufCodecs.list()), DebugGoalInfo::goals, ::DebugGoalInfo
        )
    }
}
