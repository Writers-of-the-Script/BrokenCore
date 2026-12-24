package net.thebrokenscript.brokencore.impl.mixin.features.brain;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Collection;

@Mixin(Activity.class)
public interface ActivityInvoker {
    @Invoker("<init>")
    static Activity bc$newActivity(String name) {
        throw new AssertionError();
    }
}
