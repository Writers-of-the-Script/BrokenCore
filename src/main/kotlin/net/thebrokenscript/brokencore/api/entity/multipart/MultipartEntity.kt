package net.thebrokenscript.brokencore.api.entity.multipart

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.entity.base.UwuableMonster
import software.bernie.geckolib.animation.AnimatableManager

open class MultipartEntity(type: EntityType<out MultipartEntity>, level: Level) : UwuableMonster(type, level) {
    val parts = mutableListOf<MultipartEntityPart<*>>()
    val subEntities = mutableListOf<MultipartSubEntity<*>>()
    fun part(name: String, width: Number, height: Number) =
        MultipartEntityPart(this, name, width.toFloat(), height.toFloat()).also(parts::add)

    open fun subEntity(
        name: String, width: Number, height: Number, defaultOffset: Vec3 = Vec3.ZERO
    ): MultipartSubEntity<out MultipartEntity> =
        MultipartSubEntity(this, name, width.toFloat(), height.toFloat(), defaultOffset).also(subEntities::add)

    var hitViaPart = false

    /**
     * Perform the actual aiStep logic. This is proxied so we can update the parts when the actual AI step happens.
     */
    open fun doAiStep() {
        super.aiStep()
    }

    override fun recreateFromPacket(packet: ClientboundAddEntityPacket) {
        super.recreateFromPacket(packet)

        for (idx in parts.indices) {
            parts[idx].id = idx + packet.id
        }
    }

    final override fun aiStep() {
        if (!isNoAi) doAiStep()
        updatePartPositions()
    }

    private var lastYBodyRot: Float = 0f

    override fun tick() {
        super.tick()
        subEntities.forEach(MultipartSubEntity<*>::tick)
        // Update parts only when rotation changes
        if (yBodyRot != lastYBodyRot) {
            updatePartPositions()
            lastYBodyRot = yBodyRot
        }
    }

    private fun updatePartPositions() {
        for (idx in parts.indices) {
            parts[idx].xo = parts[idx].x
            parts[idx].yo = parts[idx].y
            parts[idx].zo = parts[idx].z

            parts[idx].xOld = parts[idx].x
            parts[idx].yOld = parts[idx].y
            parts[idx].zOld = parts[idx].z
        }

        parts.forEach(MultipartEntityPart<*>::updatePosition)
    }

    override fun registerControllers(reg: AnimatableManager.ControllerRegistrar) {
    }
}
