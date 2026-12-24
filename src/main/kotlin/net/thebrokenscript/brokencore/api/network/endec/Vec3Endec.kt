package net.thebrokenscript.brokencore.api.network.endec

import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.SerializationContext
import io.wispforest.endec.Serializer
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.util.ByteUtil

object Vec3Endec : Endec<Vec3> {
    override fun encode(
        ctx: SerializationContext,
        serializer: Serializer<*>,
        value: Vec3
    ) = serializer.writeBytes(ctx, ByteUtil.vec3ToBytes(value))

    override fun decode(
        ctx: SerializationContext,
        deserializer: Deserializer<*>
    ) = ByteUtil.bytesToVec3(deserializer.readBytes(ctx))
}