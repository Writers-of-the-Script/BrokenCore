package net.thebrokenscript.brokencore.api.entity.anim

import net.minecraft.client.animation.AnimationDefinition
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.AnimationState
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.entity.base.BaseMonster

abstract class AnimatedMonster<S : Enum<S>>(
    entityType: EntityType<out Monster>, level: Level, stateEnumValues: Array<S>
) : BaseMonster(entityType, level) {
    abstract val animStateKey: EntityDataAccessor<Int>

    protected val animations = mutableMapOf<S, Pair<AnimationState, AnimationDefinition>>()
    protected val stateEnumMap = stateEnumValues.associateBy { it.ordinal }
    protected var currentAnimState: S? = null

    internal val internalAnims get() = animations

    var animState
        get() = currentAnimState
        set(value) {
            currentAnimState = value
            currentAnimState?.let { entityData.set(animStateKey, it.ordinal) }
        }

    open fun stopAnimations() {
        animations.forEach { (_, it) -> it.first.stop() }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)

        builder.define(animStateKey, -1)
    }

    override fun onSyncedDataUpdated(key: EntityDataAccessor<*>) {
        super.onSyncedDataUpdated(key)

        if (key == animStateKey) {
            currentAnimState = entityData.get(animStateKey).let { if (it == -1) null else stateEnumMap[it] }

            if (level().isClientSide) {
                stopAnimations()
                animations[currentAnimState]?.first?.start(tickCount)
            }
        }
    }

    protected fun state(id: S, def: AnimationDefinition): AnimationState {
        val state = AnimationState()

        animations[id] = state to def

        return state
    }
}
