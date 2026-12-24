package net.thebrokenscript.brokencore.api.registry.datagen

import com.google.gson.JsonObject
import kotlinx.coroutines.future.await
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.datagen.BaseDataGenerator
import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.LangManager
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.util.LangUtil
import net.thebrokenscript.brokencore.api.util.Rdh

/**
 * A generator for language files.
 * Generates both `en_us` and `en_ud` by default.
 */
open class LangGenerator(output: PackOutput, protected val parent: BrokenReg) : BaseDataGenerator(output),
    DataConsumer<LangManager> {
    private val paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "lang")

    override suspend fun generate(cache: CachedOutput) {
        val entries = parent.data.get(javaClass, ::LangManager)

        if (entries.isEmpty()) return

        val english = JsonObject()
        val upsideDown = JsonObject()
        val rdh = JsonObject()

        for ((k, v) in entries) {
            english.addProperty(k, v)
            upsideDown.addProperty(k, LangUtil.toUpsideDown(v))
            rdh.addProperty(k, Rdh.rdhify(v))
        }

        DataProvider.saveStable(cache, english, paths.json(parent.id("en_us"))).await()
        DataProvider.saveStable(cache, upsideDown, paths.json(parent.id("en_ud"))).await()
        DataProvider.saveStable(cache, rdh, paths.json(parent.id("en_rdh"))).await()
    }
}
