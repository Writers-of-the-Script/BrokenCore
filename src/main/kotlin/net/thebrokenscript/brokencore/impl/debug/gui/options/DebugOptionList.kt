package net.thebrokenscript.brokencore.impl.debug.gui.options

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ContainerObjectSelectionList
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions

class DebugOptionList(private val parent: DebugOptionsScreen) : ContainerObjectSelectionList<AbstractDebugOptionEntry>(
    Minecraft.getInstance(), parent.width, parent.layout.contentHeight, parent.layout.headerHeight, 20
) {
    init {
        updateSearch("")
    }

    override fun getRowWidth() = 350
    fun refreshEntries() = children().forEach { it.refreshEntry() }
    private fun notifyListUpdated() = parent.triggerImmediateNarration(true)

    fun updateSearch(filter: String) {
        clearEntries()

        for ((key, opt) in DebugOptions.allStandalone) {
            if (!key.contains(filter)) continue

            addEntry(DebugOptionEntryBasic(parent, opt))
        }

        for ((category, group) in DebugOptions.allGroups) {
            if (
                !group.children.keys.any { it.contains(filter) } &&
                !group.texts.keys.any { it.contains(filter) } &&
                !"enabled".contains(filter) &&
                !category.contains(filter)
            ) continue

            addEntry(DebugCategoryEntry(Component.translatable("debug.option_entry.${BCApi.MOD_ID}.$category")))

            if ("enabled".contains(filter) || category.contains(filter)) {
                addEntry(DebugOptionEntryBasic(parent, group, "${group.name}.enabled"))
            }

            for ((key, opt) in group.children) {
                if (!key.contains(filter) && !category.contains(filter)) continue

                addEntry(DebugOptionEntryBasic(parent, opt))
            }

            for ((key, opt) in group.texts) {
                if (!key.contains(filter) && !category.contains(filter)) continue

                addEntry(DebugOptionEntryTextStatus(parent, opt))
            }
        }

        notifyListUpdated()
    }
}