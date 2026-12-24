package net.thebrokenscript.brokencore.api.network.endec

import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.SerializationContext
import io.wispforest.endec.Serializer
import net.minecraft.core.BlockPos
import net.thebrokenscript.brokencore.api.util.ByteUtil

object BlockPosEndec : Endec<BlockPos> {
    override fun encode(
        ctx: SerializationContext,
        serializer: Serializer<*>,
        value: BlockPos
    ) = serializer.writeBytes(ctx, ByteUtil.blockPosToBytes(value))

    override fun decode(
        ctx: SerializationContext,
        deserializer: Deserializer<*>
    ) = ByteUtil.bytesToBlockPos(deserializer.readBytes(ctx))
}