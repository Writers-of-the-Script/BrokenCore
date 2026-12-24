package net.thebrokenscript.brokencore.fabric

import io.github.fabricators_of_create.porting_lib.entity.events.EntityJoinLevelEvent
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.ServerLevelAccessor
import net.thebrokenscript.brokencore.api.entity.FinalizedSpawn
import net.thebrokenscript.brokencore.api.platform.CancelProxy

@ForceRuntimeInit
object SpawnFinalizer {
    private fun FinalizedSpawn.callFinalizeSpawn(event: EntityJoinLevelEvent) {
        onFinalizeSpawn(
            event.level as? ServerLevelAccessor ?: return,
            event.level.getCurrentDifficultyAt(event.entity.blockPosition()),
            MobSpawnType.MOB_SUMMONED,
            null,
            CancelProxy(event::setCanceled, event::isCanceled)
        )
    }

    init {
        EntityJoinLevelEvent.EVENT.register { event ->
            (event.entity as? FinalizedSpawn)?.callFinalizeSpawn(event)
        }
    }
}