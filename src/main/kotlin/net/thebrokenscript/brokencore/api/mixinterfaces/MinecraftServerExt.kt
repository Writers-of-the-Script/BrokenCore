package net.thebrokenscript.brokencore.api.mixinterfaces

import net.thebrokenscript.brokencore.api.queue.WorkQueue

@Suppress("PropertyName")
interface MinecraftServerExt {
    val `bc$queue`: WorkQueue
}
