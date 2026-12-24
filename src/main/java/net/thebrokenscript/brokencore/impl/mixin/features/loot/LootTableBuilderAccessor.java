package net.thebrokenscript.brokencore.impl.mixin.features.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(LootTable.Builder.class)
public interface LootTableBuilderAccessor {
    @Accessor("paramSet")
    @Nullable LootContextParamSet bc$getParamSet();

    @Accessor("randomSequence")
    @Nullable Optional<ResourceLocation> bc$getRandomSequence();
}
