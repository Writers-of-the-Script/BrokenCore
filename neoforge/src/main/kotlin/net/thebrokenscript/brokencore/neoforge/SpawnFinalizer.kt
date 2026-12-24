package net.thebrokenscript.brokencore.neoforge

import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent
import net.thebrokenscript.brokencore.api.entity.FinalizedSpawn
import net.thebrokenscript.brokencore.api.platform.CancelProxy

@EventBusSubscriber
object SpawnFinalizer {
    private fun FinalizedSpawn.callFinalizeSpawn(event: FinalizeSpawnEvent) {
        onFinalizeSpawn(
            event.level,
            event.difficulty,
            event.spawnType,
            event.spawnData,
            CancelProxy(event::setSpawnCancelled, event::isSpawnCancelled)
        )?.let {
            event.spawnData = it
        }
    }

    @JvmStatic
    @SubscribeEvent
    fun handleFinalizeSpawn(event: FinalizeSpawnEvent) {
        (event.entity as? FinalizedSpawn)?.callFinalizeSpawn(event)
    }
}