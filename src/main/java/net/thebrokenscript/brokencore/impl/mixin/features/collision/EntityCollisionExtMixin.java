package net.thebrokenscript.brokencore.impl.mixin.features.collision;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.thebrokenscript.brokencore.api.mixinterfaces.EntityCollisionExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class EntityCollisionExtMixin implements EntityCollisionExt {
    @Unique private boolean bc$isCollidable = true;

    @ModifyReturnValue(
        method = "canBeCollidedWith",
        at = @At("RETURN")
    )
    public boolean bc$modifyCollidable(boolean original) {
        return original && bc$isCollidable;
    }

    @Override
    public boolean getBc$isCollidable() {
        return bc$isCollidable;
    }

    @Override
    public void setBc$isCollidable(boolean b) {
        bc$isCollidable = b;
    }
}
