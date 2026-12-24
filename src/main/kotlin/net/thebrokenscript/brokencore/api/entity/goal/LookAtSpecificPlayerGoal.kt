package net.thebrokenscript.brokencore.api.entity.goal

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.minecraft.world.entity.player.Player
import java.util.*

class LookAtSpecificPlayerGoal(
    private val mob: Mob,
    private val lookAtType: Class<out LivingEntity?>,
    private val lookDistance: Float,
    private val probability: Float,
    private val onlyHorizontal: Boolean,
    private val playerGetter: (Mob) -> Player?
) : Goal() {

    private val lookAtContext: TargetingConditions
    init {
        this.flags = EnumSet.of<Flag?>(Flag.LOOK)
        if (lookAtType == Player::class.java) {
            this.lookAtContext = TargetingConditions.forNonCombat().range(lookDistance.toDouble())
                .selector { entity: LivingEntity? -> EntitySelector.notRiding(mob).test(entity) }
        } else {
            this.lookAtContext = TargetingConditions.forNonCombat().range(lookDistance.toDouble())
        }
    }

    constructor(
        mob: Mob,
        lookAtType: Class<out LivingEntity?>,
        lookDistance: Float,
        playerGetter: (Mob) -> Player?
    ) : this(mob, lookAtType, lookDistance, 0.02f, false, playerGetter)

    constructor(
        mob: Mob,
        lookDistance: Float,
        playerGetter: (Mob) -> Player?
    ) : this(mob, Player::class.java, lookDistance, 1f, false, playerGetter)

    constructor(
        mob: Mob,
        lookAtType: Class<out LivingEntity?>,
        lookDistance: Float,
        probability: Float,
        playerGetter: (Mob) -> Player?
    ) : this(mob, lookAtType, lookDistance, probability, false, playerGetter)

    private var lookAt: Entity? = null
    private var lookTime = 0


    override fun canUse(): Boolean {
        return if (mob.getRandom().nextFloat() >= probability) false else {
            val priority = playerGetter(mob)
            if (priority != null) {
                lookAt = priority
                true
            } else {
                if (mob.target != null) lookAt = mob.target

                if (lookAtType == Player::class.java) {
                    lookAt = mob.level().getNearestPlayer(
                        lookAtContext,
                        mob,
                        mob.x,
                        mob.eyeY,
                        mob.z
                    )
                } else {
                    lookAt = mob.level().getNearestEntity(
                        mob.level().getEntitiesOfClass(
                            lookAtType,
                            mob.boundingBox
                                .inflate(lookDistance.toDouble(), 3.0, lookDistance.toDouble())
                        ) {true},
                        lookAtContext,
                        mob,
                        mob.x,
                        mob.eyeY,
                        mob.z
                    )
                }

                lookAt != null
            }

        }
    }

    override fun canContinueToUse() = lookAt?.let { lookAt ->
        if (!lookAt.isAlive) false else {
            if (mob.distanceToSqr(lookAt) > (lookDistance * lookDistance).toDouble()) false else lookTime > 0
        }
    } ?: false

    override fun start() {
        lookTime = adjustedTickDelay(40 + mob.getRandom().nextInt(40))
    }

    override fun stop() {
        lookAt = null
    }

    override fun tick() {
        lookAt?.let { lookAt ->
            if (lookAt.isAlive) {
                val d0 = if (onlyHorizontal) mob.eyeY else lookAt.eyeY
                mob.getLookControl().setLookAt(lookAt.x, d0, lookAt.z)
                --lookTime
            }
        }
    }
}