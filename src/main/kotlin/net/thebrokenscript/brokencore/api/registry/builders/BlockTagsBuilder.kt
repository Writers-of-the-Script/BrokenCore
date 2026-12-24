package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.tags.BlockTags.*
import net.minecraft.tags.BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS
import net.minecraft.tags.BlockTags.COMBINATION_STEP_SOUND_BLOCKS
import net.minecraft.tags.BlockTags.CRYSTAL_SOUND_BLOCKS
import net.minecraft.tags.TagKey
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.VanillaBlockTagEnum
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
@Suppress("unused", "SpellCheckingInspection")
open class BlockTagsBuilder<T: Block>(protected val reg: BrokenReg, protected val block: Block) {
    fun tool(func: @Marker ToolTagsBuilder<T>.() -> Unit) {
        val obj = ToolTagsBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun material(func: @Marker MaterialTagsBuilder<T>.() -> Unit) {
        val obj = MaterialTagsBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun ore(func: @Marker OreTagBuilder<T>.() -> Unit) {
        val obj = OreTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun spawnableOn(func: @Marker SpawnableTagBuilder<T>.() -> Unit) {
        val obj = SpawnableTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun sign(func: @Marker SignTagBuilder<T>.() -> Unit) {
        val obj = SignTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun plantableOn(func: @Marker PlantableOnTagBuilder<T>.() -> Unit) {
        val obj = PlantableOnTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun partialBlock(func: @Marker PartialBlockTagBuilder<T>.() -> Unit) {
        val obj = PartialBlockTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun worldgen(func: @Marker WorldGenTagBuilder<T>.() -> Unit) {
        val obj = WorldGenTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun entityBehavior(func: @Marker BehaviorTagBuilder<T>.() -> Unit) {
        val obj = BehaviorTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun functional(func: @Marker FunctionalTagBuilder<T>.() -> Unit) {
        val obj = FunctionalTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun sound(func: @Marker SoundTagBuilder<T>.() -> Unit) {
        val obj = SoundTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun interactable(func: @Marker InteractableBlockTagBuilder<T>.() -> Unit) {
        val obj = InteractableBlockTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    fun misc(func: @Marker MiscTagBuilder<T>.() -> Unit) {
        val obj = MiscTagBuilder<T>(reg, block)
        func(obj)
        obj.add()
    }
    @Marker class ToolTagsBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private var miningLevel = MiningLevel.NONE
        private val tools = hashSetOf<ToolType>()

        internal fun add() {
            miningLevel.add(reg, block)
            tools.forEach {
                it.add(reg, block)
            }
        }

        fun needsDiamond() {miningLevel = MiningLevel.DIAMOND }
        fun needsStone() {miningLevel = MiningLevel.STONE}
        fun needsIron() {miningLevel = MiningLevel.IRON}
        fun pickaxe() {tools.add(ToolType.PICKAXE)}
        fun axe() {tools.add(ToolType.AXE)}
        fun shovel() {tools.add(ToolType.SHOVEL)}
        fun hoe() {tools.add(ToolType.HOE)}
        fun sword() {tools.add(ToolType.SWORD)}
        private enum class MiningLevel(override val tag: TagKey<Block>?): VanillaBlockTagEnum {
            NONE(null),
            STONE(NEEDS_STONE_TOOL),
            IRON(NEEDS_IRON_TOOL),
            DIAMOND(NEEDS_DIAMOND_TOOL),
            WOODEN_INVALID(INCORRECT_FOR_WOODEN_TOOL),
            STONE_INVALID_INVALID(INCORRECT_FOR_STONE_TOOL),
            IRON_INVALID(INCORRECT_FOR_IRON_TOOL),
            GOLD_INVALID(INCORRECT_FOR_GOLD_TOOL),
            DIAMOND_INVALID(INCORRECT_FOR_DIAMOND_TOOL),
            NETHERITE_INVALID(INCORRECT_FOR_NETHERITE_TOOL),
        }
        private enum class ToolType(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            PICKAXE(MINEABLE_WITH_PICKAXE),
            AXE(MINEABLE_WITH_AXE),
            SHOVEL(MINEABLE_WITH_SHOVEL),
            HOE(MINEABLE_WITH_HOE),
            SWORD(SWORD_EFFICIENT)
        }
    }
    @Marker class MaterialTagsBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<MaterialTags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }

        fun log(func: LogBuilder<T>.() -> Unit) {
            val obj = LogBuilder<T>(reg, block)
            func(obj)
            obj.add()
        }

        fun bamboo() {tags.add(MaterialTags.BAMBOO_BLOCKS_TAG)}
        fun caveVines() {tags.add(MaterialTags.CAVE_VINES_TAG)}
        fun concretePowder() {tags.add(MaterialTags.CONCRETE_POWDER_TAG)}
        fun coralBlock() {tags.add(MaterialTags.CORAL_BLOCKS_TAG)}
        fun coralPlant() {tags.add(MaterialTags.CORAL_PLANTS_TAG)}
        fun dirt() {tags.add(MaterialTags.DIRT_TAG)}
        fun fire() {tags.add(MaterialTags.FIRE_TAG)}
        fun flower() {tags.add(MaterialTags.FLOWERS_TAG)}
        fun ice() {tags.add(MaterialTags.ICE_TAG)}
        fun nylium() {tags.add(MaterialTags.NYLIUM_TAG)}
        fun planks() {tags.add(MaterialTags.PLANKS_TAG)}
        fun sand() {tags.add(MaterialTags.SAND_TAG)}
        fun sapling() {tags.add(MaterialTags.SAPLINGS_TAG)}
        fun smallFlower() {tags.add(MaterialTags.SMALL_FLOWERS_TAG)}
        fun snow() {tags.add(MaterialTags.SNOW_TAG)}
        fun stoneBricks() {tags.add(MaterialTags.STONE_BRICKS_TAG)}
        fun tallFlower() {tags.add(MaterialTags.TALL_FLOWERS_TAG)}
        fun terracotta() {tags.add(MaterialTags.TERRACOTTA_TAG)}
        fun wallCoral() {tags.add(MaterialTags.WALL_CORALS_TAG)}
        fun wartBlock() {tags.add(MaterialTags.WART_BLOCKS_TAG)}
        fun wool() {tags.add(MaterialTags.WOOL_TAG)}
        fun woolCarpet() {tags.add(MaterialTags.WOOL_CARPETS_TAG)}

        private enum class MaterialTags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            LOGS_TAG(LOGS),
            BAMBOO_BLOCKS_TAG(BAMBOO_BLOCKS),
            CAVE_VINES_TAG(CAVE_VINES),
            CONCRETE_POWDER_TAG(CONCRETE_POWDER),
            CORAL_BLOCKS_TAG(CORAL_BLOCKS),
            CORAL_PLANTS_TAG(CORAL_PLANTS),
            DIRT_TAG(DIRT),
            FIRE_TAG(FIRE),
            FLOWERS_TAG(FLOWERS),
            ICE_TAG(ICE),
            NYLIUM_TAG(NYLIUM),
            PLANKS_TAG(PLANKS),
            SAND_TAG(SAND),
            SAPLINGS_TAG(SAPLINGS),
            SMALL_FLOWERS_TAG(SMALL_FLOWERS),
            SNOW_TAG(SNOW),
            STONE_BRICKS_TAG(STONE_BRICKS),
            TALL_FLOWERS_TAG(TALL_FLOWERS),
            TERRACOTTA_TAG(TERRACOTTA),
            WALL_CORALS_TAG(WALL_CORALS),
            WART_BLOCKS_TAG(WART_BLOCKS),
            WOOL_TAG(WOOL),
            WOOL_CARPETS_TAG(WOOL_CARPETS),
        }
        class LogBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {

            private val tags = hashSetOf<Tags>()

            internal fun add() {
                MaterialTags.LOGS_TAG.add(reg, block)
                tags.forEach {
                    it.add(reg, block)
                }
            }
            fun smeltable() {tags.add(Tags.SMELTABLE)}
            fun oak() {tags.add(Tags.OAK)}
            fun spruce() {tags.add(Tags.SPRUCE)}
            fun birch() {tags.add(Tags.BIRCH)}
            fun jungle() {tags.add(Tags.JUNGLE)}
            fun acacia() {tags.add(Tags.ACACIA)}
            fun darkOak() {tags.add(Tags.DARK_OAK)}
            fun cherry() {tags.add(Tags.CHERRY)}
            fun mangrove() {tags.add(Tags.MANGROVE)}
            fun crimson() {tags.add(Tags.CRIMSON)}
            fun warped() {tags.add(Tags.WARPED)}
            fun overworldNatural() {tags.add(Tags.OVERWORLD_NATURAL)}


            private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
                SMELTABLE(LOGS_THAT_BURN),
                OAK(OAK_LOGS),
                SPRUCE(SPRUCE_LOGS),
                BIRCH(BIRCH_LOGS),
                JUNGLE(JUNGLE_LOGS),
                ACACIA(ACACIA_LOGS),
                DARK_OAK(DARK_OAK_LOGS),
                MANGROVE(MANGROVE_LOGS),
                CHERRY(CHERRY_LOGS),
                CRIMSON(CRIMSON_STEMS),
                WARPED(WARPED_STEMS),
                OVERWORLD_NATURAL(OVERWORLD_NATURAL_LOGS),
            }
        }
    }
    @Marker class OreTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()
        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun coal() {tags.add(Tags.COAL_ORES_TAG)}
        fun copper() {tags.add(Tags.COPPER_ORES_TAG)}
        fun diamond() {tags.add(Tags.DIAMOND_ORES_TAG)}
        fun emerald() {tags.add(Tags.EMERALD_ORES_TAG)}
        fun gold() {tags.add(Tags.GOLD_ORES_TAG)}
        fun iron() {tags.add(Tags.IRON_ORES_TAG)}
        fun lapis() {tags.add(Tags.LAPIS_ORES_TAG)}
        fun redstone() {tags.add(Tags.REDSTONE_ORES_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            COAL_ORES_TAG(COAL_ORES),
            COPPER_ORES_TAG(COPPER_ORES),
            DIAMOND_ORES_TAG(DIAMOND_ORES),
            EMERALD_ORES_TAG(EMERALD_ORES),
            GOLD_ORES_TAG(GOLD_ORES),
            IRON_ORES_TAG(IRON_ORES),
            LAPIS_ORES_TAG(LAPIS_ORES),
            REDSTONE_ORES_TAG(REDSTONE_ORES),
        }
    }
    @Marker class SpawnableTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }


        fun animals() {tags.add(Tags.ANIMALS)}
        fun armadillo() {tags.add(Tags.ARMADILLO)}
        fun axolotl() {tags.add(Tags.AXOLOTL)}
        fun fox() {tags.add(Tags.FOX)}
        fun frog() {tags.add(Tags.FROG)}
        fun goat() {tags.add(Tags.GOAT)}
        fun invalidInside() {tags.add(Tags.INVALID_INSIDE)}
        fun mobInvalidInside() {tags.add(Tags.MOB_INVALID_INSIDE)}
        fun mooshroom() {tags.add(Tags.MOOSHROOM)}
        fun parrot() {tags.add(Tags.PARROT)}
        fun rabbit() {tags.add(Tags.RABBIT)}
        fun wolf() {tags.add(Tags.WOLF)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            ANIMALS(ANIMALS_SPAWNABLE_ON),
            ARMADILLO(ARMADILLO_SPAWNABLE_ON),
            AXOLOTL(AXOLOTLS_SPAWNABLE_ON),
            FOX(FOXES_SPAWNABLE_ON),
            FROG(FROGS_SPAWNABLE_ON),
            GOAT(GOATS_SPAWNABLE_ON),
            INVALID_INSIDE(INVALID_SPAWN_INSIDE),
            MOB_INVALID_INSIDE(PREVENT_MOB_SPAWNING_INSIDE),
            MOOSHROOM(MOOSHROOMS_SPAWNABLE_ON),
            PARROT(PARROTS_SPAWNABLE_ON),
            POLAR_BEAR(POLAR_BEARS_SPAWNABLE_ON_ALTERNATE),
            RABBIT(RABBITS_SPAWNABLE_ON),
            WOLF(WOLVES_SPAWNABLE_ON),
        }
    }
    @Marker class SignTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun ceiling() {tags.add(Tags.CEILING_HANGING_SIGN_TAG)}
        fun standing() {tags.add(Tags.STANDING_SIGNS_TAG)}
        fun wallHanging() {tags.add(Tags.WALL_HANGING_SIGNS_TAG)}
        fun wallPostOverride() {tags.add(Tags.WALL_POST_OVERRIDE_TAG)}
        fun wall() {tags.add(Tags.WALL_SIGNS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            CEILING_HANGING_SIGN_TAG(CEILING_HANGING_SIGNS),
            STANDING_SIGNS_TAG(STANDING_SIGNS),
            WALL_HANGING_SIGNS_TAG(WALL_HANGING_SIGNS),
            WALL_POST_OVERRIDE_TAG(WALL_POST_OVERRIDE),
            WALL_SIGNS_TAG(WALL_SIGNS),
        }
    }
    @Marker class PlantableOnTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun azalea() {tags.add(Tags.AZALEA)}
        fun bamboo() {tags.add(Tags.BAMBOO)}
        fun mushrooms() {tags.add(Tags.MUSHROOM_GROW_BLOCK_TAG)}
        fun bigDripleaf() {tags.add(Tags.BIG_DRIPLEAF)}
        fun deadBush() {tags.add(Tags.DEAD_BUSH)}
        fun smallDripleaf() {tags.add(Tags.SMALL_DRIPLEAF)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            AZALEA(AZALEA_GROWS_ON),
            BAMBOO(BAMBOO_PLANTABLE_ON),
            BIG_DRIPLEAF(BIG_DRIPLEAF_PLACEABLE),
            DEAD_BUSH(DEAD_BUSH_MAY_PLACE_ON),
            MUSHROOM_GROW_BLOCK_TAG(MUSHROOM_GROW_BLOCK),
            SMALL_DRIPLEAF(SMALL_DRIPLEAF_PLACEABLE),
        }
    }
    @Marker class PartialBlockTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun fence() {tags.add(Tags.FENCES_TAG)}
        fun slab() {tags.add(Tags.SLABS_TAG)}
        fun stairs() {tags.add(Tags.STAIRS_TAG)}
        fun wall() {tags.add(Tags.WALLS_TAG)}
        fun woodenFence() {tags.add(Tags.WOODEN_FENCES_TAG)}
        fun woodenSlab() {tags.add(Tags.WOODEN_SLABS_TAG)}
        fun woodenStairs() {tags.add(Tags.WOODEN_STAIRS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            FENCES_TAG(FENCES),
            SLABS_TAG(SLABS),
            STAIRS_TAG(STAIRS),
            WALLS_TAG(WALLS),
            WOODEN_FENCES_TAG(WOODEN_FENCES),
            WOODEN_SLABS_TAG(WOODEN_SLABS),
            WOODEN_STAIRS_TAG(WOODEN_STAIRS),
        }
    }
    @Marker class WorldGenTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun ancientCityReplaceable() {tags.add(Tags.ANCIENT_CITY_REPLACEABLE_TAG)}
        fun azaleaRootReplaceable() {tags.add(Tags.AZALEA_ROOT_REPLACEABLE_TAG)}
        fun badlandsTerracotta() {tags.add(Tags.BADLANDS_TERRACOTTA_TAG)}
        fun baseStoneOverworld() {tags.add(Tags.BASE_STONE_OVERWORLD_TAG)}
        fun baseStoneNether() {tags.add(Tags.BASE_STONE_NETHER_TAG)}
        fun deepslateOreReplaceable() {tags.add(Tags.DEEPSLATE_ORE_REPLACEABLES_TAG)}
        fun dripstoneReplaceable() {tags.add(Tags.DRIPSTONE_REPLACEABLE_TAG)}
        fun featureIrreplaceable() {tags.add(Tags.FEATURES_CANNOT_REPLACE_TAG)}
        fun geodeInvalid() {tags.add(Tags.GEODE_INVALID_BLOCKS_TAG)}
        fun lushGroundReplaceable() {tags.add(Tags.LUSH_GROUND_REPLACEABLE_TAG)}
        fun netherCarverReplaceable() {tags.add(Tags.NETHER_CARVER_REPLACEABLES_TAG)}
        fun overworldCarverReplaceable() {tags.add(Tags.OVERWORLD_CARVER_REPLACEABLES_TAG)}
        fun skulkReplaceable() {tags.add(Tags.SKULK_REPLACEABLE_WORLDGEN_TAG)}
        fun stoneOreReplaceable() {tags.add(Tags.STONE_ORE_REPLACEABLE_TAG)}
        fun trailRuinsReplaceable() {tags.add(Tags.TRAIL_RUINS_REPLACEABLE_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            ANCIENT_CITY_REPLACEABLE_TAG(ANCIENT_CITY_REPLACEABLE),
            AZALEA_ROOT_REPLACEABLE_TAG(AZALEA_ROOT_REPLACEABLE),
            BADLANDS_TERRACOTTA_TAG(BADLANDS_TERRACOTTA),
            BASE_STONE_OVERWORLD_TAG(BASE_STONE_OVERWORLD),
            BASE_STONE_NETHER_TAG(BASE_STONE_NETHER),
            DEEPSLATE_ORE_REPLACEABLES_TAG(DEEPSLATE_ORE_REPLACEABLES),
            DRIPSTONE_REPLACEABLE_TAG(DRIPSTONE_REPLACEABLE),
            FEATURES_CANNOT_REPLACE_TAG(FEATURES_CANNOT_REPLACE),
            GEODE_INVALID_BLOCKS_TAG(GEODE_INVALID_BLOCKS),
            LUSH_GROUND_REPLACEABLE_TAG(LUSH_GROUND_REPLACEABLE),
            NETHER_CARVER_REPLACEABLES_TAG(NETHER_CARVER_REPLACEABLES),
            OVERWORLD_CARVER_REPLACEABLES_TAG(OVERWORLD_CARVER_REPLACEABLES),
            SKULK_REPLACEABLE_WORLDGEN_TAG(SCULK_REPLACEABLE_WORLD_GEN),
            STONE_ORE_REPLACEABLE_TAG(STONE_ORE_REPLACEABLES),
            TRAIL_RUINS_REPLACEABLE_TAG(TRAIL_RUINS_REPLACEABLE),
        }
    }
    @Marker class BehaviorTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun bed() {tags.add(Tags.BEDS_BLOCK_TAGS)}
        fun beeGrowable() {tags.add(Tags.BEE_GROWABLE)}
        fun beehive() {tags.add(Tags.BEEHIVE_TAG)}
        fun cauldron() {tags.add(Tags.CAULDRON_TAG)}
        fun frogsPrefereJump() {tags.add(Tags.FROGS_PREFER_JUMP_TO_TAG)}
        fun piglinGuarded() {tags.add(Tags.GUARDED_BY_PIGLINS_TAG)}
        fun hoglinRepellent() {tags.add(Tags.HOGLIN_REPELLENTS_TAG)}
        fun mobInteractableDoor() {tags.add(Tags.MOB_INTERACTABLE_DOORS_TAG)}
        fun piglinRepellent() {tags.add(Tags.PIGLIN_REPELLENTS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            BEDS_BLOCK_TAGS(BEDS),
            BEE_GROWABLE(BEE_GROWABLES),
            BEEHIVE_TAG(BEEHIVES),
            CAULDRON_TAG(CAULDRONS),
            FROGS_PREFER_JUMP_TO_TAG(FROG_PREFER_JUMP_TO),
            GUARDED_BY_PIGLINS_TAG(GUARDED_BY_PIGLINS),
            HOGLIN_REPELLENTS_TAG(HOGLIN_REPELLENTS),
            MOB_INTERACTABLE_DOORS_TAG(MOB_INTERACTABLE_DOORS),
            PIGLIN_REPELLENTS_TAG(PIGLIN_REPELLENTS),
        }
    }
    @Marker class FunctionalTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun anvil() {tags.add(Tags.ANVIL_TAG)}
        fun climbable() {tags.add(Tags.CLIMBABLE_TAG)}
        fun blocksWindCharge() {tags.add(Tags.BLOCKS_WIND_CHARGE_EXPLOSIONS_TAG)}
        fun campfire() {tags.add(Tags.CAMPFIRES_TAG)}
        fun convertableToMud() {tags.add(Tags.CONVERTABLE_TO_MUD_TAG)}
        fun crop() {tags.add(Tags.CROPS_TAG)}
        fun dampensVibrations() {tags.add(Tags.DAMPENS_VIBRATIONS_TAG)}
        fun hopperNonBlocking() {tags.add(Tags.DOES_NOT_BLOCK_HOPPERS_TAG)}
        fun dragonImmune() {tags.add(Tags.DRAGON_IMMUNE_TAG)}
        fun dragonTransparent() {tags.add(Tags.DRAGON_TRANSPARENT_TAG)}
        fun enchantmentPowerProvider() {tags.add(Tags.ENCHANTMENT_POWER_PROVIDER_TAG)}
        fun enchantmentPowerTransmitter() {tags.add(Tags.ENCHANTMENT_POWER_TRANSMITTER_TAG)}
        fun endermanHoldable() {tags.add(Tags.ENDERMAN_HOLDABLE_TAG)}
        fun negatesFallDamage() {tags.add(Tags.FALL_DAMAGE_RESETTING_TAG)}
        fun disallowsFluidDripping() {tags.add(Tags.IMPERMEABLE_TAG)}
        fun infiniburnOverworld() {tags.add(Tags.INFINIBURN_OVERWORLD_TAG)}
        fun infiniburnNether() {tags.add(Tags.INFINIBURN_NETHER_TAG)}
        fun infiniburnEnd() {tags.add(Tags.INFINIBURN_END_TAG)}
        fun infiniburn() {infiniburnOverworld(); infiniburnOverworld(); infiniburnEnd()}
        fun maintainsFarmland() {tags.add(Tags.MAINTAINS_FARMLAND_TAG)}
        fun mangroveRootsCanGrowThrough() {tags.add(Tags.MANGROVE_ROOTS_CAN_GROW_THROUGH_TAG)}
        fun mangroveLogsCanGrowThrough() {tags.add(Tags.MANGROVE_LOGS_CAN_GROW_THROUGH_TAG)}
        fun mossReplaceable() {tags.add(Tags.MOSS_REPLACEABLE_TAG)}
        fun occludesVibrationSignals() {tags.add(Tags.OCCLUDES_VIBRATION_SIGNALS_TAG)}
        fun replaceable() {tags.add(Tags.REPLACEABLE_TAG)}
        fun treeReplaceable() {tags.add(Tags.REPLACEABLE_BY_TREES_TAG)}
        fun skulkReplaceable() {tags.add(Tags.SKULK_REPLACEABLE_TAG)}
        fun smeltsToGlass() {tags.add(Tags.SMELTS_TO_GLASS_TAG)}
        fun snapsGoatHorn() {tags.add(Tags.SNAPS_GOAT_HORN_TAG)}
        fun snifferDiggable() {tags.add(Tags.SNIFFER_DIGGABLE_TAG)}
        fun snifferEggHatchBooster() {tags.add(Tags.SNIFFER_EGG_HATCH_BOOST_TAG)}
        fun alwaysPermitSnowLayer() {tags.add(Tags.SNOW_LAYER_CAN_SURVIVE_ON_TAG)}
        fun neverPermitSnowLayer() {tags.add(Tags.SNOW_LAYER_CANNOT_SURVIVE_ON_TAG)}
        fun createsSoulFire() {tags.add(Tags.SOUL_FIRE_BASE_BLOCKS_TAG)}
        fun triggersSoulSpeed() {tags.add(Tags.SOUL_SPEED_BLOCKS_TAG)}
        fun warmForStrider() {tags.add(Tags.STRIDER_WARM_BLOCKS_TAG)}
        fun vibrationResonator() {tags.add(Tags.VIBRATION_RESONATORS_TAG)}
        fun witherImmune() {tags.add(Tags.WITHER_IMMUNE_TAG)}
        fun witherStructureBaseBlock() {tags.add(Tags.WITHER_SUMMON_BASE_BLOCKS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            CLIMBABLE_TAG(CLIMBABLE),
            BLOCKS_WIND_CHARGE_EXPLOSIONS_TAG(BLOCKS_WIND_CHARGE_EXPLOSIONS),
            CAMPFIRES_TAG(CAMPFIRES),
            ANVIL_TAG(ANVIL),
            CONVERTABLE_TO_MUD_TAG(CONVERTABLE_TO_MUD),
            CROPS_TAG(CROPS),
            DAMPENS_VIBRATIONS_TAG(DAMPENS_VIBRATIONS),
            DOES_NOT_BLOCK_HOPPERS_TAG(DOES_NOT_BLOCK_HOPPERS),
            DRAGON_IMMUNE_TAG(DRAGON_IMMUNE),
            DRAGON_TRANSPARENT_TAG(DRAGON_TRANSPARENT),
            ENCHANTMENT_POWER_PROVIDER_TAG(ENCHANTMENT_POWER_PROVIDER),
            ENCHANTMENT_POWER_TRANSMITTER_TAG(ENCHANTMENT_POWER_TRANSMITTER),
            ENDERMAN_HOLDABLE_TAG(ENDERMAN_HOLDABLE),
            FALL_DAMAGE_RESETTING_TAG(FALL_DAMAGE_RESETTING),
            IMPERMEABLE_TAG(IMPERMEABLE),
            INFINIBURN_OVERWORLD_TAG(INFINIBURN_OVERWORLD),
            INFINIBURN_NETHER_TAG(INFINIBURN_NETHER),
            INFINIBURN_END_TAG(INFINIBURN_END),
            MAINTAINS_FARMLAND_TAG(MAINTAINS_FARMLAND),
            MANGROVE_LOGS_CAN_GROW_THROUGH_TAG(MANGROVE_LOGS_CAN_GROW_THROUGH),
            MANGROVE_ROOTS_CAN_GROW_THROUGH_TAG(MANGROVE_ROOTS_CAN_GROW_THROUGH),
            MOSS_REPLACEABLE_TAG(MOSS_REPLACEABLE),
            OCCLUDES_VIBRATION_SIGNALS_TAG(OCCLUDES_VIBRATION_SIGNALS),
            REPLACEABLE_TAG(REPLACEABLE),
            REPLACEABLE_BY_TREES_TAG(REPLACEABLE_BY_TREES),
            SKULK_REPLACEABLE_TAG(SCULK_REPLACEABLE),
            SMELTS_TO_GLASS_TAG(SMELTS_TO_GLASS),
            SNAPS_GOAT_HORN_TAG(SNAPS_GOAT_HORN),
            SNIFFER_DIGGABLE_TAG(SNIFFER_DIGGABLE_BLOCK),
            SNIFFER_EGG_HATCH_BOOST_TAG(SNIFFER_EGG_HATCH_BOOST),
            SNOW_LAYER_CAN_SURVIVE_ON_TAG(SNOW_LAYER_CAN_SURVIVE_ON),
            SNOW_LAYER_CANNOT_SURVIVE_ON_TAG(SNOW_LAYER_CANNOT_SURVIVE_ON),
            SOUL_FIRE_BASE_BLOCKS_TAG(SOUL_FIRE_BASE_BLOCKS),
            SOUL_SPEED_BLOCKS_TAG(SOUL_SPEED_BLOCKS),
            STRIDER_WARM_BLOCKS_TAG(STRIDER_WARM_BLOCKS),
            VIBRATION_RESONATORS_TAG(VIBRATION_RESONATORS),
            WITHER_IMMUNE_TAG(WITHER_IMMUNE),
            WITHER_SUMMON_BASE_BLOCKS_TAG(WITHER_SUMMON_BASE_BLOCKS),
        }
    }
    @Marker class SoundTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun camelSandStepSounds() {tags.add(Tags.CAMEL_SAND_STEP_SOUND_BLOCKS_TAG)}
        fun belowAndThisStepSoundsPlay() {tags.add(Tags.COMBINATION_STEP_SOUND_BLOCKS_TAG)}
        fun crystal() {tags.add(Tags.CRYSTAL_SOUND_BLOCKS_TAG)}
        fun stepSoundsInsideBlock() {tags.add(Tags.INSIDE_STEP_SOUND_BLOCKS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            CAMEL_SAND_STEP_SOUND_BLOCKS_TAG(CAMEL_SAND_STEP_SOUND_BLOCKS),
            COMBINATION_STEP_SOUND_BLOCKS_TAG(COMBINATION_STEP_SOUND_BLOCKS),
            CRYSTAL_SOUND_BLOCKS_TAG(CRYSTAL_SOUND_BLOCKS),
            INSIDE_STEP_SOUND_BLOCKS_TAG(INSIDE_STEP_SOUND_BLOCKS),
        }
    }
    @Marker class InteractableBlockTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun bed() {tags.add(Tags.BEDS_BLOCK_TAGS)}
        fun button() {tags.add(Tags.BUTTONS_TAG)}
        fun candleCake() {tags.add(Tags.CANDLE_CAKES_TAG)}
        fun candle() {tags.add(Tags.CANDLES_TAG)}
        fun cauldron() {tags.add(Tags.CAULDRON_TAG)}
        fun door() {tags.add(Tags.DOORS_TAG)}
        fun fenceGate() {tags.add(Tags.FENCE_GATES_TAG)}
        fun flowerPot() {tags.add(Tags.FLOWER_POTS_TAG)}
        fun pressurePlate() {tags.add(Tags.PRESSURE_PLATES_TAG)}
        fun stoneButton() {tags.add(Tags.STONE_BUTTONS_TAG)}
        fun trapdoor() {tags.add(Tags.TRAPDOORS_TAG)}
        fun woodenButton() {tags.add(Tags.WOODEN_BUTTONS_TAG)}
        fun woodenDoor() {tags.add(Tags.WOODEN_DOORS_TAG)}
        fun woodenPressurePlate() {tags.add(Tags.WOODEN_PRESSURE_PLATES_TAG)}
        fun woodenTrapdoor() {tags.add(Tags.WOODEN_TRAPDOORS_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            BEDS_BLOCK_TAGS(BEDS),
            BUTTONS_TAG(BUTTONS),
            CANDLE_CAKES_TAG(CANDLE_CAKES),
            CANDLES_TAG(CANDLES),
            CAULDRON_TAG(CAULDRONS),
            DOORS_TAG(DOORS),
            FENCE_GATES_TAG(FENCE_GATES),
            FLOWER_POTS_TAG(FLOWER_POTS),
            PRESSURE_PLATES_TAG(PRESSURE_PLATES),
            STONE_BUTTONS_TAG(STONE_BUTTONS),
            TRAPDOORS_TAG(TRAPDOORS),
            WOODEN_BUTTONS_TAG(WOODEN_BUTTONS),
            WOODEN_DOORS_TAG(WOODEN_DOORS),
            WOODEN_PRESSURE_PLATES_TAG(WOODEN_PRESSURE_PLATES),
            WOODEN_TRAPDOORS_TAG(WOODEN_TRAPDOORS),
        }
    }
    @Marker class MiscTagBuilder<T: Block> internal constructor(private val reg: BrokenReg, private val block: Block) {
        private val tags = hashSetOf<Tags>()

        internal fun add() {
            tags.forEach {
                it.add(reg, block)
            }
        }
        fun air() {tags.add(Tags.AIR_TAG)}
        fun banner() {tags.add(Tags.BANNERS_TAG)}
        fun beaconBase() {tags.add(Tags.BEACON_BASE_BLOCKS_TAG)}
        fun completesFindTreeTutorial() {tags.add(Tags.COMPLETES_FIND_TREE_TUTORIAL_TAG)}
        fun portal() {tags.add(Tags.PORTALS_TAG)}
        fun rail() {tags.add(Tags.RAILS_TAG)}
        fun underwaterBonemealable() {tags.add(Tags.UNDERWATER_BONEMEALS_TAG)}
        fun unstableBottomCenter() {tags.add(Tags.UNSTABLE_BOTTOM_CENTER_TAG)}

        private enum class Tags(override val tag: TagKey<Block>?) : VanillaBlockTagEnum {
            AIR_TAG(AIR),
            BANNERS_TAG(BANNERS),
            BEACON_BASE_BLOCKS_TAG(BEACON_BASE_BLOCKS),
            COMPLETES_FIND_TREE_TUTORIAL_TAG(COMPLETES_FIND_TREE_TUTORIAL),
            PORTALS_TAG(PORTALS),
            RAILS_TAG(RAILS),
            SHULKER_BOXES_TAG(SHULKER_BOXES),
            UNDERWATER_BONEMEALS_TAG(UNDERWATER_BONEMEALS),
            UNSTABLE_BOTTOM_CENTER_TAG(UNSTABLE_BOTTOM_CENTER),
        }
    }

    @DslMarker
    @Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
    private annotation class Marker
}
