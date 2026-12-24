package net.thebrokenscript.brokencore.api.registry.datagen

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.data.CachedOutput
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.registry.BrokenReg

open class TrimGenerator(output: PackOutput, parent: BrokenReg) : ConstructedAssetGenerator(output, parent)

open class TrimAtlasGenerator(output: PackOutput, parent: BrokenReg) : RegGenerator(output, parent) {
    override suspend fun generate(cache: CachedOutput) {
        val patterns = parent.trimPatterns
        val materials = parent.trimMaterials
        if (patterns.isEmpty() && materials.isEmpty()) return

        val ownPalettes = linkedMapOf<String, String>()
        materials.forEach { m -> m.palettes.forEach { (suffix, tex) -> ownPalettes[suffix] = tex.toString() } }

        val sources = JsonArray()
        if (patterns.isNotEmpty()) {
            val textures = patterns.flatMap { p ->
                listOf("${p.id.namespace}:trims/models/armor/${p.id.path}", "${p.id.namespace}:trims/models/armor/${p.id.path}_leggings")
            }
            sources.add(source(textures, VANILLA_PALETTES.associateWith { "trims/color_palettes/$it" } + ownPalettes))
        }
        if (ownPalettes.isNotEmpty()) {
            val textures = VANILLA_PATTERNS.flatMap { listOf("trims/models/armor/$it", "trims/models/armor/${it}_leggings") }
            sources.add(source(textures, ownPalettes))
        }

        cache.saveJsons(mapOf("assets/minecraft/atlases/armor_trims.json" to JsonObject().apply { add("sources", sources) }))
    }

    private fun source(textures: List<String>, permutations: Map<String, String>) = JsonObject().apply {
        addProperty("type", "paletted_permutations")
        add("textures", JsonArray().apply { textures.forEach(::add) })
        addProperty("palette_key", "trims/color_palettes/trim_palette")
        add("permutations", JsonObject().apply { permutations.forEach { (k, v) -> addProperty(k, v) } })
    }

    companion object {
        val VANILLA_PATTERNS = listOf(
            "sentry", "dune", "coast", "wild", "ward", "eye", "vex", "tide", "snout", "rib", "spire",
            "wayfinder", "shaper", "silence", "raiser", "host", "flow", "bolt"
        )
        val VANILLA_PALETTES = listOf(
            "quartz", "iron", "gold", "diamond", "netherite", "redstone", "copper", "emerald", "lapis", "amethyst",
            "iron_darker", "gold_darker", "diamond_darker", "netherite_darker"
        )
    }
}
