package net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.timeline

import kotlinx.serialization.json.*
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.events.GuiEventListener
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.client.cutscene.editor.gui.CutsceneEditorRoot
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.button.TextPanelButton
import net.thebrokenscript.brokencore.api.client.gui.container.VListContainer
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.fill
import net.thebrokenscript.brokencore.api.global.WHITE
import org.lwjgl.PointerBuffer
import org.lwjgl.system.MemoryStack
import org.lwjgl.util.tinyfd.TinyFileDialogs
import java.io.File
import kotlin.concurrent.thread
import kotlin.math.max
import kotlin.math.roundToInt

class CutsceneEditorTimeline(val root: CutsceneEditorRoot) : AbstractGuiNode2D(), GuiEventListener {
    var promptOpen = false; private set
    private val timelines = mutableListOf<CutsceneEditorTimelineTrack>()
    private var selectedLayer: Int = 0

    private val bg = addChild(CutsceneEditorConstants.createGenericBackground())
    private val list = addChild(VListContainer())
    internal val scrollContainer = list.addChild(CutsceneEditorConstants.createScrollContainer())
    private val timelineBoxContainer = scrollContainer.addChild(VListContainer())
    private val addLayerButton: TextPanelButton =
        list.addChild(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("+") {
            val track = timelineBoxContainer.addChild(CutsceneEditorTimelineTrack(this))
            timelines.add(track)
            timelineBoxContainer.updateChildren()
            scrollContainer.updateChildren()
        })
    private val saveButton: TextPanelButton = list.addChild(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("Save") {
        save {
            root.screen.currentSavePath = it
            promptOpen = false
        }
    })
    private val loadButton: TextPanelButton = list.addChild(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("Load") {
        load {
            loadJson(it)
            promptOpen = false
        }
    })
    private val freeCameraButton: TextPanelButton =
        addChild(CutsceneEditorConstants.TEXT_PANEL_SETTINGS.create("Free Camera") {
            root.screen.toggleFreeCamera()
        })
    val cursorDelta; get() = cursorTime.toFloat() / cutsceneLength
    var displaySeconds: Boolean = false
    var cutsceneLength = 1
        set(v) {
            field = max(1, v)
        }
    var cursorTime = 0
        set(v) {
            field = v
            cursorGuiPos = calcCursorGuiPos()
            timeField.text = v.toString()
        }
    private var draggingCursor = false

    internal var timelineCursorHovered = false; private set
    private var cursorGuiPos = 0f
    private fun calcCursorGuiPos() = (w.toFloat() - 24) * cursorDelta
    private val timeField = addChild(CutsceneEditorConstants.createIntField())
    private val lengthField = addChild(CutsceneEditorConstants.createIntField())

    init {
        timeField.w = 40
        lengthField.w = 40
        timeField.text = "0"
        lengthField.text = "1"

    }

    override var w: Int
        get() = super.w
        set(v) {
            scrollContainer.w = v
            timelineBoxContainer.w = v - 8
            addLayerButton.y = scrollContainer.h
            saveButton.y = scrollContainer.h
            loadButton.y = scrollContainer.h
            saveButton.w = 32
            loadButton.w = 32
            saveButton.x = addLayerButton.w + lengthField.x + lengthField.w
            loadButton.x = saveButton.x + saveButton.w
            freeCameraButton.x = loadButton.globalX + loadButton.w + 8
            freeCameraButton.y = loadButton.y
            freeCameraButton.w = 72
            bg.w = v
            timeField.x = addLayerButton.x + 4 + addLayerButton.w
            lengthField.x = timeField.x + timeField.w + 4
            super.w = v
        }
    override var h: Int
        get() = super.h
        set(v) {
            scrollContainer.h = v - addLayerButton.h
            timelineBoxContainer.h = v - addLayerButton.h
            addLayerButton.y = scrollContainer.h
            saveButton.y = scrollContainer.h
            loadButton.y = scrollContainer.h
            saveButton.w = 32
            loadButton.w = 32
            saveButton.x = addLayerButton.w + lengthField.x + lengthField.w + 8
            loadButton.x = saveButton.x + saveButton.w
            freeCameraButton.y = loadButton.y
            freeCameraButton.x = loadButton.x + loadButton.w
            freeCameraButton.w = 72
            bg.h = v
            timeField.y = addLayerButton.y
            lengthField.y = addLayerButton.y
            super.h = v
        }

