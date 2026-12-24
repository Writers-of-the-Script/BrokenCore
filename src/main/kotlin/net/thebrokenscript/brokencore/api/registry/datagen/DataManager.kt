package net.thebrokenscript.brokencore.api.registry.datagen

import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.ConstructedAssetManager
import net.thebrokenscript.brokencore.api.datagen.data.LangManager
import net.thebrokenscript.brokencore.api.datagen.data.SoundManager
import net.thebrokenscript.brokencore.api.datagen.data.TagManager
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import java.util.concurrent.ConcurrentHashMap

/**
 * The manager of all registered data that needs datagen in a [BrokenReg] instance.
 */
class DataManager {
    /**
     * A map associating generator classes with their data.
     */
    private val map = ConcurrentHashMap<Class<out DataConsumer<*>>, Any>()

    /**
     * Get the data for a consumer.
     */
    @Suppress("UNCHECKED_CAST")
    operator fun <T, C : DataConsumer<T>> get(clazz: Class<C>): T? = map[clazz] as? T

    /**
     * Get the data for a consumer.
     */
    @Suppress("UNCHECKED_CAST")
    fun <T, C : DataConsumer<T>> get(clazz: Class<C>, default: () -> T): T =
        map.computeIfAbsent(clazz) { default()!! } as T

    // Our stuff

    val advancements get() = get(AdvancementGenerator::class.java, ::ConstructedAssetManager)
    val blockModels get() = get(BlockModelGenerator::class.java, ::ConstructedAssetManager)
    val blockStates get() = get(BlockStateGenerator::class.java, ::ConstructedAssetManager)
    val itemModels get() = get(ItemModelGenerator::class.java, ::ConstructedAssetManager)
    val jukeboxSongs get() = get(JukeboxSongGenerator::class.java, ::ConstructedAssetManager)
    val damageTypes get() = get(DamageTypeGenerator::class.java, ::ConstructedAssetManager)
    val lootTables get() = get(LootTableGenerator::class.java, ::ConstructedAssetManager)
    val recipes get() = get(RecipeGenerator::class.java, ::ConstructedAssetManager)
    val trims get() = get(TrimGenerator::class.java, ::ConstructedAssetManager)
    val lang get() = get(LangGenerator::class.java, ::LangManager)
    val tags get() = get(TagGenerator::class.java, ::TagManager)
    val vanillaTags get() = get(VanillaTagGenerator::class.java, ::TagManager)
    val builtInTags get() = get(BuiltInTagGenerator::class.java, ::TagManager)
    val sounds get() = get(SoundGenerator::class.java, ::SoundManager)
}