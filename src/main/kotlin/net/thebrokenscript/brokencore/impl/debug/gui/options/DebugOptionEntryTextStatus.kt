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
import net.thebrokenscript.brokencore.impl.debug.config.DebugTextOption
import net.thebrokenscript.brokencore.impl.debug.config.DebugTextStatus

class DebugOptionEntryTextStatus(
    private val parent: DebugOptionsScreen,
    private val entry: DebugTextOption,
    overrideName: String? = null,
) : AbstractDebugOptionEntry() {
    private val children: MutableList<AbstractWidget> = Lists.newArrayList()
    private val off: CycleButton<Boolean>
    private val forSelected: CycleButton<Boolean>
    private val forAll: CycleButton<Boolean>
    private val name: Component
    private val status: DebugTextStatus = entry.status

    init {
        val display = Component.translatable("debug.option_entry.${BCApi.MOD_ID}.${overrideName ?: entry.name}")

        name = if (status != DebugTextStatus.OFF) display else display.italic

        off = CycleButton.booleanBuilder(
                DebugLang.TEXT_OFF.copy().withColor(0xFFDF5050.toInt()),
                DebugLang.TEXT_OFF.copy().withColor(0xFFBABABA.toInt()),
            ).displayOnlyValue().withCustomNarration(::narrateButton).create(10, 5, BUTTON_WIDTH, 16, name) { _, _ ->
                setValue(DebugTextStatus.OFF)
            }

        forSelected = CycleButton.booleanBuilder(
                DebugLang.TEXT_FOR_SEL.copy().withColor(0xFFFFFFFF.toInt()),
                DebugLang.TEXT_FOR_SEL.copy().withColor(0xFFBABABA.toInt()),
            ).displayOnlyValue().withCustomNarration(::narrateButton).create(10, 5, BUTTON_WIDTH, 16, name) { _, _ ->
                setValue(DebugTextStatus.SHOW_FOR_SELECTED)
            }

        forAll = CycleButton.booleanBuilder(
                DebugLang.TEXT_FOR_ALL.copy().withColor(0xFFFFFFFF.toInt()),
                DebugLang.TEXT_FOR_ALL.copy().withColor(0xFFBABABA.toInt()),
            ).displayOnlyValue().withCustomNarration(::narrateButton).create(10, 5, BUTTON_WIDTH, 16, name) { _, _ ->
                setValue(DebugTextStatus.SHOW_FOR_ALL)
            }

        children.add(off)
        children.add(forSelected)
        children.add(forAll)

        refreshEntry()
    }

    fun narrateButton(booleanCycleButton: CycleButton<Boolean>): MutableComponent {
        val status = entry.status

        val current = (when (status) {
            DebugTextStatus.OFF -> DebugLang.TEXT_OFF_DESC
            DebugTextStatus.SHOW_FOR_SELECTED -> DebugLang.TEXT_FOR_SEL_DESC
            DebugTextStatus.SHOW_FOR_ALL -> DebugLang.TEXT_FOR_ALL_DESC
        } format name)!!

        return CommonComponents.optionNameValue(current, booleanCycleButton.message)
    }

    fun setValue(value: DebugTextStatus) {
        entry.status = value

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
        partialTick: Float,
    ) {
        graphics.drawString(
            MC.font,
            name,
            x,
            y + 5,
            if (status != DebugTextStatus.OFF) 0xFFFFFFFF.toInt() else 0xFF808080.toInt(),
        )

        val buttonsStartX = x + width - forAll.getWidth() - forSelected.getWidth() - off.getWidth()

        off.x = buttonsStartX
        forSelected.x = off.x + off.getWidth()
        forAll.x = forSelected.x + forSelected.getWidth()

        off.y = y
        forSelected.y = y
        forAll.y = y

        off.render(graphics, mouseX, mouseY, partialTick)
        forSelected.render(graphics, mouseX, mouseY, partialTick)
        forAll.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun refreshEntry() {
        val status = entry.status

        off.value = status == DebugTextStatus.OFF
        forSelected.value = status == DebugTextStatus.SHOW_FOR_SELECTED
        forAll.value = status == DebugTextStatus.SHOW_FOR_ALL

        off.active = !off.getValue()
        forSelected.active = !forSelected.getValue()
        forAll.active = !forAll.getValue()
    }

    companion object {
        private const val BUTTON_WIDTH = 60
    }
}