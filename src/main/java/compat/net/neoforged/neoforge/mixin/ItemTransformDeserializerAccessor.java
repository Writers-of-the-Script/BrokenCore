package compat.net.neoforged.neoforge.mixin;

import net.minecraft.client.renderer.block.model.ItemTransform;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemTransform.Deserializer.class)
public class ItemTransformDeserializerAccessor {
    @Accessor("DEFAULT_ROTATION")
    public static Vector3f brokencore$getDefaultRotation() {
        throw new AssertionError();
    }

    @Accessor("DEFAULT_TRANSLATION")
    public static Vector3f brokencore$getDefaultTranslation() {
        throw new AssertionError();
    }

    @Accessor("DEFAULT_SCALE")
    public static Vector3f brokencore$getDefaultScale() {
        throw new AssertionError();
    }
}
