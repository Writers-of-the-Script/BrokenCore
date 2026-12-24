package net.thebrokenscript.brokencore.impl.mixin.client.features.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiGraphics.class)
public interface GuiGraphicsInvoker {
    @Invoker("blitTiledSprite")
    void bc$blitTiledSprite(
        TextureAtlasSprite sprite,
        int x,
        int y,
        int blitOffset,
        int width,
        int height,
        int uPosition,
        int vPosition,
        int spriteWidth,
        int spriteHeight,
        int nineSliceWidth,
        int nineSliceHeight
    );
    @Invoker("blitNineSlicedSprite")
    void bc$blitNineSlicedSprite(
        TextureAtlasSprite sprite, GuiSpriteScaling.NineSlice nineSlice, int x, int y, int blitOffset, int width, int height
    );
}
