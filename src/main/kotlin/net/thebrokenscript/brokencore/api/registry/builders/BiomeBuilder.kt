package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.biome.*
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.DynamicContext
import net.thebrokenscript.brokencore.api.registry.objects.DynamicEntry

/**
 * DSL for a [Biome], registered at runtime (no JSON).
 */
class BiomeBuilder internal constructor(private val reg: BrokenReg, val name: String) {
    var precipitation = true
    var temperature = 0.5f
    var downfall = 0.5f
    var temperatureModifier = Biome.TemperatureModifier.NONE

    /** Vanilla default is 0.1. */
    var creatureSpawnProbability = 0.1f

    private val effects = BiomeEffectsBuilder()
    private val spawns = BiomeSpawnsBuilder()
    private val features = mutableListOf<Pair<GenerationStep.Decoration, ResourceKey<PlacedFeature>>>()
    private val carvers = mutableListOf<Pair<GenerationStep.Carving, ResourceKey<ConfiguredWorldCarver<*>>>>()

    fun effects(config: BiomeEffectsBuilder.() -> Unit) = effects.config()

    fun spawns(config: BiomeSpawnsBuilder.() -> Unit) = spawns.config()

    fun feature(step: GenerationStep.Decoration, key: ResourceKey<PlacedFeature>) {
        features += step to key
    }

    /** A placed feature from this mod's namespace. */
    fun feature(step: GenerationStep.Decoration, name: String) =
        feature(step, ResourceKey.create(Registries.PLACED_FEATURE, reg.id(name)))

    fun carver(step: GenerationStep.Carving, key: ResourceKey<ConfiguredWorldCarver<*>>) {
        carvers += step to key
    }

    /** A configured carver from this mod's namespace. */
    fun carver(step: GenerationStep.Carving, name: String) =
        carver(step, ResourceKey.create(Registries.CONFIGURED_CARVER, reg.id(name)))

    internal fun register(): DynamicEntry<Biome> {
        effects.validate(reg.id(name))
        return reg.dynamic(Registries.BIOME, name, ::build)
    }

    private fun build(ctx: DynamicContext): Biome {
        val generation = BiomeGenerationSettings.Builder(
            ctx.lookup(Registries.PLACED_FEATURE),
            ctx.lookup(Registries.CONFIGURED_CARVER)
        )
        features.forEach { [step, key] -> generation.addFeature(step, key) }
        carvers.forEach { [step, key] -> generation.addCarver(step, key) }

        return Biome.BiomeBuilder()
            .hasPrecipitation(precipitation)
            .temperature(temperature)
            .downfall(downfall)
            .temperatureAdjustment(temperatureModifier)
            .specialEffects(effects.build())
            .mobSpawnSettings(spawns.build(creatureSpawnProbability))
            .generationSettings(generation.build())
            .build()
    }
}

class BiomeEffectsBuilder internal constructor() {
    /** Required. */
    var sky: Int? = null

    /** Required. */
    var fog: Int? = null

    var water = 0x3F76E4
    var waterFog = 0x050533
    var grass: Int? = null
    var foliage: Int? = null
    var grassModifier = BiomeSpecialEffects.GrassColorModifier.NONE

    private var ambientLoop: ResourceLocation? = null
    private var mood: (() -> AmbientMoodSettings)? = null

    /** Looping ambient sound */
    fun ambientLoop(sound: ResourceLocation) {
        ambientLoop = sound
    }

    /** Vanilla cave defaults: 6000, 8, 2.0. */
    fun mood(
        sound: Holder<SoundEvent> = SoundEvents.AMBIENT_CAVE,
        tickDelay: Int = 6000,
        blockSearchExtent: Int = 8,
        offset: Double = 2.0
    ) {
        mood = { AmbientMoodSettings(sound, tickDelay, blockSearchExtent, offset) }
    }

    internal fun validate(id: ResourceLocation) {
        checkNotNull(sky) { "Biome '$id' is missing a sky color" }
        checkNotNull(fog) { "Biome '$id' is missing a fog color" }
    }

    internal fun build(): BiomeSpecialEffects {
        val b = BiomeSpecialEffects.Builder()
            .skyColor(sky!!)
            .fogColor(fog!!)
            .waterColor(water)
            .waterFogColor(waterFog)
            .grassColorModifier(grassModifier)

        grass?.let(b::grassColorOverride)
        foliage?.let(b::foliageColorOverride)
        ambientLoop?.let { id ->
            b.ambientLoopSound(
                BuiltInRegistries.SOUND_EVENT.getHolder(ResourceKey.create(Registries.SOUND_EVENT, id))
                    .orElseThrow { IllegalStateException("Unknown sound event '$id'") }
            )
        }
        mood?.let { b.ambientMoodSound(it()) }

        return b.build()
    }
}

class BiomeSpawnsBuilder internal constructor() {
    private class Spawn(
        val category: MobCategory,
        val entity: () -> EntityType<*>,
        val weight: Int,
        val min: Int,
        val max: Int
    )

    /**
     * This is mostly for specialized use-cases.
     * please, prefer using [EntityBuilder.biomeSpawn] for ease of use
     */

    private val spawns = mutableListOf<Spawn>()

    fun spawn(category: MobCategory, entity: () -> EntityType<*>, weight: Int, min: Int = 1, max: Int = 1) {
        spawns += Spawn(category, entity, weight, min, max)
    }

    fun spawn(category: MobCategory, entity: ResourceLocation, weight: Int, min: Int = 1, max: Int = 1) =
        spawn(category, {
            BuiltInRegistries.ENTITY_TYPE.getOptional(entity)
                .orElseThrow { IllegalStateException("Unknown entity type '$entity'") }
        }, weight, min, max)

    fun monster(entity: () -> EntityType<*>, weight: Int, min: Int = 1, max: Int = 1) =
        spawn(MobCategory.MONSTER, entity, weight, min, max)

    fun monster(entity: ResourceLocation, weight: Int, min: Int = 1, max: Int = 1) =
        spawn(MobCategory.MONSTER, entity, weight, min, max)

    fun creature(entity: () -> EntityType<*>, weight: Int, min: Int = 1, max: Int = 1) =
        spawn(MobCategory.CREATURE, entity, weight, min, max)

    fun creature(entity: ResourceLocation, weight: Int, min: Int = 1, max: Int = 1) =
        spawn(MobCategory.CREATURE, entity, weight, min, max)

    internal fun build(creatureSpawnProbability: Float): MobSpawnSettings {
        val b = MobSpawnSettings.Builder().creatureGenerationProbability(creatureSpawnProbability)
        spawns.forEach { b.addSpawn(it.category, MobSpawnSettings.SpawnerData(it.entity(), it.weight, it.min, it.max)) }
        return b.build()
    }
}
