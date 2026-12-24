package net.thebrokenscript.brokencore.api.registry.datagen

import com.google.gson.JsonObject
import kotlinx.coroutines.future.await
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.SoundManager
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.data.DefaultedMap

/**
 * A generator to automatically create `sounds.json`.
 */
open class SoundGenerator(output: PackOutput, parent: BrokenReg) : RegGenerator(output, parent),
    DataConsumer<SoundManager> {
    override suspend fun generate(cache: CachedOutput) {
        val data = parent.data.get(javaClass, ::SoundManager)
        val objs = DefaultedMap<String, JsonObject> { JsonObject() }

        for ((key, def) in data) {
            objs[key.namespace].add(key.path, def.serialize())
        }

        for ((id, obj) in objs) {
            DataProvider.saveStable(
                cache, obj, output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(id).resolve("sounds.json")
            ).await()
        }
    }
}
