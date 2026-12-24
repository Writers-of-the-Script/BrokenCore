package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.FocusableTextWidget
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.dsl.MC

class DebugScreenCategoryEntry(category: Component) : AbstractDebugScreenOptionEntry() {
    // this is a shitty hack but FocusableTextWidget requires a max width, so fuck it, 9999 pixels
    private val widget = FocusableTextWidget(9999, category, MC.font, false, 4)

    override fun render(
        graphics: GuiGraphics,
        index: Int,
        y: Int,
        x: Int,
        width: Int,
        height: Int,
        mouseX: Int,
        mouseY: Int,
        hovered: Boolean,
        partialTick: Float
    ) {
        widget.setPosition(x + width / 2 - widget.getWidth() / 2, y + (height / 2) - widget.getHeight() / 2)
        widget.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun children(): MutableList<out GuiEventListener> = mutableListOf(widget)
    override fun narratables(): MutableList<out NarratableEntry> = mutableListOf(widget)
    override fun refreshEntry() {}
}