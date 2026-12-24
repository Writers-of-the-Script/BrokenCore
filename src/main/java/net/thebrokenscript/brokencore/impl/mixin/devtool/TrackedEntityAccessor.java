package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(ChunkMap.TrackedEntity.class)
public interface TrackedEntityAccessor {
    @Accessor("entity")
    Entity bc$entity();

    @Accessor("seenBy")
    Set<ServerPlayerConnection> bc$seenBy();
}
