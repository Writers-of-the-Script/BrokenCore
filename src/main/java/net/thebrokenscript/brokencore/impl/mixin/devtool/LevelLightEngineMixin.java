package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.level.lighting.BlockLightSectionStorage;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.lighting.SkyLightSectionStorage;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LayerLightSectionStorageDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LevelLightEngineDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;

@Mixin(LevelLightEngine.class)
public class LevelLightEngineMixin implements LevelLightEngineDebugExt {
    @Shadow @Final @Nullable private LightEngine<?, ?> blockEngine;

    @Shadow @Final @Nullable private LightEngine<?, ?> skyEngine;

    @Override
    @SuppressWarnings("unchecked")
    public boolean bc$lightOnInColumn(final long sectionZeroNode) {
        return this.blockEngine == null ||
               ((LayerLightSectionStorageDebugExt) ((LightEngineAccessor<?, BlockLightSectionStorage>) this.blockEngine).bc$storage()).bc$lightOnInColumn(
                   sectionZeroNode) && (
                   this.skyEngine == null ||
                   ((LayerLightSectionStorageDebugExt) ((LightEngineAccessor<?, SkyLightSectionStorage>) this.skyEngine).bc$storage()).bc$lightOnInColumn(
                       sectionZeroNode)
               );
    }
}
