package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

/**
 * A builder for a creative tab.
 */
@RegistryDslMarker
class CreativeTabBuilder(parent: BrokenReg, name: String) : SimpleBuilder<CreativeTabBuilder, CreativeModeTab>(
    parent, Registries.CREATIVE_MODE_TAB, name
) {
    /**
     * The language key for the title.
     */
    private val titleKey = "itemGroup.${id.namespace}.${id.path}"

    /**
     * The tab's icon, which is a getter for an [ItemStack].
     */
    @JvmField
    var icon: (() -> ItemStack)? = null

    /**
     * The tab's title.
     * If this is null, no language key will be generated.
     */
    @JvmField
    var title: String? = null

    override fun createObject(): CreativeModeTab = PlatformRegistries.INSTANCE.creativeTabBuilder().apply {
        icon?.let { icon(it) }
        title?.let { title(Component.translatable(titleKey)) }
    }.build()

    override fun register() = super.register().also {
        title?.let { parent.data.lang[titleKey] = it }
    }
}