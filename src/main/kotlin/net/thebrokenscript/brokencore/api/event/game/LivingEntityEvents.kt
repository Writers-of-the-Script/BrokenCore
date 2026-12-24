package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.world.InteractionHand
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent

object LivingEntityEvents {
    @JvmField
    val USE_TOTEM = GameEvent<UseTotem>()

    @JvmField
    val DAMAGE_PRE = GameEvent<DamagePre>()

    @JvmField
    val DAMAGE_POST = GameEvent<DamagePost>()

    @JvmField
    val DEATH = GameEvent<Death>()

    @JvmField
    val KNOCKBACK = GameEvent<Knockback>()

    open class Knockback @JvmOverloads constructor(
        val entity: LivingEntity,
        var strength: Double,
        var x: Double,
        var z: Double,
        override var canceled: Boolean = false,
    ) : Cancelable

    open class DamagePre @JvmOverloads constructor(
        val entity: LivingEntity, val source: DamageSource, var damage: Float, override var canceled: Boolean = false
    ) : Cancelable

    open class DamagePost(
        val entity: LivingEntity, val source: DamageSource, val damage: Float
    )

    open class Death @JvmOverloads constructor(
        val entity: LivingEntity, val source: DamageSource, override var canceled: Boolean = false
    ) : Cancelable

    open class UseTotem @JvmOverloads constructor(
        val entity: LivingEntity,
        val source: DamageSource,
        val totem: ItemStack,
        val hand: InteractionHand,
        override var canceled: Boolean = false
    ) : Cancelable
}
