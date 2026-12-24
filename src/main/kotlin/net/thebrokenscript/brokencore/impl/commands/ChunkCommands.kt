package net.thebrokenscript.brokencore.impl.commands

import net.minecraft.commands.CommandSourceStack
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.ishr
import net.thebrokenscript.brokencore.api.dsl.success
import net.thebrokenscript.brokencore.api.world.ChunkHelper

object ChunkCommands {
    fun CommandDSL<CommandSourceStack>.addChunkCommands() {
        group("chunk") {
            add("remove") {
                val pos = it.source.position

                ChunkHelper.clearChunk(it.source.level, pos.x, pos.z)
                it.success("Successfully cleared the chunk at (${pos.x ishr 4}, ${pos.z ishr 4})")

                0
            }
        }
    }
}
