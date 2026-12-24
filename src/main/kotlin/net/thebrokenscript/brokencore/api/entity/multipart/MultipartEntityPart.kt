package net.thebrokenscript.brokencore.api.entity.multipart

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerEntity
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.Pose
import net.minecraft.world.phys.Vec3
import kotlin.math.cos
import kotlin.math.sin

open class MultipartEntityPart<T : MultipartEntity>(val parent: T, val name: String, width: Float, height: Float) :
    Entity(parent.type, parent.level()) {

    open val dimensions: EntityDimensions = EntityDimensions.scalable(width, height)
    var offset = Vec3(0.0, 0.0, 0.0)

    init {
        refreshDimensions()
    }

    fun moved(x: Number, y: Number, z: Number) = apply {
        offset = Vec3(x.toDouble(), y.toDouble(), z.toDouble())
    }
    fun updatePosition() {
        val yawRad = Math.toRadians(parent.yBodyRot.toDouble())

        val rotatedX = offset.x * cos(yawRad) - offset.z * sin(yawRad)
        val rotatedZ = offset.x * sin(yawRad) + offset.z * cos(yawRad)

        setPos(
            parent.x + rotatedX,
            parent.y + offset.y,
            parent.z + rotatedZ
        )
    }
    //region Overrides
    override fun getPickResult() = parent.pickResult
    override fun `is`(entity: Entity) = this == entity || parent == entity
    override fun shouldBeSaved() = false
    override fun isPickable() = true

    override fun addAdditionalSaveData(tag: CompoundTag) {}
    override fun readAdditionalSaveData(tag: CompoundTag) {}
    override fun defineSynchedData(builder: SynchedEntityData.Builder) {}
    override fun getDimensions(pose: Pose): EntityDimensions = dimensions

    override fun getAddEntityPacket(entity: ServerEntity) =
        throw UnsupportedOperationException("Multipart entity parts should never be added!")

    override fun hurt(source: DamageSource, amount: Float) =
        if (isInvulnerableTo(source)) false else parent.hurt(source, amount)
    //endregion
}
