package net.thebrokenscript.brokencore.api.client.cutscene.editor

import kotlinx.serialization.json.Json
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.util.Mth
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.CutsceneEditorRoot
import net.thebrokenscript.brokencore.api.client.gui.container.HBoxContainer
import net.thebrokenscript.brokencore.api.client.gui.container.VBoxContainer
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelSettings
import net.thebrokenscript.brokencore.api.client.gui.util.HierarchyScreen
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.miximpl.overrides
import net.thebrokenscript.brokencore.api.dsl.miximpl.updateOverrides
import org.joml.Vector2f
import org.joml.Vector3f
import org.lwjgl.glfw.GLFW
import java.io.File
import kotlin.math.max
import kotlin.math.min


// this package is probably temporary
class CutsceneEditorScreen internal constructor() : HierarchyScreen() {
    internal var freeCamera = false; private set
    internal var freeCameraPos = Vector3f(0f)
    internal var freeCameraRot = Vector2f(0f)
    private var freeCameraSpeed = 0.5f

    val root = addChild(CutsceneEditorRoot(this))
    internal var currentSavePath: String? = null
    val closeConfirmPromptOpen get() = exitConfirmPrompt.active
    private val exitConfirmHBox = HBoxContainer(16)
    private val exitConfirmPrompt: VBoxContainer = addChild(VBoxContainer())



    init {
        exitConfirmPrompt.addChildInit(LabelSettings.DEFAULT.create("Exit without saving?"))
        exitConfirmPrompt.addChildInit(exitConfirmHBox)
        val yes = exitConfirmHBox.addChildInit(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("Yes", ::onClose))
        val no = exitConfirmHBox.addChildInit(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("No", ::closeExitPrompt))
        exitConfirmPrompt.h = 16
        yes.w = 24
        no.w = 24
        yes.h = 16
        no.h = 16
        exitConfirmPrompt.visible = false
        exitConfirmPrompt.active = false
    }

    private fun updateFreeCamera() {
        val overrides = MC.gameRenderer.mainCamera.overrides
        overrides.active = true
        overrides.transform.position.set(freeCameraPos)
        overrides.transform.rotation.yaw = freeCameraRot.y
        overrides.transform.rotation.pitch = freeCameraRot.x
        MC.gameRenderer.mainCamera.updateOverrides()
    }

