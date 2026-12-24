@file:JvmName("DirectionUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.Direction
import net.minecraft.data.models.blockstates.VariantProperties
import net.minecraft.world.level.block.PipeBlock
import org.joml.Math
import org.joml.Quaternionf
import org.joml.Vector3f

private val dirAxisRotations = arrayOf( // in clockwise order
    arrayOf(
        // x
        Direction.UP,
        Direction.NORTH,
        Direction.DOWN,
        Direction.SOUTH,
    ), arrayOf(
        // y
        Direction.NORTH,
        Direction.EAST,
        Direction.SOUTH,
        Direction.WEST,
    ), arrayOf(
        // z
        Direction.UP,
        Direction.EAST,
        Direction.DOWN,
        Direction.WEST,
    )
)


val Direction.blockProp get() = PipeBlock.PROPERTY_BY_DIRECTION[this]!!

val Direction.blockRot
    get() = when (this) {
        Direction.NORTH -> VariantProperties.Rotation.R0
        Direction.EAST -> VariantProperties.Rotation.R90
        Direction.SOUTH -> VariantProperties.Rotation.R180
        Direction.WEST -> VariantProperties.Rotation.R270
        Direction.UP -> VariantProperties.Rotation.R270
        Direction.DOWN -> VariantProperties.Rotation.R90
    }

val Direction.isPositive get() = this != Direction.DOWN && this != Direction.NORTH && this != Direction.WEST

val Direction.quaternion: Quaternionf
    get() = when (this) {
        Direction.NORTH -> Quaternionf(-1f, 0f, 0f, 1f)
        Direction.EAST -> Quaternionf(0f, 0f, -1f, 1f)
        Direction.SOUTH -> Quaternionf(1f, 0f, 0f, 1f)
        Direction.WEST -> Quaternionf(0f, 0f, 1f, 1f)
        Direction.UP -> Quaternionf(0f, 1f, 0f, 1f)
        Direction.DOWN -> Quaternionf(0f, 1f, 0f, 1f).rotateX(Math.toRadians(180f))
    }


val Direction.Axis.orthogonalDirections
    get() = when (this) {
        Direction.Axis.X -> listOf(
            Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH
        )

        Direction.Axis.Y -> listOf(
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST,
        )

        Direction.Axis.Z -> listOf(
            Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST
        )
    }


val Direction.blockRotInt
    get() = when (this) {
        Direction.NORTH -> 0
        Direction.EAST -> 90
        Direction.SOUTH -> 180
        Direction.WEST -> 270
        Direction.UP -> 270
        Direction.DOWN -> 90
    }
val Direction.blockRotFloat get() = blockRotInt.toFloat()

val Direction.blockRotDegVec: Vector3f
    get() = when (this) {
        Direction.UP -> Vector3f(270f, 0f, 0f)
        Direction.DOWN -> Vector3f(90f, 0f, 0f)
        Direction.NORTH -> Vector3f(0f)
        Direction.SOUTH -> Vector3f(0f, 180f, 0f)
        Direction.EAST -> Vector3f(0f, 90f, 0f)
        Direction.WEST -> Vector3f(0f, 270f, 0f)
    }

fun Direction.rotatedAround(vec: Vector3f, center: Vector3f): Vector3f {
    return vec.rotatedAround(center, blockRotDegVec)
}

val Direction.Axis.vector get() = when(this) {
    Direction.Axis.X -> Vector3f(1f, 0f, 0f)
    Direction.Axis.Y -> Vector3f(0f, 1f, 0f)
    Direction.Axis.Z -> Vector3f(0f, 0f, 1f)
}
