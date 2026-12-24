package net.thebrokenscript.brokencore.api.client.gui.settings

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.misc.DropdownList

data class DropdownListSettings(
    val bgSprite: ResourceLocation,
    val bgScaling: SpriteScalingSettings,
    val bgHeight: Int,
    val previewSettings: TextPanelButtonSettings,
    val entrySettings: LabelButtonSettings,
    val scrollContainerSettings: ScrollContainerSettings,
) {
    fun create(emptyPreviewText: String, callback: (selectedText: String) -> Unit) =
        DropdownList(emptyPreviewText, this, callback)


}