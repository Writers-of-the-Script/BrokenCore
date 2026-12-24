package net.thebrokenscript.brokencore.api.util.math

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import io.wispforest.owo.serialization.endec.MinecraftEndecs
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f

class Transform(
    var position: Vector3f = Vector3f(),
    var rotation: Rotation = Rotation(),
) {
    fun applyTo(entity: Entity) {
        entity.setPos(Vec3(position))
        rotation.applyTo(entity)
    }

    fun copyFrom(entity: Entity) {
        position = entity.position().toVector3f()
        rotation.copyFrom(entity)
    }

    fun copy() = Transform(Vector3f(position), rotation.copy())

    companion object {
        val ENDEC: Endec<Transform> = StructEndecBuilder.of(
            MinecraftEndecs.VECTOR3F.fieldOf("position", Transform::position),
            Rotation.ENDEC.fieldOf("rotation", Transform::rotation),
            ::Transform
        )
    }
}
