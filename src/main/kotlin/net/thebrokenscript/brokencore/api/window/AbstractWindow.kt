package net.thebrokenscript.brokencore.api.window

import org.joml.Vector2i
import org.lwjgl.glfw.GLFW
import java.awt.AlphaComposite
import java.awt.Color
import java.awt.Graphics
import java.awt.Graphics2D
import javax.swing.JFrame
import javax.swing.JPanel

abstract class AbstractWindow : JFrame() {
    val screenCenter get() = run {
        val monitor = GLFW.glfwGetVideoMode(GLFW.glfwGetPrimaryMonitor())!!
        val monitorSizeX = monitor.width()
        val monitorSizeY = monitor.height()
        Vector2i(monitorSizeX / 2, monitorSizeY / 2)
    }

    var hasAlpha = false

    var w : Int
        set(v) {
            setSize(v, h)
        }
        get() = super.width

    var h : Int
        set(v) {
            setSize(w, v)
        }
        get() = super.height

    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var x : Int
        @JvmName("altSetX") set(v) {
            setLocation(v, y)
        }
        @JvmName("altGetX")  get() = super.x
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var y : Int
        @JvmName("altSetY") set(v) {
            setLocation(x, v)
        }
        @JvmName("altGetY") get() = super.x

    protected val container: JPanel?
    init {
        container = object : JPanel() {
            init {
                background = Color(0, 0, 0, 0)
                isOpaque = false
            }
            override fun paint(gfx: Graphics) {
                try {
                    val g = gfx as Graphics2D
                    if (hasAlpha) {
                        g.composite = AlphaComposite.getInstance(AlphaComposite.CLEAR)
                        g.fillRect(0, 0, width, height)
                    }
                    g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER)
                    onPaint(g)
                    super.paint(gfx)
                } catch (e: Exception) {
                    throw RuntimeException(e)
                }
            }
        }
        add(container)
        container.setSize(w, h)
        contentPane = container
        requestFocus()
        postInit()
    }

    open fun onPaint(graphics2D: Graphics2D) {}
    open fun postInit() {}

    fun update() {
        if (container == null) return
        paintComponents(getGraphics())
    }
}