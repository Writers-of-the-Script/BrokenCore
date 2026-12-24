package net.thebrokenscript.brokencore.api.entity.multipart

import net.minecraft.core.Direction
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerEntity
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.phys.Vec3

open class MultipartSubEntity<T : MultipartEntity>(val parent: T, val name: String, width: Float, height: Float, val offset: Vec3) :
    Entity(parent.type, parent.level()) {
    open val dimensions: EntityDimensions = EntityDimensions.scalable(width, height)
    var gravityMultiplier = 1.0

    init {
        refreshDimensions()
    }
    private var init = 0

    override fun tick() {
        super.tick()
        deltaMovement = deltaMovement.with(Direction.Axis.Y, deltaMovement.y - LivingEntity.DEFAULT_BASE_GRAVITY * gravityMultiplier)
        move(MoverType.SELF, deltaMovement)
        if (init < 2) {
            setPos(parent.pos.add(offset))
            init += 1
        }

    }

    override fun igniteForTicks(ticks: Int) {
        parent.igniteForTicks(ticks)
    }

    override fun isOnFire(): Boolean = parent.isOnFire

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

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableTo(source)) return false
        parent.hitViaPart = true
        try {
            return parent.hurt(source, amount)
        } finally {
            parent.hitViaPart = false
        }
    }
    //endregion
}
