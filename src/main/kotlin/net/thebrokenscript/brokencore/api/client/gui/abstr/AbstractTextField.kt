package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import net.thebrokenscript.brokencore.api.dsl.MC

abstract class AbstractTextField(
    private val bgTexture: ResourceLocation,
    private val bgScaling: SpriteScalingSettings,
    previewText: String = ""
) : AbstractGuiNode2D(), GuiEventListener {
    private var focus = false; set(v) {
        editBox.isFocused = v
        field = v
    }
    var unfocusedCallback = {}
    var focusedCallback = {}
    internal class InnerEditBox : EditBox(MC.font, 0, 0, 16, 16, Component.literal(""))
    var tooltip: String
        get() = editBox.tooltip?.toString() ?: ""
        set(v) {editBox.tooltip = Tooltip.create(Component.literal(v), Component.literal(v))}
    var cursorPos: Int
        get() = editBox.cursorPosition
        set(v) {editBox.cursorPosition = v}
    var text: String
        get() = editBox.value
        set(v) {editBox.value = v}
    private val editBox = InnerEditBox()

    override var x: Int
        get() = super.x
        set(value) {
            super.x = value
            editBox.x = globalX
        }
    override var y: Int
        get() = super.y
        set(value) {
            super.y = value
            editBox.y = globalY
        }
    override var w: Int
        get() = super.w
        set(value) {
            super.w = value
            editBox.width = value
        }
    override var h: Int
        get() = super.h
        set(value) {
            super.h = value
            editBox.height = value
        }
    open var previewText = previewText
        set(v) {
            editBox.setHint(Component.literal(v).withColor(FastColor.ARGB32.colorFromFloat(
                1f, 0.5f, 0.5f, 0.5f
            )))
            field = v
        }
    var changeCallback: (value: String) -> Unit = {}
    init {
        this.previewText = previewText
        editBox.isBordered = true

    }
    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()
    override fun setFocused(focused: Boolean) {
        focus = focused
    }

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
        if (focus && isCharacterValid(codePoint, cursorPos)) {
            editBox.charTyped(codePoint, modifiers)
            changeCallback(editBox.value)
        }
        return focus
    }
    abstract fun isCharacterValid(char: Char, cursorPos: Int): Boolean

    override fun isFocused() = focus

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val shouldFocus = isMouseOver(mouseX.toInt(), mouseY.toInt()) && button == 0
        if (shouldFocus && !focus) {
            editBox.onClick(mouseX,mouseY)
            focusedCallback()
            focus = true
        } else if (!shouldFocus && focus) {
            unfocusedCallback()
            focus = false
        }
        return shouldFocus
    }
    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        editBox.keyPressed(keyCode, scanCode, modifiers)
        return super.keyPressed(keyCode, scanCode, modifiers)
    }


    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        bgScaling.render(guiGraphics, bgTexture, this)
        if (editBox.x != globalX) editBox.x = globalX // very lazy fix for a problem I couldn't figure out
        if (editBox.y != globalY) editBox.y = globalY


        val p = bgScaling.ninePatchSettings
        guiGraphics.enableScissor(globalX + p.l, globalY + p.b, globalX + w - p.r, globalY + h - p.t)
        editBox.renderWidget(guiGraphics, mouseX, mouseY, partialTick)
        guiGraphics.disableScissor()

    }

}