package net.thebrokenscript.brokencore.api.registry.datagen

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.future.await
import net.minecraft.core.registries.Registries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.datagen.BaseDataGenerator
import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.TagManager
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.BlockTagsBuilder
import net.thebrokenscript.brokencore.api.registry.builders.ItemTagsBuilder
import kotlin.jvm.optionals.getOrNull

/**
 * A generator to create tag files for tags registered in the [BrokenReg] instance.
 */
open class TagGenerator(output: PackOutput, protected val parent: BrokenReg) : BaseDataGenerator(output),
    DataConsumer<TagManager> {

    private val paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags")

    override suspend fun generate(cache: CachedOutput) {
        val entries = parent.data.get(javaClass, ::TagManager)

        if (entries.isEmpty()) return

        for (tag in entries) {
            val values = JsonArray()

            for (entry in tag.entries) entry.unwrapKey().getOrNull()?.location()?.toString()?.let { values.add(it) }

            for (entry in tag.tagEntries) values.add("#${entry.location}")

            for (key in tag.keyEntries) values.add(key.location().toString())

            for (loc in tag.optionalEntries) {
                val optObj = JsonObject()
                optObj.addProperty("id", loc.toString())
                optObj.addProperty("required", false)
                values.add(optObj)
            }

            val obj = JsonObject()

            obj.addProperty("replace", false)

            obj.add("values", values)

            DataProvider.saveStable(
                cache, obj, paths.json(
                    tag.key.location.withPrefix(tag.key.registry.location().path + "/")
                )
            ).await()
        }
    }
}

class VanillaTagGenerator(output: PackOutput, parent: BrokenReg) : TagGenerator(output, parent) {
    private val paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags")

    override suspend fun generate(cache: CachedOutput) {
        parent.vanillaBlockTags.forEach { (entry, consumer) ->
            BlockTagsBuilder<Block>(parent, entry.value()).gluedApply(consumer)
        }

        parent.vanillaItemTags.forEach { (entry, consumer) ->
            ItemTagsBuilder<Item>(parent, entry.value()).gluedApply(consumer)
        }

        val entries = parent.data.get(javaClass, ::TagManager)

        if (entries.isEmpty()) return

        for (tag in entries) {
            val values = JsonArray()

            for (entry in tag.entries) entry.unwrapKey().getOrNull()?.location()?.toString()?.let { values.add(it) }

            for (entry in tag.tagEntries) values.add("#${entry.location}")

            for (key in tag.keyEntries) values.add(key.location().toString())

            for (loc in tag.optionalEntries) {
                val optObj = JsonObject()
                optObj.addProperty("id", loc.toString())
                optObj.addProperty("required", false)
                values.add(optObj)
            }

            val obj = JsonObject()

            obj.addProperty("replace", false)

            obj.add("values", values)
            DataProvider.saveStable(
                cache, obj, paths.json(
                    ResourceLocation.withDefaultNamespace(tag.key.location.path)
                        .withPrefix(tag.key.registry.location().path + "/")
                )
            ).await()
        }
    }
}

class BuiltInTagGenerator(output: PackOutput, parent: BrokenReg) : TagGenerator(output, parent) {
    private val paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "tags")

    override suspend fun generate(cache: CachedOutput) {
        parent.vanillaBlockTags.forEach { (entry, consumer) ->
            BlockTagsBuilder<Block>(parent, entry.value()).gluedApply(consumer)
        }

        parent.vanillaItemTags.forEach { (entry, consumer) ->
            ItemTagsBuilder<Item>(parent, entry.value()).gluedApply(consumer)
        }

        val entries = parent.data.get(javaClass, ::TagManager)

        if (entries.isEmpty()) return

        for (tag in entries) {
            val values = JsonArray()

            for (entry in tag.entries) entry.unwrapKey().getOrNull()?.location()?.toString()?.let { values.add(it) }

            for (entry in tag.tagEntries) values.add("#${entry.location}")

            for (key in tag.keyEntries) values.add(key.location().toString())

            for (loc in tag.optionalEntries) {
                val optObj = JsonObject()
                optObj.addProperty("id", loc.toString())
                optObj.addProperty("required", false)
                values.add(optObj)
            }

            val obj = JsonObject()

            obj.addProperty("replace", false)

            obj.add("values", values)
            DataProvider.saveStable(
                cache, obj, paths.json(
                    BCApi.id(tag.key.location.path)
                        .withPrefix(tag.key.registry.location().path + "/")
                )
            ).await()
        }
    }

    internal companion object {
        val validBuiltInTags = hashMapOf<ResourceKey<*>, HashSet<String>>(
            Registries.DAMAGE_TYPE to hashSetOf(
                "bypasses_totem"
            )
        )
    }
}