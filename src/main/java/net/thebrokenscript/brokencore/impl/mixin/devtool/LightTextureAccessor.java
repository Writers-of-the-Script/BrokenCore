package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LightTexture.class)
public interface LightTextureAccessor {
    @Accessor("lightTextureLocation")
    ResourceLocation bc$lightTextureLocation();
}
