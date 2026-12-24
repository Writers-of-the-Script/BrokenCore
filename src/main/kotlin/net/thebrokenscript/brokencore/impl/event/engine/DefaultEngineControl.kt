package net.thebrokenscript.brokencore.impl.event.engine

import net.minecraft.server.level.ServerLevel
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.engine.EngineController

object DefaultEngineControl : EngineController {
    override val namespace: String = BCApi.MOD_ID

    override fun eventFrequency(level: ServerLevel): Float = 7f / 24000f
}