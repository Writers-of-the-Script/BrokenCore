package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.thebrokenscript.brokencore.impl.debug.info.DebugBreezeInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MobDebugExt;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Breeze.class)
public abstract class BreezeMixin implements DebugValueSource {
    @Shadow
    public abstract Brain<Breeze> getBrain();

    @Override
    public void bc$registerDebugValues(@NotNull ServerLevel level, @NotNull Registration registration) {
        ((MobDebugExt) this).bc$registerMobDebugValues(level, registration);

        registration.register(
            DebugSubscriptions.BREEZES, () -> new DebugBreezeInfo(
                this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map(Entity::getId),
                this.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_TARGET)
            )
        );
    }
}
