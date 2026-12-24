package net.thebrokenscript.brokencore.api.client.gui.misc

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.button.LabelButton
import net.thebrokenscript.brokencore.api.client.gui.container.FoldingContainer
import net.thebrokenscript.brokencore.api.client.gui.container.ScrollContainer
import net.thebrokenscript.brokencore.api.client.gui.container.VListContainer
import net.thebrokenscript.brokencore.api.client.gui.settings.DropdownListSettings
import kotlin.math.max
import kotlin.math.min

open class DropdownList(
    val emptyPreviewText: String,
    val settings: DropdownListSettings,
    private val callback: (selected: String) -> Unit
) : AbstractGuiNode2D() {
    protected val previewButton = addChild(settings.previewSettings.create(emptyPreviewText, {
        foldingContainer.folded = !foldingContainer.folded
    }))
    protected val foldingContainer: FoldingContainer = addChild(FoldingContainer())
    protected val scrollContainer: ScrollContainer = foldingContainer.addChild(settings.scrollContainerSettings.create())
    protected val vBoxContainer = scrollContainer.addChild(VListContainer(0))
    protected var selectedText: String? = null
        set(v) {
            if (v != null) previewButton.text = v
            else previewButton.text = emptyPreviewText
            field = v
        }


    override var w: Int
        get() = super.w
        set(v) {
            previewButton.w = v
            foldingContainer.w = v
            vBoxContainer.w = v
            scrollContainer.w = v
            vBoxContainer.forEachChild {
                if (it is AbstractGuiNode2D) it.w = v
            }
            scrollContainer.w = w
            scrollContainer.h = h - settings.bgHeight
            super.w = v
        }
    override var h: Int
        get() = super.h
        set(v) {
            super.h = v
            foldingContainer.h = v - settings.bgHeight
            vBoxContainer.h = v - settings.bgHeight
            scrollContainer.h = v - settings.bgHeight
            scrollContainer.w = w
            scrollContainer.h = h - settings.bgHeight
        }
    init {
        foldingContainer.folded = true
        foldingContainer.y = settings.bgHeight
        scrollContainer.updateChildren()
        scrollContainer.w = w
        scrollContainer.h = h - settings.bgHeight
        vBoxContainer.x = settings.bgScaling.l
    }

    protected val buttons = hashMapOf<String, LabelButton>()

    final override var minHeight: Int
        get() = max(super.minHeight, settings.bgHeight)
        set(v) {
            super.minHeight = v
        }

    /**
     * @return true if the provided text was not an entry prior
     */
    fun addEntry(text: String): Boolean {
        val button = vBoxContainer.addChild(settings.entrySettings.create(
            text
        ) {
            selectedText = text
            foldingContainer.folded = true
            callback(text)
        })
        val prevButton = buttons.putIfAbsent(text, button)
        if (prevButton == null) {
            vBoxContainer.addChild(button)
            button.h = 7
        }
        vBoxContainer.updateChildren()
        vBoxContainer.h = vBoxContainer.minHeight
        scrollContainer.w = w
        scrollContainer.h = h - settings.bgHeight
        return prevButton == null
    }
    /**
     * @return true if the provided text was an existing entry
     */
    fun removeEntry(text: String): Boolean {
        buttons[text]?.let {
            buttons.remove(text)
            children.remove(it)
            if (selectedText == text) selectedText = null
        }
        vBoxContainer.updateChildren()
        vBoxContainer.h = vBoxContainer.minHeight
        scrollContainer.w = w
        scrollContainer.h = h - settings.bgHeight
        if (children.isEmpty()) selectedText = null
        return false
    }
    final override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        previewButton.w = w

        if (foldingContainer.visible) {
            settings.bgScaling.render(guiGraphics, settings.bgSprite, globalX, globalY + settings.bgHeight, zIndex, w, min(vBoxContainer.h, h - settings.bgHeight))
        }
    }

}