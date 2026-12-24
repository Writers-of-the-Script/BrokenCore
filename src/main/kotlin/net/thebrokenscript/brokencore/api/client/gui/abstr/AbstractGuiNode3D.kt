package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.navigation.ScreenPosition
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.client.gui.util.HierarchyScreen
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.toScreenRect
import org.joml.Vector2i
import org.joml.Vector3d
import org.joml.Vector3f

abstract class AbstractGuiNode3D(private val screen: HierarchyScreen) : AbstractGuiNode(), Renderable {

    protected var internalX = 0.0; private set
    protected var internalY = 0.0; private set
    protected var internalZ = 0.0; private set
    protected var internalW = 1.0; private set
    protected var internalH = 1.0; private set
    protected var internalL = 1.0; private set

    open var x
        get() = getX();
        set(v) {
            setX(v)
        }
    open var y
        get() = getY();
        set(v) {
            setY(v)
        }
    open var z
        get() = getZ();
        set(v) {
            setZ(v)
        }
    open var w
        get() = getWidth();
        set(v) {
            setWidth(v)
        }
    open var h
        get() = getHeight();
        set(v) {
            setHeight(v)
        }
    open var l
        get() = getLength();
        set(v) {
            setLength(v)
        }

    var position
        get() = Vector3d(x, y, z)
        set(v) {
            x = v.x
            y = v.y
            z = v.z
        }
    var positionF
        get() = Vector3f(x.toFloat(), y.toFloat(), z.toFloat())
        set(v) {
            x = v.x.toDouble()
            y = v.y.toDouble()
            z = v.z.toDouble()
        }


    var globalX: Double = x; private set
    var globalY: Double = y; private set
    var globalZ: Double = z; private set

    val aabb = AABB(x, y, z, x + w, y + h, z + l)

    @JvmName("funGetX")
    fun getX() = internalX
    @JvmName("funGetY")
    fun getY() = internalY
    @JvmName("funGetZ")
    fun getZ() = internalZ
    fun getWidth() = internalW
    fun getHeight() = internalH
    fun getLength() = internalL
    @JvmName("funSetX")
    fun setX(v: Double) {
        internalX = v
    }

    @JvmName("funSetY")
    fun setY(v: Double) {
        internalY = v
    }

    @JvmName("funSetZ")
    fun setZ(v: Double) {
        internalZ = v
    }

    fun setWidth(v: Double) {
        internalW = v
    }

    fun setHeight(v: Double) {
        internalH = v
    }

    fun setLength(v: Double) {
        internalL = v
    }

    final override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        guiGraphics.pose().pushPose()
        render(guiGraphics, mouseX, mouseY, partialTick, globalX, globalY, globalZ)
        guiGraphics.pose().popPose()
        forEachChild {
            guiGraphics.pose().pushPose()
            if (it is Renderable) it.render(guiGraphics, mouseX, mouseY, partialTick)
            if (it is AbstractGuiNode3D) {
                it.globalX = it.x + globalX
                it.globalY = it.y + globalY
                it.globalZ = it.z + globalZ
            }
            guiGraphics.pose().popPose()
        }
    }

    open fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Double,
        globalY: Double,
        globalZ: Double
    ) {
    }

    open fun isMouseOver(mouseX: Number, mouseY: Number) = getScreenRect().containsPoint(mouseX.toInt(), mouseY.toInt())
    open fun getScreenRect() = aabb.toScreenRect(
        screen.modelMat,
        screen.projMat,
        screen.cameraQuaternion,
        MC.window.guiScaledWidth,
        MC.window.guiScaledHeight
    )

    open fun getScreenPos(): ScreenPosition = getScreenRect().position
    open fun getScreenSize(): Vector2i {
        val rect = getScreenRect().position
        return Vector2i(rect.x, rect.y)
    }

    fun Vector3d.globalize() = Vector3d(x + globalX, y + globalY, z + globalZ)
    fun <T : Number> T.globalX() = toDouble() + globalX
    fun <T : Number> T.globalY() = toDouble() + globalY
    fun <T : Number> T.globalZ() = toDouble() + globalZ
    fun Vector3d.localize() = Vector3d(x - globalX, y - globalY, z - globalZ)
    fun <T : Number> T.localX() = toDouble() - globalX
    fun <T : Number> T.localY() = toDouble() - globalY
    fun <T : Number> T.localZ() = toDouble() - globalZ
}