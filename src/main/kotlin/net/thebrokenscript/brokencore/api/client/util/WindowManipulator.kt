package net.thebrokenscript.brokencore.api.client.util

import com.mojang.blaze3d.platform.Window
import net.thebrokenscript.brokencore.api.dsl.MC
import org.lwjgl.glfw.GLFW
import java.awt.Robot
import java.awt.event.InputEvent
import java.awt.event.KeyEvent

object WindowManipulator {
    @JvmStatic
    val window: Window?
        get() = MC.window

    @JvmStatic
    fun showWindow() {
        GLFW.glfwShowWindow(window!!.window)
    }

    @JvmStatic
    fun hideWindow() {
        GLFW.glfwHideWindow(window!!.window)
    }

    @JvmStatic
    fun freezeFor(milliseconds: Long) {
        val prevTime = System.currentTimeMillis()
        while (true) {
            if ((prevTime - System.currentTimeMillis()) < -milliseconds) {
                break
            }
        }
    }

    fun setPosition(x: Int, y: Int) {
        GLFW.glfwSetWindowPos(window!!.window, x, y)
    }

    fun setSize(w: Int, h: Int) {
        GLFW.glfwSetWindowSize(window!!.window, w, h)
    }

    fun setDimensions(x: Int, y: Int, w: Int, h: Int) {
        GLFW.glfwSetWindowSize(window!!.window, w, h)
        GLFW.glfwSetWindowPos(window!!.window, x, y)
    }

    object MightCauseSecurityControversyIdk {
        fun pressKey(k: Char) {
            try {
                val key = KeyEvent.getExtendedKeyCodeForChar(k.code)
                val bot = Robot()
                bot.keyPress(key)
                bot.keyRelease(key)
            } catch (e: Throwable) {
                throw RuntimeException(e)
            }
        }

        fun middleClick() {
            try {
                val bot = Robot()
                bot.mousePress(InputEvent.BUTTON2_DOWN_MASK)
                bot.mouseRelease(InputEvent.BUTTON2_DOWN_MASK)
            } catch (e: Throwable) {
                throw RuntimeException(e)
            }
        }

        fun rightClick() {
            try {
                val bot = Robot()
                bot.mousePress(InputEvent.BUTTON2_DOWN_MASK)
                bot.mouseRelease(InputEvent.BUTTON2_DOWN_MASK)
            } catch (e: Throwable) {
                throw RuntimeException(e)
            }
        }

        fun leftClick() {
            try {
                val bot = Robot()
                bot.mousePress(InputEvent.BUTTON1_DOWN_MASK)
                bot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK)
            } catch (e: Throwable) {
                throw RuntimeException(e)
            }
        }

        fun setCursorPos(x: Int, y: Int) {
            GLFW.glfwSetCursorPos(window!!.window, x.toDouble(), y.toDouble())
        }
    }
}
