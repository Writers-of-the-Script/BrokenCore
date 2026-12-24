package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.StreamCodec


@JvmRecord
data class GameTestHighlightPos(
    val absolutePos: BlockPos,
    val relativePos: BlockPos,
) {
    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, GameTestHighlightPos> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            GameTestHighlightPos::absolutePos,
            BlockPos.STREAM_CODEC,
            GameTestHighlightPos::relativePos,
            ::GameTestHighlightPos
        )
    }
}
