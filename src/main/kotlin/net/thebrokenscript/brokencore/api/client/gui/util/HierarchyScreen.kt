package net.thebrokenscript.brokencore.api.client.gui.util

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.cameraQuaternion
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.projectionMatrix
import org.joml.Matrix4f

abstract class HierarchyScreen : Screen(Component.literal("")) {
    protected val children = mutableListOf<GuiElement>()

    open val projMat get() = MC.projectionMatrix
    open val modelMat: Matrix4f
        get() = run {
            val mat = Matrix4f().identity()
            val pos = MC.gameRenderer.mainCamera.position
            mat.translate(pos.x.toFloat(), pos.y.toFloat(), pos.z.toFloat())
            mat
        }
    open val cameraQuaternion get() = MC.cameraQuaternion


    fun <T : GuiElement> addChild(element: T): T {
        children.add(element)
        return element
    }

    override fun resize(minecraft: Minecraft, width: Int, height: Int) {
        children.forEach {
            if (it is AbstractGuiNode2D) {
                it.w = width
                it.h = height
            }
        }
        super.resize(minecraft, width, height)
    }

    fun <T : GuiElement> removeChild(element: T) = if (children.remove(element)) element else null

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        children.forEach {
            if (it is Renderable) it.render(guiGraphics, mouseX, mouseY, partialTick)
        }
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseClicked(mouseX, mouseY, button)
            element.forEachChildInTree {

                if (it is GuiEventListener) it.mouseClicked(mouseX, mouseY, button)
            }
        }
        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseReleased(mouseX, mouseY, button)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.mouseReleased(mouseX, mouseY, button)
            }
        }
        return super.mouseReleased(mouseX, mouseY, button)
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseMoved(mouseX, mouseY)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.mouseMoved(mouseX, mouseY)
            }
        }
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun isFocused() = true

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.keyPressed(keyCode, scanCode, modifiers)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.keyPressed(keyCode, scanCode, modifiers)

            }

        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.keyReleased(keyCode, scanCode, modifiers)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.keyReleased(keyCode, scanCode, modifiers)
            }
        }
        return super.keyReleased(keyCode, scanCode, modifiers)
    }

    override fun charTyped(codePoint: Char, modifiers: Int): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.charTyped(codePoint, modifiers)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.charTyped(codePoint, modifiers)
            }
        }
        return super.charTyped(codePoint, modifiers)
    }

    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double): Boolean {
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseDragged(mouseX, mouseY, button, dragX, dragY)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.mouseDragged(mouseX, mouseY, button, dragX, dragY)
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY)
    }
}