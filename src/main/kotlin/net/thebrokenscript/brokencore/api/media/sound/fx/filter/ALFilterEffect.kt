package net.thebrokenscript.brokencore.api.media.sound.fx.filter

import com.mojang.blaze3d.audio.Channel
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import org.lwjgl.openal.EXTEfx

abstract class ALFilterEffect : AudioEffect<ALFilterEffect>() {

    abstract val alId: Int

    var gain by filterPropFloat(
        0x1,
        1f,
        0f,
        1f
    )

    override fun setupFilter(chan: Channel) {
        if (!FancyAudio.HAS_EFX || !isSetup) return
        EXTEfx.alFilteri(effectId, EXTEfx.AL_FILTER_TYPE, alId)
        checkALError()
    }

    override fun setup(chan: Channel) {}
}