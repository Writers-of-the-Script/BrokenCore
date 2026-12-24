package net.thebrokenscript.brokencore.impl.compat.vivecraft

import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
class NoopVRInterface : VRInterface {
    override fun isVrEnabled() = false
}
