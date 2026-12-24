package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.LevelTickEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.BooleanSupplier;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @WrapOperation(
        method = "tickChildren",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"
        )
    )
    public void bc$tickLevel(ServerLevel instance, BooleanSupplier hasTimeLeft, Operation<Void> original) {
        GameEvent.call(LevelTickEvents.PRE, new LevelTickEvents.Data(instance));
        original.call(instance, hasTimeLeft);
        GameEvent.call(LevelTickEvents.POST, new LevelTickEvents.Data(instance));
    }
}
