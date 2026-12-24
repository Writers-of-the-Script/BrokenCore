package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.sounds.SoundSource
import net.thebrokenscript.brokencore.api.registry.SoundCategoryRegistry
import net.thebrokenscript.brokencore.api.media.sound.SoundSourceFactory
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.SoundCategory

@ForceRuntimeInit
@SoundCategory
object BCSoundCategories : SoundCategoryRegistry() {
    @JvmField
    val BC_CHASE: SoundSource = SoundSourceFactory.createSoundSourceCategory("bc_chase")
}