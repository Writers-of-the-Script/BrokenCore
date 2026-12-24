package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.dsl.isInsideBuildHeight
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryBiome : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()
        val level = minecraft.level

        if (entity != null && level != null) {
            val feetPos: BlockPos = entity.blockPosition()

            if (level.isInsideBuildHeight(feetPos.y)) {
                if (DebugOptions.SHOW_SERVER_DEBUG_VALUES.enabled && serverOrClientLevel is ServerLevel) {
                    displayer.addFactToGroup(DebugGroup.POSITION, "Client Biome") { fact ->
                        fact.value(printBiome(minecraft.level!!.getBiome(feetPos)))
                    }

                    displayer.addFactToGroup(DebugGroup.POSITION, "Server Biome") { fact ->
                        fact.value(printBiome(serverOrClientLevel.getBiome(feetPos)))
                    }
                } else {
                    displayer.addFactToGroup(DebugGroup.POSITION, "Biome") { fact ->
                        fact.value(printBiome(minecraft.level!!.getBiome(feetPos)))
                    }
                }
            }
        }
    }

    companion object {
        private fun printBiome(biome: Holder<Biome>) =
            biome.unwrap().map({ it.location().toString() }, { "[unregistered $it]" })
    }
}