package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

// FIXME: don't particle types need to registered on server as well?

@ForceRuntimeInit
object BCParticleTypes {
    @JvmField
    val INVISIBLE = BCReg.simpleParticle("invisible")
}