package net.thebrokenscript.brokencore.api.client.gui.settings

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.enums.SpriteScalingType

// If it weren't for the fact data classes expose non-public primary constructors, this would be one
class SpriteScalingSettings private constructor(val type: SpriteScalingType, val ninePatchSettings: NinePatchSettings = NinePatchSettings.NONE) {
    val l get() = ninePatchSettings.l
    val r get() = ninePatchSettings.t
    val t get() = ninePatchSettings.t
    val b get() = ninePatchSettings.b
    val w get() = l + r
    val h get() = t + b

    fun render(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D) =
        type.render(guiGraphics, sprite, node2D, this)

    fun render(guiGraphics: GuiGraphics, sprite: ResourceLocation, x: Int, y: Int, zIndex: Int, w: Int, h: Int) =
        type.render(guiGraphics, sprite, this, x, y, zIndex, w, h)

    fun clip(guiGraphics: GuiGraphics, x: Int, y: Int, w: Int, h: Int, func: () -> Unit) {
        guiGraphics.enableScissor(x + l, y + t, x + w - r, x + h - b)
        func()
        guiGraphics.disableScissor()
    }

    fun clip(guiGraphics: GuiGraphics, node: AbstractGuiNode2D, func: () -> Unit) {
        clip(guiGraphics, node.globalX, node.globalY, node.w, node.h, func)
    }

    fun enableChildClipping(node: AbstractGuiNode2D) {
        node.enableChildClipping(node.x + l, node.y + t, node.x + node.w - r, node.x + node.h - b)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SpriteScalingSettings

        if (type != other.type) return false
        if (ninePatchSettings != other.ninePatchSettings) return false

        return true
    }

    fun toJson(): JsonArray {
        return buildJsonArray {
            add(type.ordinal)
            add(ninePatchSettings.l)
            add(ninePatchSettings.r)
            add(ninePatchSettings.t)
            add(ninePatchSettings.b)
        }
    }

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + ninePatchSettings.hashCode()
        return result
    }

    companion object {
        val KEEP = SpriteScalingSettings(SpriteScalingType.KEEP)
        val KEEP_ASPECT = SpriteScalingSettings(SpriteScalingType.KEEP_ASPECT)
        val STRETCH = SpriteScalingSettings(SpriteScalingType.STRETCH)
        val TILE = SpriteScalingSettings(SpriteScalingType.TILE)
        fun createNinePatch(ninePatchSettings: NinePatchSettings) = SpriteScalingSettings(SpriteScalingType.NINE_PATCH, ninePatchSettings)
        fun fromJson(jsonArray: JsonArray): SpriteScalingSettings {
            val type = SpriteScalingType.entries[jsonArray[0].jsonPrimitive.int]
            return when(type) {
                SpriteScalingType.NINE_PATCH -> createNinePatch(
                    NinePatchSettings(
                        jsonArray[1].jsonPrimitive.int,
                        jsonArray[2].jsonPrimitive.int,
                        jsonArray[3].jsonPrimitive.int,
                        jsonArray[4].jsonPrimitive.int,
                    )
                )
                SpriteScalingType.STRETCH -> STRETCH
                SpriteScalingType.TILE -> TILE
                SpriteScalingType.KEEP -> KEEP
                SpriteScalingType.KEEP_ASPECT -> KEEP_ASPECT
            }

        }
    }
}