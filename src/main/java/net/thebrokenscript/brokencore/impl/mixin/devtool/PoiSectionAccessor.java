package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;

@Mixin(PoiSection.class)
public interface PoiSectionAccessor {
    @Invoker("getPoiRecord")
    Optional<PoiRecord> bc$getPoiRecord(BlockPos pos);
}
