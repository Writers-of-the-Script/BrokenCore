package net.thebrokenscript.brokencore.api.media.sound

import net.thebrokenscript.brokencore.impl.BrokenCore
import org.lwjgl.openal.AL11

fun checkALError() {
    val err = AL11.alGetError()

    if (err != AL11.AL_NO_ERROR) {
        val report = "OpenAL error: ${AL11.alGetString(err)}"

        BrokenCore.LOGGER.error(report)
        throw IllegalStateException(report)
    }
}
