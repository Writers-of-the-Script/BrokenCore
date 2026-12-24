package net.thebrokenscript.brokencore.neoforge.mixin;

import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.loading.DatagenModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(DatagenModLoader.class)
public interface DatagenModLoaderAccessor {
    @Accessor("existingFileHelper")
    static ExistingFileHelper brokencore$getExistingFileHelper() {
        throw new AssertionError();
    }
}
