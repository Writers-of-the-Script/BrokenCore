package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy

enum class DebugEntityBlockIntersection(val id: Int, val color: Int) {
    IN_BLOCK(0, 0x6000FF00), IN_FLUID(1, 0x600000FF), IN_AIR(2, 0x60333333);

    companion object {
        private val BY_ID =
            ByIdMap.continuous(DebugEntityBlockIntersection::id, entries.toTypedArray(), OutOfBoundsStrategy.ZERO)

        val STREAM_CODEC: StreamCodec<ByteBuf, DebugEntityBlockIntersection> =
            ByteBufCodecs.idMapper(BY_ID, DebugEntityBlockIntersection::id)
    }
}
