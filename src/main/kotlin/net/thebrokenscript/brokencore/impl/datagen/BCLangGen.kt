package net.thebrokenscript.brokencore.impl.datagen

import com.google.common.collect.ImmutableMap
import com.google.gson.JsonObject
import kotlinx.coroutines.future.await
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.locale.Language
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.datagen.BaseDataGenerator
import net.thebrokenscript.brokencore.api.util.Rdh

class BCLangGen(output: PackOutput) : BaseDataGenerator(output) {
    private val paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "lang")

    override suspend fun generate(cache: CachedOutput) {
        val rdh = JsonObject()
        val lang = loadEnglishLang()

        for ([k, v] in lang) {
            rdh.addProperty(k, Rdh.rdhify(v))
        }

        DataProvider.saveStable(cache, rdh, paths.json(ResourceLocation.withDefaultNamespace("en_rdh"))).await()
    }

    private fun loadEnglishLang(): ImmutableMap<String, String> {
        val builder = ImmutableMap.builder<String, String>()

        Language::class.java
            .getResourceAsStream("/assets/minecraft/lang/en_us.json")
            .use { Language.loadFromJson(it!!, builder::put) }

        return builder.build()
    }
}