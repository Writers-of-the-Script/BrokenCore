@file:JvmName("GeckoUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.thebrokenscript.brokencore.api.animation.gecko.AnimationTreeEnum
import net.thebrokenscript.brokencore.api.entity.anim.TreeGeoEntity
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animation.AnimationController
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.animation.PlayState
import software.bernie.geckolib.animation.RawAnimation
import java.util.concurrent.ConcurrentHashMap

private val cachedAnimations = ConcurrentHashMap<Triple<GeckoAnimType, EntityType<*>, String>, RawAnimation>()

private enum class GeckoAnimType {
    PLAY_HOLD, LOOP, PLAY_ONCE,
}

context(entity: T)
fun <T> AnimationController<T>.hold(name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.PLAY_HOLD, entity.type, name)) {
        RawAnimation.begin().thenPlayAndHold(name)
    })

context(entity: T)
fun <T> AnimationController<T>.loop(name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.LOOP, entity.type, name)) {
        RawAnimation.begin().thenLoop(name)
    })

context(entity: T)
fun <T> AnimationController<T>.once(name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.PLAY_ONCE, entity.type, name)) {
        RawAnimation.begin().thenPlay(name)
    })

fun <T> AnimationController<T>.hold(entity: T, name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.PLAY_HOLD, entity.type, name)) {
        RawAnimation.begin().thenPlayAndHold(name)
    })

fun <T> AnimationController<T>.loop(entity: T, name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.LOOP, entity.type, name)) {
        RawAnimation.begin().thenLoop(name)
    })

fun <T> AnimationController<T>.once(entity: T, name: String) where T : Entity, T : GeoAnimatable =
    setAnimation(cachedAnimations.getOrPut(Triple(GeckoAnimType.PLAY_ONCE, entity.type, name)) {
        RawAnimation.begin().thenPlay(name)
    })

context(entity: T)
fun <T> AnimationState<T>.hold(name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.hold(name)
    return PlayState.CONTINUE
}

context(entity: T)
fun <T> AnimationState<T>.loop(name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.loop(name)
    return PlayState.CONTINUE
}

context(entity: T)
fun <T> AnimationState<T>.once(name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.once(name)
    return PlayState.CONTINUE
}

fun <T> AnimationState<T>.hold(entity: T, name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.hold(entity, name)
    return PlayState.CONTINUE
}

fun <T> AnimationState<T>.loop(entity: T, name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.loop(entity, name)
    return PlayState.CONTINUE
}

fun <T> AnimationState<T>.once(entity: T, name: String): PlayState where T : Entity, T : GeoAnimatable {
    controller.once(entity, name)
    return PlayState.CONTINUE
}
