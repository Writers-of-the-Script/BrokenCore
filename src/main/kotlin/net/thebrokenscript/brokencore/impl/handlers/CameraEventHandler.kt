package net.thebrokenscript.brokencore.impl.handlers

import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object CameraEventHandler {
    init {
        ClientEvents.STARTUP.on {
            CinematicCamera.registerCameraEvents()
        }
    }
}