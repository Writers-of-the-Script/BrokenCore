package net.thebrokenscript.brokencore.api.client.gui.label

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractLabel
import net.thebrokenscript.brokencore.api.client.gui.button.LabelButton
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelSettings

class FormattedLabel(text: String = "", settings: LabelSettings, private val formatter: (index: Int, char: Char) -> String) : AbstractLabel(text, settings) {
    override var text: String = text
        get() = super.text
        set(v) {
            var str = ""
            v.forEachIndexed { index, ch ->
                str += formatter(index, ch)
            }
            field = str
            updateTextWidth()
        }
}