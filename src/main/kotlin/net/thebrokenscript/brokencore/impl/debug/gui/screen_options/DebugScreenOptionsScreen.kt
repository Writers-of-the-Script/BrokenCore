package net.thebrokenscript.brokencore.impl.debug.gui.screen_options

import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.MultiLineTextWidget
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.layouts.SpacerElement
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.thebrokenscript.brokencore.impl.debug.DebugLang
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenProfile
import net.thebrokenscript.brokencore.impl.debug.util.debugEntries

class DebugScreenOptionsScreen : Screen(DebugLang.OVERLAY_CONFIG_TITLE) {
    val layout = HeaderAndFooterLayout(this, 61, 33)

    var optionList: DebugScreenOptionList? = null
        private set

    var searchBox: EditBox? = null
    val profileButtons: MutableList<Button> = mutableListOf()

    protected override fun init() {
        val header = layout.addToHeader(LinearLayout.vertical().spacing(8))

        optionList = DebugScreenOptionList(this)

        val optionListWidth = optionList!!.rowWidth
        val title = LinearLayout.horizontal().spacing(8)

        title.addChild(SpacerElement(optionListWidth / 3, 1))

        title.addChild(
            StringWidget(DebugLang.OVERLAY_CONFIG_TITLE, font),
            title.newCellSettings().alignVerticallyMiddle(),
        )

        searchBox = EditBox(font, 0, 0, optionListWidth / 3, ITEM_HEIGHT, searchBox, DebugLang.SEARCH)
        searchBox!!.setResponder { value -> optionList!!.updateSearch(value) }
        searchBox!!.setHint(DebugLang.SEARCH)

        title.addChild(searchBox!!)

        val subtitle =
            MultiLineTextWidget(DebugLang.WARNING.withColor(0xFFDF5050.toInt()), font)
                .setMaxWidth(optionListWidth)
                .setCentered(true)

        header.addChild(title) { it.alignHorizontallyCenter() }
        header.addChild(subtitle) { it.alignHorizontallyCenter() }

        layout.addToContents(optionList!!)

        val bottomButtons = layout.addToFooter(LinearLayout.horizontal().spacing(4))

        addProfileButton(DebugScreenProfile.DEFAULT, bottomButtons)
        addProfileButton(DebugScreenProfile.PERFORMANCE, bottomButtons)

        bottomButtons.addChild(Button.builder(CommonComponents.GUI_DONE) { onClose() }.width(60).build())

        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
    }

    protected override fun setInitialFocus() {
        setInitialFocus(searchBox!!)
    }

    private fun addProfileButton(profile: DebugScreenProfile, bottomButtons: LinearLayout) {
        val profileButton = Button.builder(profile.display()) { button ->
            minecraft?.debugEntries?.loadProfile(profile)
            minecraft?.debugEntries?.save()
            optionList!!.refreshEntries()

            for (listButton in profileButtons) {
                listButton.active = true
            }

            button.active = false
        }.width(120).build()

        profileButton.active = !(minecraft!!.debugEntries?.isUsingProfile(profile) ?: false)
        profileButtons.add(profileButton)
        bottomButtons.addChild(profileButton)
    }

    protected override fun repositionElements() {
        layout.arrangeElements()

        if (optionList != null) {
            optionList!!.updateSize(width, layout)
        }
    }

    companion object {
        private const val ITEM_HEIGHT = 20
    }
}
