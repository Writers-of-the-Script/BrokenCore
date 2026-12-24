package net.thebrokenscript.brokencore.api.client.gui.abstr

import org.joml.Vector2i

abstract class AbstractSplitContainer(var ratio: Float) : AbstractContainer() {
    abstract val lowerSize: Vector2i
    abstract val upperSize: Vector2i


    final override fun updateChildren() {
        children.firstOrNull()?.let { first ->
            if (first is AbstractGuiNode2D) children.getOrNull(1)?.let { second ->
                if (second is AbstractGuiNode2D) {
                    val lower = lowerSize
                    val upper = upperSize
                    first.w = lower.x
                    first.h = lower.y
                    second.w = upper.x
                    second.h = upper.y
                    second.x = lower.x
                    second.y = lower.y
                }
            }
        }
    }


}