package net.thebrokenscript.brokencore.impl.mixin.devtool;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.lighting.LayerLightSectionStorage;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LayerLightSectionStorageDebugExt;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LayerLightSectionStorage.class)
public class LayerLightSectionStorageMixin implements LayerLightSectionStorageDebugExt {
    @Shadow @Final private LongSet columnsWithSources;

    @Override
    public boolean bc$lightOnInColumn(final long sectionZeroNode) {
        return this.columnsWithSources.contains(sectionZeroNode);
    }
}
