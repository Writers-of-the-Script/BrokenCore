package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.util.valueproviders.IntProvider
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.dimension.BuiltinDimensionTypes
import net.minecraft.world.level.dimension.DimensionType
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.DynamicEntry
import java.util.*

/**
 * DSL for a [DimensionType], registered at runtime (no JSON).
 * Defaults match the vanilla overworld.
 */
class DimensionTypeBuilder internal constructor(private val reg: BrokenReg, val name: String) {
    /** Locks the time of day, in ticks. `null` = normal day cycle. */
    var fixedTime: Long? = null
    var hasSkyLight = true
    var hasCeiling = false
    var ultraWarm = false
    var natural = true
    var coordinateScale = 1.0
    var bedWorks = true
    var respawnAnchorWorks = false

    /** Must be a multiple of 16. */
    var minY = -64

    /** Must be a multiple of 16; `minY + height` must not exceed 2032. */
    var height = 384

    /** Max height for portals/chorus fruit teleport. Must be <= [height]. */
    var logicalHeight = 384

    var infiniburn: TagKey<Block> = BlockTags.INFINIBURN_OVERWORLD

    /** Id of the DimensionSpecialEffects used for rendering on the client. */
    var effects: ResourceLocation = BuiltinDimensionTypes.OVERWORLD_EFFECTS

    var ambientLight = 0f
    var piglinSafe = false
    var hasRaids = true
    var monsterSpawnLight: IntProvider = UniformInt.of(0, 7)
    var monsterSpawnBlockLightLimit = 0

    /** Use a block tag by string, e.g. `"c:dyed/red"` or `"#minecraft:infiniburn_end"`. */
    fun infiniburn(tag: String) {
        infiniburn = TagKey.create(Registries.BLOCK, ResourceLocation.parse(tag.removePrefix("#")))
    }

    fun ownEffects(effectsName: String = name) {
        effects = reg.id(effectsName)
    }

    fun monsterSpawnLight(level: Int) {
        monsterSpawnLight = ConstantInt.of(level)
    }

    fun monsterSpawnLight(min: Int, max: Int) {
        monsterSpawnLight = UniformInt.of(min, max)
    }

    fun build() = DimensionType(
        fixedTime?.let { OptionalLong.of(it) } ?: OptionalLong.empty(),
        hasSkyLight, hasCeiling, ultraWarm, natural, coordinateScale,
        bedWorks, respawnAnchorWorks,
        minY, height, logicalHeight,
        infiniburn, effects, ambientLight,
        DimensionType.MonsterSettings(piglinSafe, hasRaids, monsterSpawnLight, monsterSpawnBlockLightLimit)
    )

    internal fun register(): DynamicEntry<DimensionType> {
        val type = build()
        return reg.dynamic(Registries.DIMENSION_TYPE, name) { type }
    }
}
