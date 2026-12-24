package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.thebrokenscript.brokencore.impl.debug.subscribers.ServerDebugSubscribers;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.PathFinderDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PathNavigation.class)
public class PathNavigationMixin {
    @Shadow @Final private PathFinder pathFinder;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    public void bc$setupDebugCallback(Mob mob, Level level, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) {
            ServerDebugSubscribers subscribers = ((MinecraftServerDebugExt) serverLevel.getServer()).bc$debugSubscribers();

            ((PathFinderDebugExt) this.pathFinder).bc$setCaptureDebug(() -> subscribers.hasAnySubscriberFor(
                DebugSubscriptions.ENTITY_PATHS));
        }
    }
}
