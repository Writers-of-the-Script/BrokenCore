package net.thebrokenscript.brokencore.api.entity

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.SpawnPlacementType
import net.minecraft.world.entity.SpawnPlacements
import net.minecraft.world.level.levelgen.Heightmap

/**
 * A nice interface to use instead of the native spawn conditions built in to vanilla,
 * which are hard to use in multiple places.
 */
interface SpawnConditions {
    /**
     * Get the spawn placement type.
     */
    val placementType: SpawnPlacementType

    /**
     * The heightmap type entities can spawn on.
     */
    val heightmap: Heightmap.Types

    /**
     * The spawn predicate for these spawn conditions.
     */
    fun <T : Entity> predicate(): SpawnPlacements.SpawnPredicate<T>
}
