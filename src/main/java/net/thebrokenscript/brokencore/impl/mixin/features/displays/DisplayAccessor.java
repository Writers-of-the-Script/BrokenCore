package net.thebrokenscript.brokencore.impl.mixin.features.displays;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Display.class)
public interface DisplayAccessor {
    @Accessor("DATA_TRANSLATION_ID")
    static EntityDataAccessor<Vector3f> bc$DATA_TRANSLATION_ID() {
        throw new AssertionError();
    }

    @Accessor("DATA_SCALE_ID")
    static EntityDataAccessor<Vector3f> bc$DATA_SCALE_ID() {
        throw new AssertionError();
    }

    @Accessor("DATA_LEFT_ROTATION_ID")
    static EntityDataAccessor<Quaternionf> bc$DATA_LEFT_ROTATION_ID() {
        throw new AssertionError();
    }

    @Accessor("DATA_RIGHT_ROTATION_ID")
    static EntityDataAccessor<Quaternionf> bc$DATA_RIGHT_ROTATION_ID() {
        throw new AssertionError();
    }

    @Invoker("setTransformationInterpolationDuration")
    void bc$setTransformationInterpolationDuration(int transformationInterpolationDuration);

    @Invoker("getTransformationInterpolationDuration")
    int bc$getTransformationInterpolationDuration();

    @Invoker("setTransformationInterpolationDelay")
    void bc$setTransformationInterpolationDelay(int transformationInterpolationDelay);

    @Invoker("getTransformationInterpolationDelay")
    int bc$getTransformationInterpolationDelay();

    @Invoker("setPosRotInterpolationDuration")
    void bc$setPosRotInterpolationDuration(int posRotInterpolationDuration);

    @Invoker("getPosRotInterpolationDuration")
    int bc$getPosRotInterpolationDuration();

    @Invoker("setBrightnessOverride")
    void bc$setBrightnessOverride(
        @Nullable Brightness brightnessOverride
    );

    @Invoker("getBrightnessOverride")
    @Nullable Brightness bc$getBrightnessOverride();

    @Invoker("setBillboardConstraints")
    void bc$setBillboardConstraints(Display.BillboardConstraints billboardConstraints);

    @Invoker("getBillboardConstraints")
    Display.BillboardConstraints bc$getBillboardConstraints();
}
