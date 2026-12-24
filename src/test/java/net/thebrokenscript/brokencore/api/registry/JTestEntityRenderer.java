package net.thebrokenscript.brokencore.api.registry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class JTestEntityRenderer extends EntityRenderer<JTestEntity> {
    protected JTestEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(JTestEntity testEntity) {
        throw new AssertionError("Test compile only. This should never be called.");
    }
}
