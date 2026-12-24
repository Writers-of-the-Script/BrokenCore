package net.thebrokenscript.brokencore.api.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.Difficulty
import net.minecraft.world.entity.*
import net.minecraft.world.entity.monster.Monster.isDarkEnoughToSpawn
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.levelgen.Heightmap

class BasicSpawnConditions : SpawnConditions {
    override val placementType: SpawnPlacementType = SpawnPlacementTypes.ON_GROUND
    override val heightmap: Heightmap.Types = Heightmap.Types.MOTION_BLOCKING_NO_LEAVES

    override fun <T : Entity> predicate(): SpawnPlacements.SpawnPredicate<T> =
        SpawnPlacements.SpawnPredicate { entityType, world, reason, pos, random ->
            world.difficulty != Difficulty.PEACEFUL && isDarkEnoughToSpawn(world, pos, random) && checkMobSpawnRules(
                entityType, world, reason, pos
            ) && world.level.dimension() == Level.OVERWORLD && world.level.gameRules.getBoolean(GameRules.RULE_DOMOBSPAWNING)
        }

    private fun checkMobSpawnRules(
        type: EntityType<out Entity>, level: LevelAccessor, spawnType: MobSpawnType, pos: BlockPos
    ) = spawnType == MobSpawnType.SPAWNER || level.getBlockState(pos.below()).isValidSpawn(
        level, pos.below(), type
    )
}