    private fun xPosToTime(x: Int): Int {
        val delta = x.toFloat() / (w - 24)
        return (cutsceneLength * delta).roundToInt()
    }

    init {
        drawSelfLast = true
        timeField.text
        timeField.changeCallback = {

            cursorTime = Math.clamp(timeField.longValue, 0, cutsceneLength)
        }
        lengthField.changeCallback = {
            cutsceneLength = max(lengthField.intValue, 1)
            cursorTime = xPosToTime(cursorGuiPos.toInt())
        }
    }

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        if (timelineCursorHovered || draggingCursor) {
            guiGraphics.drawString(MC.font, "$cursorTime", mouseX + 4, mouseY - 8, -1)
        }
        if (timeField.isMouseOver(mouseX, mouseY)) {
            guiGraphics.drawString(MC.font, "Tick", mouseX + 4, mouseY - 8, -1)
        }
        if (lengthField.isMouseOver(mouseX, mouseY)) {
            guiGraphics.drawString(MC.font, "Cutscene Length", mouseX + 4, mouseY - 8, -1)
        }
        if (addLayerButton.isMouseOver(mouseX, mouseY)) {
            guiGraphics.drawString(MC.font, "Add Layer", mouseX + 4, mouseY - 8, -1)
        }
        guiGraphics.fill(
            cursorGuiPos,
            globalY.toFloat(),
            cursorGuiPos + 1f,
            globalY.toFloat() + (h - addLayerButton.h) - 8,
            zIndex,
            WHITE
        )
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        val cPos = cursorGuiPos
        val overSourceRect = isMouseOver(mouseX.toInt(), mouseY.toInt())
        val overCursor = mouseX.toInt() in (cPos - 1).toInt()..(cPos + 1).toInt()
        timelineCursorHovered = overCursor && overSourceRect
        if (draggingCursor) {
            cursorTime = xPosToTime(Math.clamp(mouseX.toLong(), 0, w - 24))
            cursorGuiPos = Math.clamp(mouseX, 0.0, w - 24.0).toFloat()
        }


        super.mouseMoved(mouseX, mouseY)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (timelineCursorHovered) draggingCursor = true
        return true
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        draggingCursor = false
        return true
    }

    fun updateSelectedLayer(layer: CutsceneEditorTimelineTrack) {
        val index = timelines.indexOf(layer)
        if (index != -1) selectedLayer = index
    }

    override fun setFocused(focused: Boolean) {
    }

    override fun isFocused() = false

    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()

    fun toJson() = buildJsonObject {
        put("length", cutsceneLength)
        put("tracks", buildJsonArray {
            for (track in timelines) add(track.toJson())
        })
    }

    fun loadJson(obj: JsonObject): CutsceneEditorTimeline {
        timelines.clear()
        val length = obj["length"]!!.jsonPrimitive.int
        val tracks = obj["tracks"]!!.jsonArray
        cutsceneLength = length
        lengthField.intValue = length
        for (arr in tracks) timelines.add(CutsceneEditorTimelineTrack.fromJson(arr.jsonArray, this))
        return this
    }

    private fun getJsonPtrBuffer(): PointerBuffer {
        val stack = MemoryStack.stackPush()
        val buffer = MemoryStack.stackPush().mallocPointer(1)
        buffer.put(stack.UTF8("*.json"))
        return buffer
    }

    fun save(callback: (String) -> Unit = {}) {
        if (promptOpen) return
        promptOpen = true
        thread { // thread it or the game shits itself, freezes then dies
            var selectedFile: String? = TinyFileDialogs.tinyfd_saveFileDialog(
                "Json files",
                ".",
                getJsonPtrBuffer(),
                null
            )

            if (selectedFile != null) {
                if (!selectedFile.endsWith(".json")) selectedFile += ".json"
                callback(selectedFile)
                val file = File(selectedFile)
                if (!file.exists()) file.createNewFile()
                file.writeText(Json.encodeToString(toJson()))
            }
        }
    }

    fun load(callback: (JsonObject) -> Unit) {
        if (promptOpen) return
        promptOpen = true
        thread {
            val selectedFile: String? = TinyFileDialogs.tinyfd_openFileDialog(
                "Json files",
                ".",
                getJsonPtrBuffer(),
                null,
                false
            )

            if (selectedFile != null) {
                val file = File(selectedFile)
                callback(Json.parseToJsonElement(file.readText()).jsonObject)
            }
        }
    }
}