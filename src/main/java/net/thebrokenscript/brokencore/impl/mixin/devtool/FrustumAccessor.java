package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Frustum.class)
public interface FrustumAccessor {
    @Accessor("camX")
    double bc$camX();

    @Accessor("camY")
    double bc$camY();

    @Accessor("camZ")
    double bc$camZ();

    @Accessor("matrix")
    Matrix4f bc$matrix();
}
