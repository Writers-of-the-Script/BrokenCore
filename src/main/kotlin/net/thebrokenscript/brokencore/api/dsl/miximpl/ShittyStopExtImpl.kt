package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.client.sounds.SoundEngine
import net.thebrokenscript.brokencore.impl.mixinterfaces.ShittyStopExt

var SoundEngine.stopFancyAudio: Boolean
    get() = (this as ShittyStopExt).`bc$stopFancyAudio`()
    set(value) {
        (this as ShittyStopExt).`bc$setStopFancyAudio`(value)
    }
