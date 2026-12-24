package net.thebrokenscript.brokencore.impl.compat.vivecraft

import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.vivecraft.api.client.VRClientAPI

@SideOnly(Side.CLIENT)
class RealVRInterface : VRInterface {
    override fun isVrEnabled() = VRClientAPI.instance().isVRActive
}
