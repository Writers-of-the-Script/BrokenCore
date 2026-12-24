@file:JvmName("GameEventUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.Holder
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.util.VanillaGameEventListeners

fun Holder.Reference<GameEvent>.on(func: GameEvent.Context.(pos: Vec3) -> Unit) {
    val list = VanillaGameEventListeners.listeners.getOrPut(this.key()) { mutableListOf() }
    list.add(func)
}