package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import java.util.*

@JvmRecord
data class DebugBeeInfo(
    val hivePos: Optional<BlockPos>,
    val flowerPos: Optional<BlockPos>,
    val travelTicks: Int,
    val blacklistedHives: MutableList<BlockPos>
) {
    fun hasHive(hivePos: BlockPos): Boolean = this.hivePos.isPresent && hivePos == this.hivePos.get()

    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, DebugBeeInfo> = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional),
            DebugBeeInfo::hivePos,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs::optional),
            DebugBeeInfo::flowerPos,
            ByteBufCodecs.VAR_INT,
            DebugBeeInfo::travelTicks,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()),
            DebugBeeInfo::blacklistedHives,
            ::DebugBeeInfo
        )
    }
}
