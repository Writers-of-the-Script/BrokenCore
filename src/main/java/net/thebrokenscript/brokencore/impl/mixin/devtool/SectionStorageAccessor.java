package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.world.level.chunk.storage.SectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Optional;

@Mixin(SectionStorage.class)
public interface SectionStorageAccessor<R> {
    @Invoker("getOrLoad")
    Optional<R> bc$getOrLoad(long sectionKey);
}
