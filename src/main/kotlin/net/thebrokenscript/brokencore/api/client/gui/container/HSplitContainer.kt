package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractSplitContainer
import org.joml.Vector2i

class HSplitContainer(ratio: Float) : AbstractSplitContainer(ratio) {
    override val lowerSize: Vector2i
        get() = Vector2i((w * ratio).toInt(), h)
    override val upperSize: Vector2i
        get() = Vector2i( w - (w * ratio).toInt(), h)
}