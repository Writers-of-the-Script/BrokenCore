package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.core.BlockPos
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubUpdate

@JvmRecord
data class DebugBlockValue(
    val blockPos: BlockPos,
    val update: DebugSubUpdate<*>,
) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugBlockValue> = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            DebugBlockValue::blockPos,
            DebugSubUpdate.STREAM_CODEC,
            DebugBlockValue::update,
            ::DebugBlockValue
        )
    }
}