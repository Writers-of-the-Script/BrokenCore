package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.*;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ChunkGeneratorDebugExt;
import org.spongepowered.asm.mixin.Mixin;

import java.text.DecimalFormat;
import java.util.function.BiConsumer;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseBasedChunkGeneratorMixin implements ChunkGeneratorDebugExt {
    @Override
    public void bc$addBetterDebugScreenInfo(
        final BiConsumer<String, String> addFact,
        final RandomState random,
        final BlockPos pos
    ) {
        DecimalFormat fmt = new DecimalFormat("0.000");
        NoiseRouter router = random.router();

        DensityFunction.SinglePointContext cx = new DensityFunction.SinglePointContext(
            pos.getX(),
            pos.getY(),
            pos.getZ()
        );

        double ridges = router.ridges().compute(cx);

        addFact.accept("Temperature", fmt.format(router.temperature().compute(cx)));
        addFact.accept("Vegetation", fmt.format(router.vegetation().compute(cx)));
        addFact.accept("Continents", fmt.format(router.continents().compute(cx)));
        addFact.accept("Erosion", fmt.format(router.erosion().compute(cx)));
        addFact.accept("Depth", fmt.format(router.depth().compute(cx)));
        addFact.accept("Ridges", fmt.format(ridges));
        addFact.accept("Peaks/Valleys", fmt.format(NoiseRouterData.peaksAndValleys((float) ridges)));

        addFact.accept(
            "Initial Density without Jaggedness",
            fmt.format(router.initialDensityWithoutJaggedness().compute(cx))
        );

        addFact.accept("Final Density", fmt.format(router.finalDensity().compute(cx)));
    }
}
