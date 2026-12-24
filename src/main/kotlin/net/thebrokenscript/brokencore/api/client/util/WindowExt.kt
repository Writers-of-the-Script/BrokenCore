package net.thebrokenscript.brokencore.api.client.util

import com.mojang.blaze3d.platform.Window
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.Rect2i
import org.joml.Vector2i
import org.lwjgl.BufferUtils
import org.lwjgl.glfw.GLFW

val window: Window = Minecraft.getInstance().window

fun Window.show() = GLFW.glfwShowWindow(window)
fun Window.hide() = GLFW.glfwHideWindow(window)
fun Window.focus() = GLFW.glfwFocusWindow(window)

var Window.position: Vector2i
    set(value) = GLFW.glfwSetWindowPos(window, value.x, value.y)
    get() {
        val x = BufferUtils.createIntBuffer(1)
        val y = BufferUtils.createIntBuffer(1)

        GLFW.glfwGetWindowPos(window, x, y)

        return Vector2i(x[0], y[0])
    }

var Window.size: Vector2i
    set(value) = GLFW.glfwSetWindowSize(window, value.x, value.y)
    get() {
        val x = BufferUtils.createIntBuffer(1)
        val y = BufferUtils.createIntBuffer(1)

        GLFW.glfwGetWindowSize(window, x, y)

        return Vector2i(x[0], y[0])
    }

var Window.dimensions: Rect2i
    set(value) {
        position = Vector2i(value.x, value.y)
        size = Vector2i(value.width, value.height)
    }
    get() {
        val pos = position
        val size = size

        return Rect2i(pos.x, pos.y, size.x, size.y)
    }

fun Window.freezeFor(ms: Long) {
    val prev = System.currentTimeMillis()

    while (true) if ((prev - System.currentTimeMillis()) < -ms) break
}
