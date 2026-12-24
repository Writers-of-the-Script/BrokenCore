package net.thebrokenscript.brokencore.api.network.endec

import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.SerializationContext
import io.wispforest.endec.Serializer
import net.minecraft.core.Vec3i
import net.thebrokenscript.brokencore.api.util.ByteUtil

object Vec3iEndec : Endec<Vec3i> {
    override fun encode(
        ctx: SerializationContext,
        serializer: Serializer<*>,
        value: Vec3i
    ) = serializer.writeBytes(ctx, ByteUtil.vec3iToBytes(value))

    override fun decode(
        ctx: SerializationContext,
        deserializer: Deserializer<*>
    ) = ByteUtil.bytesToVec3i(deserializer.readBytes(ctx))
}