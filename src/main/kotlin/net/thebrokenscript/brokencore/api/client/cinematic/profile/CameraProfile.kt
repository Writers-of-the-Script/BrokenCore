package net.thebrokenscript.brokencore.api.client.cinematic.profile

data class CameraProfile(
    val yaw: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val fov: Float = 0f,
    val speed: Float = 1f,
    val fall: Float = 0f,
    val move: Float = 0f,
    val showBody: Boolean = true,
    val swayIrregularity: Float = 0.35f,
) {
    operator fun times(w: Float) = copy(
        yaw = yaw * w,
        pitch = pitch * w,
        roll = roll * w,
        fov = fov * w,
        fall = fall * w,
        move = move * w,
    )

    companion object {
        val NONE = CameraProfile()
    }
}
