@file:JvmName("EntityUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.data.EntityDataAttachment
import net.thebrokenscript.brokencore.api.mixinterfaces.ClientTargetAccess
import net.thebrokenscript.brokencore.api.platform.PlatformAttachments
import net.thebrokenscript.brokencore.api.queue.WorkQueue
import net.thebrokenscript.brokencore.impl.mixin.client.features.level.ClientLevelAccess
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt
import org.joml.RayAabIntersection
import org.joml.Vector3fc
import java.util.*

val Entity.queue: WorkQueue get() = this.level().queue
val <T : Entity> T.eyePos get() = boundingBox.eyeCenter(this)
val Entity.rayTester
    get() = RayAabIntersection(
        eyePosition.x.toFloat(),
        eyePosition.y.toFloat(),
        eyePosition.z.toFloat(),
        lookAngle.x.toFloat(),
        lookAngle.y.toFloat(),
        lookAngle.z.toFloat(),
    )

fun <T : Entity> Class<T>.discardNearest(pos: Vec3, level: Level, maxDist: Number = 1000) {
    if (level.isClientSide) return

    level.findClosestEntityInRange(this, pos, maxDist)?.discard()
}

fun Entity.clientTargetUUID(): UUID? = (this as? ClientTargetAccess)?.`bc$getClientTargetUUID`()


fun Entity.clientTarget(): LivingEntity? {
    val uuid = clientTargetUUID() ?: return null
    val level = level() as? ClientLevel ?: return null

    return (level as ClientLevelAccess).`bc$getEntities`().get(uuid) as? LivingEntity
}

fun Entity.hasLineOfSight(targetPos: BlockPos): Boolean {
    val eyePos: Vec3 = this.eyePosition
    val targetVec: Vec3 = Vec3.atCenterOf(targetPos)

    val result = level().clip(
        ClipContext(
            eyePos, targetVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this
        )
    )

    return result.type == HitResult.Type.MISS || result.blockPos == targetPos
}

fun <T : Entity> T.teleport(pos: Vec3) = teleportTo(pos.x, pos.y, pos.z)
fun <T : Entity> T.teleport(pos: BlockPos) = teleport(pos.center)

fun <T : Entity> T?.isWithin(pos: Vec3, distance: Number) =
    this != null && position().distanceToSqr(pos) <= distance.toDouble().squared

fun <T : Entity> T?.applyRandomRotation() = this?.apply { yRot = level().random.nextFloat() * 360.0f }
fun <T : Entity> List<T>.closest(pos: Vec3) = minByOrNull { it.distanceToSqr(pos) }

val <T : Entity> T.persistentData: CompoundTag get() = PlatformAttachments.getPersistentEntityData(this)

fun <T : Entity, D> T.setData(attachment: EntityDataAttachment<D>, value: D & Any) = attachment.set(this, value)
fun <T : Entity, D> T.getData(attachment: EntityDataAttachment<D>) = attachment.get(this)
fun <T : Entity, D> T.sync(attachment: EntityDataAttachment<D>) = attachment.sync(this)

fun <T : Entity, D> T.updateData(attachment: EntityDataAttachment<D>, cb: (D) -> Unit) {
    @Suppress("UNCHECKED_CAST") setData(attachment, attachment.get(this).also(cb) as (D & Any))
}

fun SynchedEntityData.incInt(accessor: EntityDataAccessor<Int>): Int =
    set(accessor, get(accessor) + 1).run { get(accessor) }

var Entity.gravityVector: Vector3fc
    get() = (this as EntityGravityExt).`bc$getCustomGravityDir`()
    set(value) {
        (this as EntityGravityExt).`bc$setCustomGravityDir`(value)
    }

fun Entity.toGravityWorld(vec: Vec3): Vec3 = (this as EntityGravityExt).`bc$toWorld`(vec)
fun Entity.toVanillaWorld(vec: Vec3): Vec3 = (this as EntityGravityExt).`bc$toVanilla`(vec)
