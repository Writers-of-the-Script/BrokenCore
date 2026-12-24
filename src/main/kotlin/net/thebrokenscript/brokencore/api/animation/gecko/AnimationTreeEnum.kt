package net.thebrokenscript.brokencore.api.animation.gecko

import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.entity.anim.TreeGeoEntity
import kotlin.reflect.KProperty

interface AnimationTreeEnum<T> where T : AnimationTreeEnum<T>, T: Enum<T>{
    val animName: String
    val length: Int
    val hold get() = false
    companion object {
        val Double.toTicks get() = (this * 20).toInt()
    }
}
inline fun <reified E, T> Enum.Companion.animTree(packet: EntityAnimationTreePacket<E, T>, noinline func: AnimationTreeBuilder<E,T>.() -> Unit):
    EntityAnimationTree<E, T> where T : TreeGeoEntity<E, T>, E : AnimationTreeEnum<E>, E : Enum<E>, T : Entity =
    EntityAnimationTree<E, T>(packet, func)

