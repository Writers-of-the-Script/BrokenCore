package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.BiomeSourceDebugExt;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.BiConsumer;

@Mixin(MultiNoiseBiomeSource.class)
public class MultiNoiseBiomeSourceMixin implements BiomeSourceDebugExt {
    @Override
    public void bc$addBetterDebugInfo(
        final BiConsumer<String, String> addFact,
        final BlockPos feetPos,
        final Climate.Sampler sampler
    ) {
        int quartX = QuartPos.fromBlock(feetPos.getX());
        int quartY = QuartPos.fromBlock(feetPos.getY());
        int quartZ = QuartPos.fromBlock(feetPos.getZ());

        Climate.TargetPoint sampleQuantized = sampler.sample(quartX, quartY, quartZ);

        float continentalness = Climate.unquantizeCoord(sampleQuantized.continentalness());
        float erosion = Climate.unquantizeCoord(sampleQuantized.erosion());
        float temperature = Climate.unquantizeCoord(sampleQuantized.temperature());
        float humidity = Climate.unquantizeCoord(sampleQuantized.humidity());
        float weirdness = Climate.unquantizeCoord(sampleQuantized.weirdness());
        double peaksAndValleys = NoiseRouterData.peaksAndValleys(weirdness);

        OverworldBiomeBuilder biomeBuilder = new OverworldBiomeBuilder();

        addFact.accept("(BB) Peaks/Valleys", OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(peaksAndValleys));
        addFact.accept("(BB) Continents", biomeBuilder.getDebugStringForContinentalness(continentalness));
        addFact.accept("(BB) Erosion", biomeBuilder.getDebugStringForErosion(erosion));
        addFact.accept("(BB) Temperature", biomeBuilder.getDebugStringForTemperature(temperature));
        addFact.accept("(BB) Humidity", biomeBuilder.getDebugStringForHumidity(humidity));
    }
}
