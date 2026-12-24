package net.thebrokenscript.brokencore.api.entity

import net.minecraft.world.DifficultyInstance
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.SpawnGroupData
import net.minecraft.world.level.ServerLevelAccessor
import net.thebrokenscript.brokencore.api.platform.CancelProxy

interface FinalizedSpawn {
    fun onFinalizeSpawn(
        level: ServerLevelAccessor,
        difficulty: DifficultyInstance,
        spawnType: MobSpawnType,
        spawnData: SpawnGroupData?,
        event: CancelProxy
    ): SpawnGroupData?
}
