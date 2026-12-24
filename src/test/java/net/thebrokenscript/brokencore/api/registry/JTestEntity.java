package net.thebrokenscript.brokencore.api.registry;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class JTestEntity extends Entity {
    public JTestEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        throw new AssertionError("Test compile only. This should never be called.");
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        throw new AssertionError("Test compile only. This should never be called.");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        throw new AssertionError("Test compile only. This should never be called.");
    }
}
