package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.core.BlockPos
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.dsl.*
import net.thebrokenscript.brokencore.impl.registry.BCTags
import kotlin.math.cos

open class BaseMonster(entityType: EntityType<out Monster>, level: Level) : Monster(entityType, level) {
    val onSurface get() = level().canSeeSkyFromBelowWater(blockPosition())
    val level: Level get() = level()
    val blockPos: BlockPos get() = blockPosition()
    val pos: Vec3 get() = position()
    val eyePos: Vec3 get() = getEyePosition(1.0f)
    val viewVector: Vec3 get() = getViewVector(1.0f)

    val isGrounded get() = onGround()
    val isMoving get() = deltaMovement.lengthSqr() > MOVEMENT_THRESHOLD_SQR

    fun forceMakeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {
        super.makeStuckInBlock(state, motionMultiplier)
    }

    /**
     * this is for tbs entities to bypass cobwebs, override if you want them stuck and call [forceMakeStuckInBlock]
     */
    override fun makeStuckInBlock(state: BlockState, motionMultiplier: Vec3) {
        // do nothing
    }

    fun Entity?.isWithin(dist: Number) = this.isWithin(this@BaseMonster.pos, dist)
    fun Entity?.isCloserThan(other: Entity) = this != null && this.distanceToSqr(pos) < other.distanceToSqr(pos)

    fun queueDiscard(ticks: Long) = this.queue.add(ticks, this::discard)

    override fun startRiding(vehicle: Entity, force: Boolean): Boolean = false
    override fun canBeLeashed() = false

    fun onServerTick(block: (ServerLevel) -> Unit) {
        super.baseTick()
        (level as? ServerLevel)?.let(block)
    }

    override fun canStandOnFluid(fluidState: FluidState): Boolean = !fluidState.isEmpty

    // region Data

    fun persistentInt(name: String?) = PersistentDataDelegate(name, persistentData::getInt, persistentData::putInt)

    fun persistentBool(name: String?) =
        PersistentDataDelegate(name, persistentData::getBoolean, persistentData::putBoolean)

    fun persistentDouble(name: String?) =
        PersistentDataDelegate(name, persistentData::getDouble, persistentData::putDouble)

    fun persistentFloat(name: String?) =
        PersistentDataDelegate(name, persistentData::getFloat, persistentData::putFloat)

    fun <T> entityData(acc: EntityDataAccessor<T>) = EntityDataDelegate(acc)

    // endregion

    // region Sight & Movement Utils

    fun hasLineOfSightThroughTransparent(target: Player): Boolean {
        val level = level() ?: return false
        val start = eyePosition
        val end = target.eyePosition

        val dir = end.subtract(start)
        val distance = dir.length()
        val steps = (distance * 10).toInt() // 10 steps per block

        if (steps == 0) return true // Same position

        val stepVec = dir.scale(1.0 / steps)
        var current = start

        repeat(steps) {
            val pos = BlockPos.containing(current.x, current.y, current.z)
            val state = level.getBlockState(pos)

            if (!state.isAir) {
                val hasCollision = !state.getCollisionShape(level, pos).isEmpty
                val isTransparent = state.`is`(BCTags.TRANSPARENT)

                if (hasCollision && !isTransparent) {
                    return false
                }
            }

            current = current.add(stepVec)
        }

        return true
    }

    fun isPlayerInFovCone(player: Player, fovDegrees: Double = 70.0): Boolean {
        if (level().dimension() != player.level().dimension()) return false
        val eyePos = eyePosition
        val toEntity = player.position().subtract(eyePos).normalize()
        val lookVec = getViewVector(1f).normalize()
        val dot = lookVec.dot(toEntity)
        val threshold = cos(Math.toRadians(fovDegrees / 2.0))
        return dot >= threshold
    }

    fun shouldCrouch(range: IntRange = 1..6): Boolean {
        val level = level()
        val pos = blockPosition()

        val startY = (boundingBox.maxY + 0.1).toInt()

        for (y in startY until (startY + range.last)) {
            val checkPos = BlockPos(pos.x, y, pos.z)
            val state = level.getBlockState(checkPos)
            val hasCollision = state.getCollisionShape(level(), checkPos).isEmpty.not()

            if (!state.isAir && hasCollision) {
                // Found a solid block close enough — crouch!
                return true
            }
        }

        return false
    }

    // endregion

    /**
     * BaseMonster Companion, used for context parameters-based extensions
     */
    interface BMC<E : BaseMonster>

    companion object {
        const val MOVEMENT_THRESHOLD = 0.05f
        const val MOVEMENT_THRESHOLD_SQR = MOVEMENT_THRESHOLD * MOVEMENT_THRESHOLD

        @JvmStatic
        protected fun attrs(block: AttributeSupplier.Builder.() -> Unit): AttributeSupplier.Builder =
            createMobAttributes().apply(block)

        // I officially LOVE context parameters!!
        @JvmStatic
        context(_: BMC<E>) protected inline fun <reified E : BaseMonster, T> data(ser: EntityDataSerializer<T>): EntityDataAccessor<T> =
            SynchedEntityData.defineId(E::class.java, ser)
    }
}
