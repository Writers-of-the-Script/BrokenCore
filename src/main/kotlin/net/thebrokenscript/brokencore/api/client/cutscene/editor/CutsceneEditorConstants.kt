package net.thebrokenscript.brokencore.api.client.cutscene.editor

import net.thebrokenscript.brokencore.api.client.gui.field.DecimalField
import net.thebrokenscript.brokencore.api.client.gui.field.IntField
import net.thebrokenscript.brokencore.api.client.gui.field.TextField
import net.thebrokenscript.brokencore.api.client.gui.field.Vector3Field
import net.thebrokenscript.brokencore.api.client.gui.misc.GuiSprite
import net.thebrokenscript.brokencore.api.client.gui.range.CurveEditor
import net.thebrokenscript.brokencore.api.client.gui.range.VSlider
import net.thebrokenscript.brokencore.api.client.gui.settings.DropdownListSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelButtonSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.NinePatchSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.ScrollContainerSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SliderSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteButtonSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.TextPanelButtonSettings
import net.thebrokenscript.brokencore.impl.BrokenCore

object CutsceneEditorConstants {
    val COMMON_NINE_PATCH_SCALING = SpriteScalingSettings.createNinePatch(NinePatchSettings(1,1,1,1, 64, 64))
    val BUTTON = BrokenCore.id("cutscene_editor/button")
    val BUTTON_PRESSED = BrokenCore.id("cutscene_editor/button_pressed")
    val BUTTON_HOVERED = BrokenCore.id("cutscene_editor/button_hovered")
    val BUTTON_PRESSED_HOVERED = BrokenCore.id("cutscene_editor/button_pressed_hovered")
    val GENERIC_BACKGROUND = BrokenCore.id("cutscene_editor/generic_background")
    val GENERIC_PANEL = BrokenCore.id("cutscene_editor/generic_panel")
    val SCROLLBAR_H = BrokenCore.id("cutscene_editor/scrollbarh")
    val SCROLLBAR_H_HOVERED = BrokenCore.id("cutscene_editor/scrollbarh_hovered")
    val SCROLLBAR_H_PRESSED = BrokenCore.id("cutscene_editor/scrollbarh_pressed")
    val SCROLLBAR_V = BrokenCore.id("cutscene_editor/scrollbarv")
    val SCROLLBAR_V_HOVERED = BrokenCore.id("cutscene_editor/scrollbarv_hovered")
    val SCROLLBAR_V_PRESSED = BrokenCore.id("cutscene_editor/scrollbarv_pressed")
    val TEXT_BOX = BrokenCore.id("cutscene_editor/text_box")
    val V_SLIDER_SETTINGS = SliderSettings(
        COMMON_NINE_PATCH_SCALING,
        GENERIC_PANEL,
        COMMON_NINE_PATCH_SCALING,
        SCROLLBAR_V,
        SCROLLBAR_V_HOVERED,
        SCROLLBAR_V_PRESSED
    )
    val H_SLIDER_SETTINGS = SliderSettings(
        COMMON_NINE_PATCH_SCALING,
        GENERIC_PANEL,
        COMMON_NINE_PATCH_SCALING,
        SCROLLBAR_H,
        SCROLLBAR_H_HOVERED,
        SCROLLBAR_H_PRESSED
    )
    val SPRITE_BUTTON_SETTINGS = SpriteButtonSettings(COMMON_NINE_PATCH_SCALING, BUTTON, BUTTON_HOVERED, BUTTON_PRESSED, BUTTON_PRESSED_HOVERED)
    val TEXT_PANEL_SETTINGS = TextPanelButtonSettings(SPRITE_BUTTON_SETTINGS, LabelButtonSettings.DEFAULT)
    val SCROLL_CONTAINER_SETTINGS = ScrollContainerSettings(H_SLIDER_SETTINGS, V_SLIDER_SETTINGS, 8, 8)
    val DROPDOWN_LIST_SETTINGS = DropdownListSettings(GENERIC_BACKGROUND, COMMON_NINE_PATCH_SCALING, 16, TEXT_PANEL_SETTINGS, LabelButtonSettings.DEFAULT, SCROLL_CONTAINER_SETTINGS)


    fun createGenericBackground() = GuiSprite(GENERIC_BACKGROUND, COMMON_NINE_PATCH_SCALING)

    fun <T: Comparable<T>> createHorizontalScrollbar(range: ClosedRange<T>, stepSize: T, callback: (newValue: T, delta: Float) -> Unit) =
        VSlider(range, stepSize, H_SLIDER_SETTINGS, callback)
    fun <T: Comparable<T>> createVerticalScrollbar(range: ClosedRange<T>, stepSize: T, callback: (newValue: T, delta: Float) -> Unit) =
        VSlider(range, stepSize, V_SLIDER_SETTINGS, callback)

    fun createTextField() =
        TextField(TEXT_BOX, COMMON_NINE_PATCH_SCALING)
    fun createIntField() =
        IntField(TEXT_BOX, COMMON_NINE_PATCH_SCALING)
    fun createDecimalField() =
        DecimalField(TEXT_BOX, COMMON_NINE_PATCH_SCALING)
    fun createVec3Field() =
        Vector3Field(TEXT_BOX, COMMON_NINE_PATCH_SCALING)
    fun createCurveEditor() =
        CurveEditor(TEXT_BOX, COMMON_NINE_PATCH_SCALING)
    fun createScrollContainer() = SCROLL_CONTAINER_SETTINGS.create()
    fun createPresetDropdownList(callback: (selectedText: String) -> Unit) = DROPDOWN_LIST_SETTINGS.create("Preset", callback)
}