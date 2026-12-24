package net.thebrokenscript.brokencore.neoforge.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import net.neoforged.neoforge.fluids.FluidType;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * FULL TRANSPARENCY DISCLOSURE
 * <p>
 * This code was created with the ***assistance*** of LLM tools.
 * No code was directly written by an LLM, and LLMs were only used to help me understand the math
 * and theory behind all this stuff, since it's something I didn't know before.
 * I essentially used an LLM as a research aid.
 * (3blue1brown videos were also used to help :D)
 * <p>
 * I understand everything going on in this code, and I wrote it myself after using an LLM for research.
 * This isn't vibe-coded.
 * <p>
 * - Redstone
 */
@Mixin(ILivingEntityExtension.class)
public interface ILivingEntityExtensionMixin {
    @Shadow LivingEntity self();

    @WrapMethod(method = "jumpInFluid")
    private void bc$rotateJumpInFluid(FluidType type, Operation<Void> original) {
        var before = self().getDeltaMovement();

        original.call(type);
        bc$rotateLiteralYDelta(before);
    }

    @WrapMethod(method = "sinkInFluid")
    private void bc$rotateSinkInFluid(FluidType type, Operation<Void> original) {
        var before = self().getDeltaMovement();

        original.call(type);
        bc$rotateLiteralYDelta(before);
    }

    @Unique
    private void bc$rotateLiteralYDelta(Vec3 before) {
        var after = self().getDeltaMovement();
        var literalY = after.y - before.y;
        var world = ((EntityGravityExt) self()).bc$toWorld(new Vec3(0.0, literalY, 0.0));

        self().setDeltaMovement(before.add(world));
    }
}
