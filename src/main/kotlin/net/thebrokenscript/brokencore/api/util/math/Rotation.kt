package net.thebrokenscript.brokencore.api.util.math

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.minecraft.world.entity.Entity

class Rotation(var pitch: Float = 0f, var yaw: Float = 0f) {
    fun applyTo(entity: Entity) {
        entity.xRot = pitch
        entity.yRot = yaw
    }

    fun copyFrom(entity: Entity) {
        pitch = entity.xRot
        yaw = entity.yRot
    }

    fun copy() = Rotation(pitch, yaw)

    companion object {
        val ENDEC: Endec<Rotation> = StructEndecBuilder.of(
            Endec.FLOAT.fieldOf("pitch", Rotation::pitch),
            Endec.FLOAT.fieldOf("yaw", Rotation::yaw),
            ::Rotation
        )
    }
}
