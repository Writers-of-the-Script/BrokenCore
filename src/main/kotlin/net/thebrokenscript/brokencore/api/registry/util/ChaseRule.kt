package net.thebrokenscript.brokencore.api.registry.util

import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import java.util.function.Supplier

data class ChaseRule<T : Entity>(
    val entityClass: Class<T>,
    val sound: Supplier<SoundEvent>,
    val requiresSight: Boolean = false,
    val isChasing: (T, Player) -> Boolean
) {
    fun invokeIsChasing(e: Entity, player: Player): Boolean {
        if (!entityClass.isInstance(e)) return false
        val typedEntity = entityClass.cast(e)
        return isChasing(typedEntity, player) && (!requiresSight || ChaseSightTracker.hasSeen(e))
    }
}
