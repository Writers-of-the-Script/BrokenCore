package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs


@JvmRecord
data class DebugStructureInfo(val boundingBox: BoundingBox, val pieces: MutableList<Piece>) {
    @JvmRecord
    data class Piece(val boundingBox: BoundingBox, val isStart: Boolean) {
        companion object {
            val STREAM_CODEC: StreamCodec<ByteBuf, Piece> = StreamCodec.composite(
                ExtraStreamCodecs.BOUNDING_BOX, Piece::boundingBox, ByteBufCodecs.BOOL, Piece::isStart, ::Piece
            )
        }
    }

    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, DebugStructureInfo> = StreamCodec.composite(
            ExtraStreamCodecs.BOUNDING_BOX,
            DebugStructureInfo::boundingBox,
            Piece.STREAM_CODEC.apply(ByteBufCodecs.list()),
            DebugStructureInfo::pieces,
            ::DebugStructureInfo
        )
    }
}