package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.thebrokenscript.brokencore.api.client.gui.container.ScrollContainer
import net.thebrokenscript.brokencore.api.client.gui.container.ScrollableContainer
import net.thebrokenscript.brokencore.api.client.gui.impl.RectangleElement
import net.thebrokenscript.brokencore.api.dsl.MC
import org.joml.Vector2i
import org.joml.Vector4i
import kotlin.math.max

abstract class AbstractGuiNode2D : RectangleElement, AbstractGuiNode, Renderable {
    protected var internalX: Int; private set
    protected var internalY: Int; private set
    protected var internalW: Int; private set
    protected var internalH: Int; private set
    override var category = "gui"
    private var clipChildren = false
    private val childClipRect = Vector4i(0,0,0,0)
    private val scissorRect = Vector4i(0,0,0,0)
    private var scissor = false
    var drawSelfLast = false
    open var visible = true
        set(v) {
            field = v
            forEachChildInTree {
                if (it is AbstractGuiNode2D) {
                    it.visible = v
                }
            }
        }
    open var active = true
        set(v) {
            field = v
            forEachChildInTree {
                if (it is AbstractGuiNode2D) {
                    it.active = v
                }
            }
        }
    open var xOffset = 0
    open var yOffset = 0
    open var minWidth: Int = 0
    open var minHeight: Int = 0
    constructor(x: Int = 0, y: Int = 0, w: Int = 16, h: Int = 16) {
        internalX = x
        internalY = y
        internalW = w
        internalH = h
    }
    var zIndex = 0
    val globalX: Int; get() {
        var v = x
        var parent = parent
        while (parent != null && parent is AbstractGuiNode2D) {
            v += parent.x
            parent = parent.parent
        }
        return v
    }
    val globalY: Int; get() {
        var v = y
        var parent = parent
        while (parent != null && parent is AbstractGuiNode2D) {
            v += parent.y
            parent = parent.parent
        }
        return v
    }

    fun forEachNode2d(consumer: (AbstractGuiNode2D) -> Unit) {
        forEachChild {

            if (it is AbstractGuiNode2D) consumer(it)
        }
    }

    fun enableChildClipping(x: Int = globalX, y: Int = globalY, w: Int = this.w, h: Int = this.h) {
        clipChildren = true
        childClipRect.x = x
        childClipRect.y = y
        childClipRect.z = x + w
        childClipRect.w = y + h
    }

    /**
     * Doesn't work exactly like [GuiGraphics.enableScissor] as it does not need to be called every frame.
     * Instead, you may call it once and any future draws for this node alone will behave like [GuiGraphics.enableScissor]
     * followed by [GuiGraphics.disableScissor]. Children are not affected by this method, for that use [enableChildClipping]
     * you may disable this behavior using [disableScissor]
     */
    fun enableScissor(x: Int = globalX, y: Int = globalY, w: Int = this.w, h: Int = this.h) {
        scissorRect.x = x
        scissorRect.y = y
        scissorRect.z = x + w
        scissorRect.w = y + h
        scissor = true
    }

    fun disableScissor() {
        scissor = false
    }

    fun disableChildClipping() {
        clipChildren = false
    }

    fun center() {
        x = MC.window.guiScaledWidth / 2 - w / 2
        y = MC.window.guiScaledHeight / 2 - h / 2
    }

    override var x: Int; get() = getX() + xOffset; set(v) {setX(v)}
    override var y: Int; get() = getY() + yOffset; set(v) {setY(v)}
    override var w: Int; get() = getWidth(); set(v) {setWidth(v)}
    override var h: Int; get() = getHeight(); set(v) {setHeight(v)}
    @JvmName("funSetX") fun getX() = internalX
    @JvmName("funGetY") fun getY() = internalY
    fun getWidth() = max(internalW, minWidth)
    fun getHeight() = max(internalH, minHeight)
    @JvmName("funSetX") fun setX(x: Int) {this.internalX = x}
    @JvmName("funSetY") fun setY(y: Int) {this.internalY = y}
    override fun getRectangle(): ScreenRectangle = ScreenRectangle(x, y, w, h)
    open fun getGlobalRectangle(): ScreenRectangle = ScreenRectangle(globalX, globalY, w, h)
    override fun setWidth(w: Int) {internalW = w}
    override fun setHeight(h: Int) {internalH = h}

    private fun renderSelf(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (scissor) guiGraphics.enableScissor(scissorRect.x, scissorRect.y, scissorRect.z, scissorRect.w)
        guiGraphics.pose().pushPose()
        render(guiGraphics, mouseX, mouseY, partialTick, globalX, globalY)
        guiGraphics.pose().popPose()
        if (scissor) guiGraphics.disableScissor()
    }
    final override fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (!visible) return
        if (!drawSelfLast) renderSelf(guiGraphics, mouseX, mouseY, partialTick)
        if (clipChildren) guiGraphics.enableScissor(childClipRect.x, childClipRect.y, childClipRect.z, childClipRect.w)
        if (this is ScrollableContainer && childClipRect.z > 0 && childClipRect.w > 0 && clipChildren) {
//            println(childClipRect)
        }
        forEachChild {
            guiGraphics.pose().pushPose()
            if (it is AbstractGuiNode2D) {
                it.render(guiGraphics, mouseX, mouseY, partialTick)
            }
            guiGraphics.pose().popPose()
        }
        if (clipChildren) guiGraphics.disableScissor()
        if (drawSelfLast) renderSelf(guiGraphics, mouseX, mouseY, partialTick)
    }
    open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float, globalX: Int, globalY: Int) {}
    open fun isMouseOver(mouseX: Number, mouseY: Number): Boolean {
        if (!active) return false
        else {
            var parent = this.parent
            while (parent != null) {
                if (parent is AbstractGuiNode2D && parent.clipChildren) {
                    val rect = parent.childClipRect
                    if (mouseX !in rect.x..rect.z || mouseY !in rect.y..rect.w) return false
                }
                parent = parent.parent
            }
            return mouseX.toInt() in globalX..(globalX + w) && mouseY.toInt() in globalY..(globalY + h)
        }
    }

    fun Vector2i.globalize() = Vector2i(x + globalX, y + globalY)
    fun <T: Number> T.globalX() = toInt() + globalX
    fun <T: Number> T.globalY() = toInt() + globalY
    fun Vector2i.localize() = Vector2i(x - globalX, y - globalY)
    fun <T: Number> T.localX() = toInt() - globalX
    fun <T: Number> T.localY() = toInt() - globalY

}