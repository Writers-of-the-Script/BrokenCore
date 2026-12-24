package net.thebrokenscript.brokencore.api.util

import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3

object VanillaGameEventListeners {
    @JvmStatic
    internal val listeners = HashMap<ResourceKey<GameEvent>, MutableList<GameEvent.Context.(pos: Vec3) -> Unit>>()

    @JvmStatic
    fun forEachListener(event: ResourceKey<GameEvent>, consumer: (GameEvent.Context.(pos: Vec3) -> Unit) -> Unit) {
        listeners[event]?.forEach {
            consumer(it)
        }
    }

}