package net.thebrokenscript.brokencore.api.mixinterfaces

@Suppress("FunctionName")
interface PlayerInputExt {
    fun `bc$getStrafe`(): Float
    fun `bc$getForward`(): Float
    fun `bc$getJumping`(): Boolean
    fun `bc$getSneaking`(): Boolean
}
