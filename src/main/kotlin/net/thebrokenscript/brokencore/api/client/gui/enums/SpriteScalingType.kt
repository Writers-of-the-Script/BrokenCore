package net.thebrokenscript.brokencore.api.client.gui.enums

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.settings.NinePatchSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.blitNineSliced
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.blitTiled
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit



@Suppress("DuplicatedCode", "unused")
enum class SpriteScalingType(
    private val renderFunc: (guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) -> Unit,
    private val nodelessRenderFunc: (guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) -> Unit,
) {
    KEEP(
        {a, b, c, d -> keep(a, b, c, d)},
        {a, b, c, d, e, f, g, h -> keep(a, b, c, d, e, f, g, h)},


    ),
    KEEP_ASPECT(
        {a, b, c, d -> keepAspect(a, b, c, d)},
        {a, b, c, d, e, f, g, h -> keepAspect(a, b, c, d, e, f, g, h)},
    ),
    STRETCH(
        {a, b, c, d -> stretch(a, b, c, d)},
        {a, b, c, d, e, f, g, h -> stretch(a, b, c, d, e, f, g, h)},
    ),
    /**
     * PERFORMANCE NOTE:
     *
     * Generally one should use larger (recommended 64x64) resolution textures for this
     * as due to the way minecraft draws tiling gui textures (see [GuiGraphics.blitTiledSprite]).
     * performance scaling roughly by O((sizeX / resolutionX) * (sizeY / resolutionY))
     */
    TILE(
        {a, b, c, d -> tile(a, b, c, d)},
        {a, b, c, d, e, f, g, h -> tile(a, b, c, d, e, f, g, h)},
    ),
    /**
     * PERFORMANCE NOTE:
     *
     * Generally one should use larger (recommended 64x64) resolution textures for this
     * as due to the way minecraft draws tiling gui textures (see [GuiGraphics.blitTiledSprite]).
     * performance scaling roughly by O((sizeX / resolutionX) * (sizeY / resolutionY))
     */
    NINE_PATCH(
        {a, b, c, d -> ninePatch(a, b, c, d)},
        {a, b, c, d, e, f, g, h -> ninePatch(a, b, c, d, e, f, g, h)},
    );

    fun render(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, scaling: SpriteScalingSettings) =
        renderFunc(guiGraphics, sprite, node2D, scaling.ninePatchSettings)

    fun render(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) =
        nodelessRenderFunc(guiGraphics, sprite, scaling, x, y, zIndex, w, h)



    @ForceRuntimeInit
    private companion object {

        private fun keep(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) {
            guiGraphics.blitSprite(sprite, x, y, zIndex, w, h, )
        }
        private fun keep(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) {
            val x = node2D.globalX
            val y = node2D.globalY
            val contents = MC.guiSprites.getSprite(sprite).contents()
            val w = contents.width()
            val h = contents.height()
            guiGraphics.blitSprite(sprite, x, y, node2D.zIndex, w, h, )
        }
        private fun keepAspect(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) {
            val contents = MC.guiSprites.getSprite(sprite).contents()
            val spriteW = contents.width()
            val spriteH = contents.height()
            if (w == spriteW && h == spriteH) guiGraphics.blitSprite(sprite, x, y, w, h)
            val scaleVertical = h < w
            val ratio = if (scaleVertical) spriteH.toFloat() / spriteW else spriteW.toFloat() / spriteH
            if (scaleVertical)
                guiGraphics.blitSprite(sprite, x, y, zIndex, w, (h * ratio).toInt(), )
            else
                guiGraphics.blitSprite(sprite, x, y, zIndex, (w * ratio).toInt(), h, )
        }

        private fun keepAspect(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) {
            val x = node2D.globalX
            val y = node2D.globalY
            val contents = MC.guiSprites.getSprite(sprite).contents()
            val spriteW = contents.width()
            val spriteH = contents.height()
            val nodeW = node2D.w
            val nodeH = node2D.h
            if (nodeW == spriteW && nodeH == spriteH) guiGraphics.blitSprite(sprite, x, y, nodeW, nodeH)
            val scaleVertical = nodeH < nodeW
            val ratio = if (scaleVertical) spriteH.toFloat() / spriteW else spriteW.toFloat() / spriteH
            if (scaleVertical)
                guiGraphics.blitSprite(sprite, x, y, node2D.zIndex, nodeW, (nodeH * ratio).toInt(), )
            else
                guiGraphics.blitSprite(sprite, x, y, node2D.zIndex, (nodeW * ratio).toInt(), nodeH, )
        }
        private fun stretch(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) {
            guiGraphics.blitSprite(sprite, x, y, zIndex, w, h, )
        }
        private fun stretch(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) {
            val x = node2D.globalX
            val y = node2D.globalY
            guiGraphics.blitSprite(sprite, x, y, node2D.zIndex, node2D.w, node2D.h, )
        }
        private fun tile(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) {
            val x = node2D.globalX
            val y = node2D.globalY
            val contents = MC.guiSprites.getSprite(sprite).contents()
            val w = contents.width()
            val h = contents.height()
            guiGraphics.blitTiled(
                sprite,
                x,
                y,
                node2D.zIndex,
                node2D.w,
                node2D.h,
                0,
                0,
                w,
                h,
                w,
                h
            )
        }
        private fun tile(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) {
            val contents = MC.guiSprites.getSprite(sprite).contents()
            val spriteWidth = contents.width()
            val spriteHeight = contents.height()
            guiGraphics.blitTiled(
                sprite,
                x,
                y,
                zIndex,
                w,
                h,
                0,
                0,
                spriteWidth,
                spriteHeight,
                spriteWidth,
                spriteHeight
            )
        }
        private fun ninePatch(guiGraphics: GuiGraphics, sprite: ResourceLocation, scaling: SpriteScalingSettings, x: Int, y: Int, zIndex: Int, w: Int, h: Int) {
            val ninePatchPadding = scaling.ninePatchSettings
            guiGraphics.blitNineSliced(
                sprite,
                x,
                y,
                zIndex,
                w,
                h,
                ninePatchPadding.w,
                ninePatchPadding.h,
                ninePatchPadding.l,
                ninePatchPadding.r,
                ninePatchPadding.t,
                ninePatchPadding.b
            )
        }
        private fun ninePatch(guiGraphics: GuiGraphics, sprite: ResourceLocation, node2D: AbstractGuiNode2D, ninePatchSettings: NinePatchSettings) {
            val x = node2D.globalX
            val y = node2D.globalY
            guiGraphics.blitNineSliced(
                sprite,
                x,
                y,
                node2D.zIndex,
                node2D.w,
                node2D.h,
                ninePatchSettings.w,
                ninePatchSettings.h,
                ninePatchSettings.l,
                ninePatchSettings.r,
                ninePatchSettings.t,
                ninePatchSettings.b
            )
        }
    }

}