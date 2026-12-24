package net.thebrokenscript.brokencore.api.client.util

import com.mojang.blaze3d.Blaze3D
import net.minecraft.client.Minecraft
import net.minecraft.client.MouseHandler
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.mixin.client.features.gui.GuiGraphicsInvoker
import net.thebrokenscript.brokencore.impl.mixin.client.features.gui.MouseHandlerInvoker
import org.joml.Matrix4f
import org.joml.Quaternionf

@Suppress("UnusedReceiverParameter")
object ClientMixinBridge {
    @JvmStatic
    internal var trueFov = 0.0;
    @JvmStatic
    internal var trueCameraQuaternion = Quaternionf()
    @JvmStatic
    internal var trueWorldProjMat = Matrix4f()
    @JvmStatic
    internal var trueWorldModelMat = Matrix4f()
    val Minecraft.fov get() = trueFov
    @Suppress("UnusedReceiverParameter")
    val Minecraft.cameraQuaternion get() = Quaternionf(trueCameraQuaternion)

    @Suppress("UnusedReceiverParameter")
    val Minecraft.worldProjectionMatrix get() = Matrix4f(trueWorldProjMat)
    @Suppress("UnusedReceiverParameter")
    val Minecraft.worldModelMatrix get() = Matrix4f(trueWorldModelMat)

    fun GuiGraphics.blitTiled(
        sprite: ResourceLocation,
        x: Int,
        y: Int,
        blitOffset: Int,
        width: Int,
        height: Int,
        uPosition: Int,
        vPosition: Int,
        spriteWidth: Int,
        spriteHeight: Int,
        nineSliceWidth: Int,
        nineSliceHeight: Int,

    ) {
        val sprite = MC.guiSprites.getSprite(sprite)
        this as GuiGraphicsInvoker
        `bc$blitTiledSprite`(sprite, x, y, blitOffset, width, height, uPosition, vPosition, spriteWidth, spriteHeight, nineSliceWidth, nineSliceHeight)
    }

    fun MouseHandler.turnPlayer() {
        this as MouseHandlerInvoker
        val lastTime = `bc$getLastTime`()
        val d0 = Blaze3D.getTime()
        val d1 = d0 - lastTime
        `bc$setLastTime`(d0)
        `bc$turnPlayer`(d1)
    }

    fun GuiGraphics.blitNineSliced(
        sprite: ResourceLocation,
        x: Int,
        y: Int,
        blitOffset: Int,
        width: Int,
        height: Int,
        npWidth: Int,
        npHeight: Int,
        lPadding: Int,
        rPadding: Int,
        tPadding: Int,
        bPadding: Int
    ) {
        val sprite = MC.guiSprites.getSprite(sprite)
        val nineSlice = GuiSpriteScaling.NineSlice(npWidth, npHeight, GuiSpriteScaling.NineSlice.Border(lPadding, tPadding, rPadding, bPadding))
        this as GuiGraphicsInvoker
        `bc$blitNineSlicedSprite`(sprite, nineSlice, x, y, blitOffset, width, height)
    }
}