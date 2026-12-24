package net.thebrokenscript.brokencore.api.registry.builders

import com.mojang.serialization.JsonOps
import net.minecraft.advancements.*
import net.minecraft.advancements.critereon.ImpossibleTrigger
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.thebrokenscript.brokencore.api.dsl.encodeOrThrow
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.LangUtil
import java.util.*

@RegistryDslMarker
class AdvancementBuilder(parent: BrokenReg, name: String) :
    SimpleBuilder<AdvancementBuilder, Advancement>(parent, Registries.ADVANCEMENT, name) {
    /**
     * The name/title of the advancement, localized for `en_us`.
     * The language key is `"advancement.${id.namespace}.${id.path}.title"`.
     */
    @JvmField
    var title: String? = LangUtil.getAutomaticName(id)

    /**
     * The description of the advancement, localized for `en_us`.
     * The language key is `"advancement.${id.namespace}.${id.path}.desc"`.
     */
    @JvmField
    var desc: String? = null

    /**
     * A getter for the advancement's icon item.
     */
    @JvmField
    var icon: () -> ItemStack = { Items.STONE.defaultInstance }

    /**
     * The background image for the advancement.
     */
    @JvmField
    var background: ResourceLocation? = null

    /**
     * The advancement type.
     */
    @JvmField
    var type = AdvancementType.TASK

    /**
     * Whether to show the advancement rewarded toast or not.
     */
    @JvmField
    var showToast = true

    /**
     * Whether to announce getting the advancement in chat.
     */
    @JvmField
    var announceChat = true

    /**
     * Whether the advancement should be hidden in the advancements menu.
     */
    @JvmField
    var hidden = false

    /**
     * The criteria for getting the advancement.
     */
    @JvmField
    var criteria = mutableMapOf<String, Criterion<*>>()

    private val titleLang get() = "advancement.${id.namespace}.${id.path}.title"
    private val descLang get() = "advancement.${id.namespace}.${id.path}.desc"

    /**
     * Explicitly force the data generator to not generate a title or a description for this advancement.
     */
    fun noLang() = apply {
        title = null
        desc = null
    }

    override fun createObject(): Advancement = Advancement.Builder().display(
        DisplayInfo(
            icon(),
            Component.translatable(titleLang),
            Component.translatable(descLang),
            Optional.ofNullable(background),
            type,
            showToast,
            announceChat,
            hidden
        )
    ).apply {
        if (criteria.isEmpty()) criteria["_empty"] =
            CriteriaTriggers.IMPOSSIBLE.createCriterion(ImpossibleTrigger.TriggerInstance())

        for ((k, v) in criteria) {
            addCriterion(k, v)
        }
    }.build(id).value

    override fun register() = super.register().also {
        title?.let { parent.data.lang[titleLang] = it }
        desc?.let { parent.data.lang[descLang] = it }

        parent.data.advancements.register {
            parent.data.advancements.accept(
                "data/${id.namespace}/advancement/${id.path}.json" to Advancement.CODEC.encodeOrThrow(
                    JsonOps.INSTANCE, createObject()
                )
            )
        }
    }
}