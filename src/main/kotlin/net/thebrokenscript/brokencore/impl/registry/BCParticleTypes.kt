package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object BCParticleTypes {
    @JvmField
    val INVISIBLE = BCReg.simpleParticle("invisible")
}