    internal fun toggleFreeCamera() {
        freeCamera = !freeCamera

        if (freeCamera) {
            freeCameraPos.set(MC.gameRenderer.mainCamera.position.toVector3f())
            freeCameraRot.x = Mth.wrapDegrees(MC.gameRenderer.mainCamera.xRot)
            freeCameraRot.y = MC.gameRenderer.mainCamera.yRot
        }

    }
    override fun shouldCloseOnEsc() = false
    private fun openExitPrompt() {
        exitConfirmPrompt.active = true
        exitConfirmPrompt.visible = true
    }
    private fun closeExitPrompt() {
        exitConfirmPrompt.active = false
        exitConfirmPrompt.visible = false

    }


    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        val children = if (closeConfirmPromptOpen) listOf(exitConfirmPrompt) else children
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            element.forEachChildInTree {
                if (it is GuiEventListener) it.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
            }
        }
        freeCameraSpeed = max(min(freeCameraSpeed + scrollY.toFloat() * 0.02f, 1f), 0f)
        return true
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        if (freeCamera) {
            val cX = doubleArrayOf(0.0)
            val cY = doubleArrayOf(0.0)
            GLFW.glfwGetCursorPos(MC.window.window, cX, cY)
            val sens = (this.minecraft!!.options.sensitivity().get() * 8 + 0.2).toFloat()
            freeCameraRot.y += (cX[0].toFloat() - MC.window.width / 2.0f) / sens
            freeCameraRot.x = max(min(freeCameraRot.x + (cY[0].toFloat() - MC.window.height / 2.0f) / sens, 90f), -90f)
            GLFW.glfwSetCursorPos(MC.window.window, MC.window.width / 2.0, MC.window.height / 2.0)
        } else {
            val children = if (closeConfirmPromptOpen) listOf(exitConfirmPrompt) else children
            children.forEach { element ->
                if (element is GuiEventListener) element.mouseMoved(mouseX, mouseY)
                element.forEachChildInTree {

                    if (it is GuiEventListener) it.mouseMoved(mouseX, mouseY)
                }
            }
        }
    }

    private var forward = false
    private var backward = false
    private var left = false
    private var right = false
    private var up = false
    private var down = false

    override fun keyReleased(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        when(keyCode) {
            GLFW.GLFW_KEY_W -> forward = false
            GLFW.GLFW_KEY_S -> backward = false
            GLFW.GLFW_KEY_A -> left = false
            GLFW.GLFW_KEY_D -> right = false
            GLFW.GLFW_KEY_SPACE -> up = false
            GLFW.GLFW_KEY_LEFT_SHIFT -> down = false
        }
        return super.keyReleased(keyCode, scanCode, modifiers)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == GLFW.GLFW_KEY_F && !closeConfirmPromptOpen) toggleFreeCamera()
        if (freeCamera) {
            when(keyCode) {
                GLFW.GLFW_KEY_W -> forward = true
                GLFW.GLFW_KEY_S -> backward = true
                GLFW.GLFW_KEY_A -> left = true
                GLFW.GLFW_KEY_D -> right = true
                GLFW.GLFW_KEY_SPACE -> up = true
                GLFW.GLFW_KEY_LEFT_SHIFT -> down = true
            }
        } else {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE && !closeConfirmPromptOpen)
                openExitPrompt()
            if (keyCode == GLFW.GLFW_KEY_S && modifiers and GLFW.GLFW_MOD_CONTROL != 0) {
                val path = currentSavePath
                if (path != null) {
                    val file = File(path)
                    if (!file.exists()) file.createNewFile()
                    file.writeText(Json.encodeToString(root.timeline.toJson()))
                } else root.timeline.save {
                    currentSavePath = it
                }
            }

            val children = if (closeConfirmPromptOpen) listOf(exitConfirmPrompt) else children
            children.forEach { element ->
                if (element is GuiEventListener) element.keyPressed(keyCode, scanCode, modifiers)
                element.forEachChildInTree {

                    if (it is GuiEventListener) it.keyPressed(keyCode, scanCode, modifiers)
                }
            }
        }
        return true
    }

    override fun onClose() {
        MC.gameRenderer.mainCamera.overrides.active = false
        super.onClose()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val children = if (closeConfirmPromptOpen) listOf(exitConfirmPrompt) else children
        children.forEach { element ->
            if (element is GuiEventListener) element.mouseClicked(mouseX, mouseY, button)
            element.forEachChildInTree {

                if (it is GuiEventListener) it.mouseClicked(mouseX, mouseY, button)
            }
        }
        return true
    }

    override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        exitConfirmPrompt.x = guiGraphics.guiWidth() / 2 - exitConfirmPrompt.w / 2
        exitConfirmPrompt.y = guiGraphics.guiHeight() / 2 - exitConfirmPrompt.h / 2
        if (freeCamera) {
            updateFreeCamera()
            root.render(guiGraphics, mouseX, mouseY, partialTick, 0,0)
            MC.mouseHandler.isMouseGrabbed
            GLFW.glfwSetInputMode(MC.window.window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN)
            root.visible = false
            root.active = false
            val newVec = Vector3f(0f)
            if (forward) newVec.add(Vector3f(MC.gameRenderer.mainCamera.lookVector).mul(freeCameraSpeed, 0f, freeCameraSpeed))
            if (backward) newVec.add(Vector3f(MC.gameRenderer.mainCamera.lookVector).mul(-freeCameraSpeed, 0f, -freeCameraSpeed))
            if (left) newVec.add(Vector3f(MC.gameRenderer.mainCamera.leftVector).mul(freeCameraSpeed, 0f, freeCameraSpeed))
            if (right) newVec.add(Vector3f(MC.gameRenderer.mainCamera.leftVector).mul(-freeCameraSpeed, 0f, -freeCameraSpeed))
            if (up) newVec.add(Vector3f(0.0F, 1.0F, 0.0F).mul(freeCameraSpeed))
            if (down) newVec.add(Vector3f(0.0F, -1.0F, 0.0F).mul(freeCameraSpeed))
            freeCameraPos.add(newVec.mul(partialTick))
        }
        else {
            GLFW.glfwSetInputMode(MC.window.window, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL)
            root.visible = true
            root.active = true
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick)
    }

}