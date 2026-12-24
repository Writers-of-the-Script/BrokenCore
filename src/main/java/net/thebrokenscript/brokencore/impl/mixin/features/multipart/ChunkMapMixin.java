package net.thebrokenscript.brokencore.impl.mixin.features.multipart;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.api.entity.multipart.MultipartEntityPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public class ChunkMapMixin {
    @Inject(
        method = "addEntity",
        at = @At("HEAD"),
        cancellable = true
    )
    public void bc$preventMultipartAdd(Entity entity, CallbackInfo ci) {
        if (entity instanceof MultipartEntityPart) ci.cancel();
    }
}
