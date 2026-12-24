package net.thebrokenscript.brokencore.api.client.resource

import net.thebrokenscript.brokencore.api.util.serde.endec
import kotlin.math.ceil
import kotlin.math.min

/**
 * The definition for a texture animation.
 * This defines metadata for an animated png, which contains several frames placed as matrix or vertical strip (see cols variable comment) in a single file.
 */
class TexAnimDef(
    /**
     * The number of frames in the animated texture.
     */
    val frames: Int,

    /**
     * The number of ticks given to each frame.
     */
    val frameTicks: Int,

    /**
     * The width of the entire texture.
     */
    val textureWidth: Int,

    /**
     * The height of the entire texture. The height of a single frame will be `textureHeight / frames`.
     */
    val textureHeight: Int,

    /**
     *  The number of columns in the sprite sheet. Defaults to 1 (vertical strip).
     *  Frames are laid out left-to-right, top-to-bottom.
     */
    val cols: Int = 1,
) {
    /**
     * The width of a frame will always be the same as the entire texture's width, since columns are defined in anim.json.
     */
    val frameWidth = textureWidth / cols

    val rows = ceil(frames.toDouble() / cols).toInt()

    /**
     * The height of a frame will always be `textureHeight / rows`.
     */
    val frameHeight = textureHeight / rows

    /**
     * The duration of this animation in ticks.
     */
    val duration = frames * frameTicks

    fun completed(playingTime: Number) = playingTime.toInt() >= duration
    fun frameIndex(playingTime: Number) = min(frames - 1, playingTime.toInt() / frameTicks)

    /**
     * UV calculations for collums and rows
     */
    fun frameU(playingTime: Number) = (frameIndex(playingTime) % cols) * frameWidth
    fun frameV(playingTime: Number) = (frameIndex(playingTime) / cols) * frameHeight

    companion object {
        val ENDEC = TexAnimDef::class.endec
    }
}
