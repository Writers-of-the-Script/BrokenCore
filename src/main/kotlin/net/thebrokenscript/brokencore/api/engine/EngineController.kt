package net.thebrokenscript.brokencore.api.engine

import net.minecraft.server.level.ServerLevel

interface EngineController {
    val namespace: String

    fun enableEvents(level: ServerLevel) = true
    fun globalEventWeight(level: ServerLevel) = 1f
    fun eventFrequency(level: ServerLevel) = 1f
}
