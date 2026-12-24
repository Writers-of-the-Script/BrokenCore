package net.thebrokenscript.brokencore.impl.mixin.features.brain;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Supplier;

@Mixin(SensorType.class)
public interface SensorTypeInvoker {
    @Invoker("<init>")
    static <E extends LivingEntity, T extends Sensor<E>> SensorType<T> bc$newType(Supplier<T> name) {
        throw new AssertionError();
    }
}
