package net.thebrokenscript.brokencore.impl.mixin.client.features.gui;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MouseHandler.class)
public interface MouseHandlerInvoker {
    @Invoker("turnPlayer")
    void bc$turnPlayer (
        double movementTime
    );
    @Accessor("lastHandleMovementTime")
    double bc$getLastTime();

    @Accessor("lastHandleMovementTime")
    void bc$setLastTime(double itemUseCooldown);
}
