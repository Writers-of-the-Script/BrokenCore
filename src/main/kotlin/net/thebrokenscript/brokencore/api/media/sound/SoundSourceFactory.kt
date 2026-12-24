package net.thebrokenscript.brokencore.api.media.sound

import fuzs.extensibleenums.api.v2.core.EnumAppender
import fuzs.extensibleenums.impl.BuiltInEnumFactoriesImpl
import net.minecraft.sounds.SoundSource
import org.jetbrains.annotations.ApiStatus

@Suppress("UnstableApiUsage")
@ApiStatus.Internal
object SoundSourceFactory {
    @JvmStatic
    fun createSoundSourceCategory(identifier: String): SoundSource {
        EnumAppender.create(SoundSource::class.java, String::class.java)
            .addEnumConstant(identifier.uppercase(), identifier)
            .applyTo(SoundSource::class.java)

        return BuiltInEnumFactoriesImpl.testEnumValueAddition(SoundSource::class.java, identifier.uppercase())
    }
}