package net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d;

import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.collision.OBB;

public interface AABBExt {
    boolean bc$shouldUseObb();
    OBB bc$obb();
    void bc$setObb(OBB obb);

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    default boolean bc$isGravityBody() {
        return false;
    }

    default void bc$setGravityBody(OBB obb) {
        bc$setGravityBody(obb, Vec3.ZERO);
    }

    default void bc$setGravityBody(OBB obb, Vec3 centerOffset) {
        bc$setObb(obb);
    }

    default Vec3 bc$gravityBodyCenterOffset() {
        return Vec3.ZERO;
    }
}
