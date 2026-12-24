package net.thebrokenscript.brokencore.impl.mixin.features.queue;

import net.minecraft.server.MinecraftServer;
import net.thebrokenscript.brokencore.api.mixinterfaces.MinecraftServerExt;
import net.thebrokenscript.brokencore.api.queue.WorkQueue;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MinecraftServerExt {

    @Shadow
    public abstract void addTickable(Runnable tickable);

    @Unique // TODO: make final
    private WorkQueue bc$queue;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$init(CallbackInfo ci) {
        this.bc$queue = new WorkQueue();
        this.addTickable(bc$queue::tick);
    }

    @Override
    public @NotNull WorkQueue getBc$queue() {
        return bc$queue;
    }
}
