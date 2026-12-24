package net.thebrokenscript.brokencore.neoforge.mixin;

import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ExistingFileHelper.class)
public interface ExistingFileHelperAccessor {
    @Accessor("clientResources")
    MultiPackResourceManager brokencore$getClientResources();

    @Accessor("serverData")
    MultiPackResourceManager brokencore$getServerData();

    @Accessor("generated")
    Multimap<PackType, ResourceLocation> brokencore$getGenerated();

    @Accessor("enable")
    boolean brokencore$getEnable();
}
