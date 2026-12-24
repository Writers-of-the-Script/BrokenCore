package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import com.google.common.collect.Lists
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarratableEntry
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.format
import net.thebrokenscript.brokencore.impl.debug.DebugLang
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntries
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntryStatus
import net.thebrokenscript.brokencore.impl.debug.util.debugEntries

class DebugScreenOptionEntry(private val parent: DebugScreenOptionsScreen, private val location: ResourceLocation) :
    AbstractDebugScreenOptionEntry() {
    private val children: MutableList<AbstractWidget> = Lists.newArrayList()
    private val always: CycleButton<Boolean>
    private val overlay: CycleButton<Boolean>
    private val never: CycleButton<Boolean>
    private val name: String
    private val isAllowed: Boolean

    init {
        val entry = DebugScreenEntries.getEntry(location)

        isAllowed = entry != null && entry.isAllowed(MC.showOnlyReducedInfo())

        val name = location.path

        if (isAllowed) {
            this.name = name
        } else {
            this.name = ChatFormatting.ITALIC.toString() + name
        }

        always = CycleButton
            .booleanBuilder(
                DebugLang.DEBUG_ALWAYS.copy().withColor(0xFFDF5050.toInt()),
                DebugLang.DEBUG_ALWAYS.copy().withColor(0xFFBABABA.toInt()),
            )
            .displayOnlyValue()
            .withCustomNarration(::narrateButton)
            .create(10, 5, BUTTON_WIDTH, 16, Component.literal(name)) { _, _ ->
                setValue(location, DebugScreenEntryStatus.ALWAYS_ON)
            }

        overlay = CycleButton
            .booleanBuilder(
                DebugLang.DEBUG_IN_F3.copy().withColor(0xFFFFFF55.toInt()),
                DebugLang.DEBUG_IN_F3.copy().withColor(0xFFBABABA.toInt()),
            )
            .displayOnlyValue()
            .withCustomNarration(::narrateButton)
            .create(10, 5, BUTTON_WIDTH, 16, Component.literal(name)) { _, _ ->
                setValue(location, DebugScreenEntryStatus.IN_OVERLAY)
            }

        never = CycleButton
            .booleanBuilder(
                DebugLang.DEBUG_NEVER.copy().withColor(0xFFFFFFFF.toInt()),
                DebugLang.DEBUG_NEVER.copy().withColor(0xFFBABABA.toInt()),
            )
            .displayOnlyValue()
            .withCustomNarration(::narrateButton)
            .create(10, 5, BUTTON_WIDTH, 16, Component.literal(name)) { _, _ ->
                setValue(location, DebugScreenEntryStatus.NEVER)
            }

        children.add(never)
        children.add(overlay)
        children.add(always)
        refreshEntry()
    }

    fun narrateButton(booleanCycleButton: CycleButton<Boolean>): MutableComponent {
        val status = MC.debugEntries?.getStatus(location) ?: DebugScreenEntryStatus.NEVER

        val current = (when (status) {
            DebugScreenEntryStatus.ALWAYS_ON -> DebugLang.DEBUG_ALWAYS_DESC
            DebugScreenEntryStatus.IN_OVERLAY -> DebugLang.DEBUG_IN_F3_DESC
            DebugScreenEntryStatus.NEVER -> DebugLang.DEBUG_NEVER_DESC
        } format name)!!

        return CommonComponents.optionNameValue(current, booleanCycleButton.message)
    }

    fun setValue(location: ResourceLocation, never: DebugScreenEntryStatus) {
        MC.debugEntries?.setStatus(location, never)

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

        val buttonsStartX = x + width - never.getWidth() - overlay.getWidth() - always.getWidth()

        if (!isAllowed && hovered && mouseX < buttonsStartX) {
            graphics.renderTooltip(MC.font, DebugLang.OPTION_NOT_ALLOWED, mouseX, mouseY)
        }

        never.x = buttonsStartX
        overlay.x = never.x + never.getWidth()
        always.x = overlay.x + overlay.getWidth()

        always.y = y
        overlay.y = y
        never.y = y

        always.render(graphics, mouseX, mouseY, partialTick)
        overlay.render(graphics, mouseX, mouseY, partialTick)
        never.render(graphics, mouseX, mouseY, partialTick)
    }

    override fun refreshEntry() {
        val status = MC.debugEntries?.getStatus(location)

        always.value = status == DebugScreenEntryStatus.ALWAYS_ON
        overlay.value = status == DebugScreenEntryStatus.IN_OVERLAY
        never.value = status == DebugScreenEntryStatus.NEVER

        always.active = !always.getValue()
        overlay.active = !overlay.getValue()
        never.active = !never.getValue()
    }

    companion object {
        private const val BUTTON_WIDTH = 60
    }
}