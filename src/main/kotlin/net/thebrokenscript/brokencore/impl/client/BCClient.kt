package net.thebrokenscript.brokencore.impl.client

import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import net.thebrokenscript.brokencore.api.platform.PlatformKeyBindings
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.queue.WorkQueue
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.compat.vivecraft.NoopVRInterface
import net.thebrokenscript.brokencore.impl.compat.vivecraft.RealVRInterface
import net.thebrokenscript.brokencore.impl.compat.vivecraft.VRInterface

@SideOnly(Side.CLIENT)
object BCClient {
    val queue = WorkQueue()

    @OptIn(ExperimentalAnimationApi::class)
    fun init() {
        PlatformKeyBindings.addLang()
    }

    fun tick() {
        queue.tick()
        OverlayLayer.tick()

        if (PlatformUtil.isModLoaded("vivecraft")) {
            VRInterface.instance = RealVRInterface()
        } else {
            VRInterface.instance = NoopVRInterface()
        }
    }
}
