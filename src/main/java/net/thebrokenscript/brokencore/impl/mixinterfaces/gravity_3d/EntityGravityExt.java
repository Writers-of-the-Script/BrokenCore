package net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d;

import net.minecraft.world.phys.Vec3;
import org.joml.*;

/**
 * FULL TRANSPARENCY DISCLOSURE
 * <p>
 * This code was created with the ***assistance*** of LLM tools.
 * No code was directly written by an LLM, and LLMs were only used to help me understand the math
 * and theory behind all this stuff, since it's something I didn't know before.
 * I essentially used an LLM as a research aid.
 * (3blue1brown videos were also used to help :D)
 * <p>
 * I understand everything going on in this code, and I wrote it myself after using an LLM for research.
 * This isn't vibe-coded.
 * <p>
 * - Redstone
 */
public interface EntityGravityExt {
    Vector3fc bc$getCustomGravityDir();

    void bc$setCustomGravityDir(Vector3fc dir);

    double bc$getGravityScale();

    Quaterniondc bc$getFrame();

    boolean bc$isOnGroundGravityAware();

    default Vec3 bc$getGravityGroundNormal() {
        return null;
    }

    Vec3 bc$toWorld(Vec3 vanillaVec);

    Vec3 bc$toVanilla(Vec3 worldVec);

    /**
     * @return A **mutable** reference to the display rotation.
     */
    Quaternionfc bc$getDisplayRotation();

    /**
     * Didn't end up using this but eh I left it because /shrug lol
     * Maybe someone will find a use for it :P
     */
    Vector3dc bc$getDisplayOffset();

    void bc$updateDisplayRotation();

    /**
     * Didn't end up using this but eh I left it because /shrug lol
     * Maybe someone will find a use for it :P
     */
    void bc$updateDisplayOffset(float partialTick);
}
