package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.SmithingTemplateItem
import net.minecraft.world.item.armortrim.TrimPattern
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

@RegistryDslMarker
open class TrimPatternBuilder(private val owner: BrokenReg, val name: String) {
    val id: ResourceLocation = owner.id(name)
    val key: ResourceKey<TrimPattern> = ResourceKey.create(Registries.TRIM_PATTERN, id)

    var lang: String? = null

    var decal = false

    var template = true

    var templateLang: String? = null

    var templateItem: ResourceLocation? = null

    var recipe = true

    var templateConfig: InstanceConsumer<ItemBuilder<SmithingTemplateItem>> = InstanceConsumer {}

    private fun createJson(template: ResourceLocation) = JsonObject().apply {
        addProperty("asset_id", id.toString())
        add("description", JsonObject().apply { addProperty("translate", "trim_pattern.${id.namespace}.${id.path}") })
        addProperty("template_item", template.toString())
        addProperty("decal", decal)
    }

    private fun recipeJson(template: ResourceLocation) = JsonObject().apply {
        addProperty("type", "minecraft:smithing_trim")
        add("template", JsonObject().apply { addProperty("item", template.toString()) })
        add("base", JsonObject().apply { addProperty("tag", "minecraft:trimmable_armor") })
        add("addition", JsonObject().apply { addProperty("tag", "minecraft:trim_materials") })
    }

    open fun register(): ResourceKey<TrimPattern> {
        val templateId = templateItem ?: run {
            check(template) { "Trim pattern '$id' has template = false but no templateItem" }
            val itemName = "${name}_armor_trim_smithing_template"
            val patternKey = key
            val itemLang = templateLang ?: "Smithing Template"
            val extra = templateConfig
            owner.item(itemName, { SmithingTemplateItem.createArmorTrimTemplate(patternKey) }) {
                lang = itemLang
                gluedApply(extra)
            }
            owner.id(itemName)
        }

        owner.vanillaTag(Registries.ITEM, "trim_templates") { add(ResourceKey.create(Registries.ITEM, templateId)) }
        lang?.let { owner.data.lang["trim_pattern.${id.namespace}.${id.path}"] = it }

        owner.data.trims.register {
            owner.data.trims.accept("data/${id.namespace}/trim_pattern/${id.path}.json" to createJson(templateId))
        }
        if (recipe) owner.data.recipes.register {
            owner.data.recipes.accept(
                "data/${id.namespace}/recipe/${templateId.path}_smithing_trim.json" to recipeJson(templateId)
            )
        }

        owner.trimPatterns += this
        return key
    }

    fun configure(block: InstanceConsumer<TrimPatternBuilder>): ResourceKey<TrimPattern> = gluedApply(block).register()
}
