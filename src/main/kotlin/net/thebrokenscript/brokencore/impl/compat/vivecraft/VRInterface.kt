package net.thebrokenscript.brokencore.impl.compat.vivecraft

import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
interface VRInterface {
    fun isVrEnabled(): Boolean

    companion object {
        var instance: VRInterface? = null
    }
}
