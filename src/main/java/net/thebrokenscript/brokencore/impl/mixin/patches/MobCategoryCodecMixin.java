package net.thebrokenscript.brokencore.impl.mixin.patches;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(MobCategory.class)
public abstract class MobCategoryCodecMixin {
    @SuppressWarnings({"rawtypes", "unchecked", "deprecation"})
    @WrapOperation(
        method = "<clinit>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/StringRepresentable;fromEnum(Ljava/util/function/Supplier;)Lnet/minecraft/util/StringRepresentable$EnumCodec;"
        )
    )
    private static StringRepresentable.EnumCodec bc$resolveExtendedCategories(Supplier values, Operation<StringRepresentable.EnumCodec> original) {
        return new StringRepresentable.EnumCodec((MobCategory[]) values.get(), name -> {
            for (MobCategory category : MobCategory.values()) {
                if (category.getSerializedName().equals(name)) return category;
            }
            return null;
        });
    }
}
