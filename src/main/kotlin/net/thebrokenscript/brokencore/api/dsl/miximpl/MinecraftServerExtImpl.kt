package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.mixinterfaces.MinecraftServerExt
import net.thebrokenscript.brokencore.api.queue.WorkQueue

val MinecraftServer.queue: WorkQueue
    get() = (this as MinecraftServerExt).`bc$queue`
