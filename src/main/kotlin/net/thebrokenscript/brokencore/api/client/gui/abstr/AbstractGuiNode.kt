package net.thebrokenscript.brokencore.api.client.gui.abstr

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.renderer.MultiBufferSource
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement
import net.thebrokenscript.brokencore.api.debug.Debuggable
import java.util.concurrent.ConcurrentHashMap

abstract class AbstractGuiNode: GuiElement, Debuggable {
    override var parent: GuiElement? = null
    protected val children = mutableListOf<GuiElement>()



    override fun forEachChild(consumer: (GuiElement) -> Unit) {
        children.forEach {
            @Suppress("SENSELESS_COMPARISON") // bc of some weird jankery this is needed
            if (it != null) consumer(it)
        }
    }

    final override fun forEachChildInTree(consumer: (GuiElement) -> Unit) {
        val copy = ArrayList(children)
        copy.forEach {
            if (it != null)  {
                it.forEachChildInTree(consumer)
                consumer(it)
            }
        }
    }


    override fun <T: GuiElement> addChild(child: T): T {
        child.parent = this
        children.add(child)
        return child
    }
    override fun findChild(cond: (GuiElement) -> Boolean) = children.find(cond)
    override fun childCount() = children.size
    override fun tickDebug() {}
    override fun renderDebug(poseStack: PoseStack, buffer: MultiBufferSource) {}

}