package net.thebrokenscript.brokencore.impl.mixin.features.faketime;

import net.minecraft.world.level.dimension.DimensionType;
import net.thebrokenscript.brokencore.api.client.level.FakeTimeOfDay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DimensionType.class)
public class DimensionTypeMixin {
    @Inject(method = "timeOfDay", at = @At("RETURN"), cancellable = true)
    public void brokencore$replaceTimeOfDay(long dayTime, CallbackInfoReturnable<Float> cir) {
        if (!FakeTimeOfDay.IN_EFFECT) return;

        cir.setReturnValue(FakeTimeOfDay.TIME_OF_DAY);
    }
}
