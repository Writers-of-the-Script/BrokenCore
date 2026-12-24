package net.thebrokenscript.brokencore.impl.debug.gui.options

import com.google.common.collect.Lists
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.format
import net.thebrokenscript.brokencore.api.dsl.italic
import net.thebrokenscript.brokencore.impl.debug.DebugLang
import net.thebrokenscript.brokencore.impl.debug.config.DebugOption

class DebugOptionEntryBasic(
    private val parent: DebugOptionsScreen,
    private val entry: DebugOption,
    overrideName: String? = null,
) : AbstractDebugOptionEntry() {
    private val children: MutableList<AbstractWidget> = Lists.newArrayList()
    private val on: CycleButton<Boolean>
    private val off: CycleButton<Boolean>
    private val name: Component
    private val isAllowed: Boolean = entry.enabled

    init {
        val display = Component.translatable("debug.option_entry.${BCApi.MOD_ID}.${overrideName ?: entry.name}")

        name = if (isAllowed) display else display.italic

        on = CycleButton
            .booleanBuilder(
                DebugLang.ITEM_ON.copy().withColor(0xFFDF5050.toInt()),
                DebugLang.ITEM_ON.copy().withColor(0xFFBABABA.toInt()),
            )
            .displayOnlyValue()
            .withCustomNarration(::narrateButton)
            .create(10, 5, BUTTON_WIDTH, 16, name) { _, _ ->
                setValue(true)
            }

        off = CycleButton
            .booleanBuilder(
                DebugLang.ITEM_OFF.copy().withColor(0xFFFFFFFF.toInt()),
                DebugLang.ITEM_OFF.copy().withColor(0xFFBABABA.toInt()),
            )
            .displayOnlyValue()
            .withCustomNarration(::narrateButton)
            .create(10, 5, BUTTON_WIDTH, 16, name) { _, _ ->
                setValue(false)
            }

        children.add(off)
        children.add(on)

        refreshEntry()
    }

    fun narrateButton(booleanCycleButton: CycleButton<Boolean>): MutableComponent {
        val status = entry.enabled
        val current = ((if (status) DebugLang.ITEM_ON_DESC else DebugLang.ITEM_OFF_DESC) format name)!!

        return CommonComponents.optionNameValue(current, booleanCycleButton.message)
    }

    fun setValue(value: Boolean) {
        entry.enabled = value

        for (profileButton in parent.profileButtons) {
            profileButton.active = true
        }

        refreshEntry()
    }

    override fun children(): MutableList<out GuiEventListener> = children
    override fun narratables(): MutableList<out NarratableEntry> = children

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
        graphics.drawString(MC.font, name, x, y + 5, if (isAllowed) -1 else -8355712)

        val buttonsStartX = x + width - off.getWidth() - on.getWidth()

        if (!isAllowed && hovered && mouseX < buttonsStartX) {
            graphics.renderTooltip(MC.font, DebugLang.OPTION_NOT_ALLOWED, mouseX, mouseY)
        }

        off.x = buttonsStartX
        on.x = off.x + off.getWidth()

        on.y = y
        off.y = y

        on.render(graphics, mouseX, mouseY, partialTick)
        off.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun refreshEntry() {
        val status = entry.enabled

        on.value = status
        off.value = !status

        on.active = !on.getValue()
        off.active = !off.getValue()
    }

    companion object {
        private const val BUTTON_WIDTH = 60
    }
}