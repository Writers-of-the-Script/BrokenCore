package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractSplitContainer
import org.joml.Vector2i

class VSplitContainer(ratio: Float) : AbstractSplitContainer(ratio) {
    override val lowerSize: Vector2i
        get() = Vector2i(w, (h * ratio).toInt())
    override val upperSize: Vector2i
        get() = Vector2i(w, h - (h * ratio).toInt())
}