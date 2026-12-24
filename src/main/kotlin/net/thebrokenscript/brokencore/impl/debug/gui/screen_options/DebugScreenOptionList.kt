package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import it.unimi.dsi.fastutil.floats.FloatComparators
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ContainerObjectSelectionList
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugEntryCategory
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntries
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry

class DebugScreenOptionList(private val parent: DebugScreenOptionsScreen) : ContainerObjectSelectionList<AbstractDebugScreenOptionEntry>(
    Minecraft.getInstance(), parent.width, parent.layout.contentHeight, parent.layout.headerHeight, 20
) {
    init {
        updateSearch("")
    }

    override fun getRowWidth() = 350
    fun refreshEntries() = children().forEach { it.refreshEntry() }
    private fun notifyListUpdated() = parent.triggerImmediateNarration(true)

    fun updateSearch(value: String) {
        clearEntries()

        val all = DebugScreenEntries.allEntries().entries.toMutableList()

        all.sortWith(COMPARATOR)

        var currentCategory: DebugEntryCategory? = null

        for ((key, entry) in all) {
            if (key.path.contains(value)) {
                val newCategory = entry.category()

                if (newCategory != currentCategory) {
                    addEntry(DebugScreenCategoryEntry(newCategory.label))
                    currentCategory = newCategory
                }

                addEntry(DebugScreenOptionEntry(parent, key))
            }
        }

        notifyListUpdated()
    }

    companion object {
        private val COMPARATOR: Comparator<Map.Entry<ResourceLocation, DebugScreenEntry>> = Comparator { o1, o2 ->
            val byCategory =
                FloatComparators.NATURAL_COMPARATOR.compare(o1.value.category().sortKey, o2.value.category().sortKey)

            if (byCategory != 0) byCategory else o1.key.compareTo(o2.key)
        }
    }
}