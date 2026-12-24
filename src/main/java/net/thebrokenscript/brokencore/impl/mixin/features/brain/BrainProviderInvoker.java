package net.thebrokenscript.brokencore.impl.mixin.features.brain;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Collection;
import java.util.function.Supplier;

@Mixin(Brain.Provider.class)
public interface BrainProviderInvoker {
    @Invoker("<init>")
    static <E extends LivingEntity> Brain.Provider<E> bc$newProvider(Collection<? extends MemoryModuleType<?>> memoryTypes, Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes) {
        throw new AssertionError();
    }
}
