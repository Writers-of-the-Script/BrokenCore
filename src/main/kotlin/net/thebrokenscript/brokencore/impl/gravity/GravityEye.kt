package net.thebrokenscript.brokencore.impl.gravity

import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.AABBExt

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
object GravityEye {
    @JvmStatic
    fun eyePosition(box: AABB, up: Vec3, eyeHeight: Double): Vec3 {
        val ext = box as AABBExt
        val height = if (ext.`bc$isGravityBody`()) {
            val body = ext.`bc$obb`()
            body.maxY - body.minY
        } else {
            box.ysize
        }
        return box.center.add(up.scale(eyeHeight - height * 0.5))
    }
}