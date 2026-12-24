package net.thebrokenscript.brokencore.impl.mixin.features.multipart;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.thebrokenscript.brokencore.impl.mixinterfaces.MultipartServerLevelState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Predicate;

@Mixin(Level.class)
public class LevelMixin {
    @Inject(
        method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
        at = @At("RETURN")
    )
    private void bc$addMultipartsPred(
        Entity entity,
        AABB boundingBox,
        Predicate<? super Entity> predicate,
        CallbackInfoReturnable<List<Entity>> cir,
        @Local List<Entity> list
    ) {
        var me = (Level) (Object) this;

        if (!(me instanceof ServerLevel server)) return;

        var ents = ((MultipartServerLevelState) server).bc$getMultipartEntities();

        for (var part : ents.values()) {
            if (part != entity && part.getBoundingBox().intersects(boundingBox) && predicate.test(part)) {
                list.add(part);
            }
        }
    }

    @Inject(
        method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V",
        at = @At("RETURN")
    )
    private <T extends Entity> void bc$addMultipartsTest(
        EntityTypeTest<Entity, T> entityTypeTest,
        AABB bounds,
        Predicate<? super T> predicate,
        List<? super T> output,
        int maxResults,
        CallbackInfo ci
    ) {
        var me = (Level) (Object) this;

        if (!(me instanceof ServerLevel server)) return;

        var ents = ((MultipartServerLevelState) server).bc$getMultipartEntities();

        for (var part : ents.values()) {
            T t = entityTypeTest.tryCast(part);

            if (t != null && t.getBoundingBox().intersects(bounds) && predicate.test(t)) {
                output.add(t);

                if (output.size() >= maxResults) break;
            }
        }
    }
}
