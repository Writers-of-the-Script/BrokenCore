package net.thebrokenscript.brokencore.impl.mixin.compat.sodium;

import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({TextureAtlas.class})
public interface BCTextureAtlasAccessor {
    @Invoker("getWidth")
    int tbs$getWidth();

    @Invoker("getHeight")
    int tbs$getHeight();
}
