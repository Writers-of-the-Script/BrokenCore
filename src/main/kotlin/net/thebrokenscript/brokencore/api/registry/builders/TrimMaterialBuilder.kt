package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.armortrim.TrimMaterial
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

@RegistryDslMarker
open class TrimMaterialBuilder(private val owner: BrokenReg, val name: String) {
    val id: ResourceLocation = owner.id(name)
    val key: ResourceKey<TrimMaterial> = ResourceKey.create(Registries.TRIM_MATERIAL, id)

    var ingredient: ResourceLocation? = null

    var lang: String? = null

    var color: Int = 0xFFFFFF

    var assetName: String = "${owner.modId}_$name"

    var palette: ResourceLocation = owner.id("trims/color_palettes/$name")

    var itemModelIndex: Float = 0.5f

    val overrides = linkedMapOf<String, String>()

    val extraPalettes = linkedMapOf<String, ResourceLocation>()

    private fun createJson(ingredient: ResourceLocation) = JsonObject().apply {
        addProperty("asset_name", assetName)
        add("description", JsonObject().apply {
            addProperty("translate", "trim_material.${id.namespace}.${id.path}")
            addProperty("color", "#%06X".format(color and 0xFFFFFF))
        })
        addProperty("ingredient", ingredient.toString())
        addProperty("item_model_index", itemModelIndex)
        if (overrides.isNotEmpty()) add("override_armor_materials", JsonObject().apply {
            overrides.forEach { [k, v] -> addProperty(k, v) }
        })
    }

    val palettes: Map<String, ResourceLocation> get() = linkedMapOf(assetName to palette) + extraPalettes

    open fun register(): ResourceKey<TrimMaterial> {
        val item = checkNotNull(ingredient) { "Trim material '$id' needs an ingredient" }

        owner.vanillaTag(Registries.ITEM, "trim_materials") { add(ResourceKey.create(Registries.ITEM, item)) }
        lang?.let { owner.data.lang["trim_material.${id.namespace}.${id.path}"] = it }

        owner.data.trims.register {
            owner.data.trims.accept("data/${id.namespace}/trim_material/${id.path}.json" to createJson(item))
        }

        owner.trimMaterials += this
        return key
    }

    fun configure(block: InstanceConsumer<TrimMaterialBuilder>): ResourceKey<TrimMaterial> =
        gluedApply(block).register()
}
