package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugFact
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryLight : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()

        if (entity != null && minecraft.level != null) {
            val feetPos: BlockPos = entity.blockPosition()

            if (DebugOptions.SHOW_SERVER_DEBUG_VALUES.enabled) {
                if (serverChunk != null) {
                    val lightEngine = serverChunk.getLevel().lightEngine

                    displayer.addFactToGroup(DebugGroup.LIGHT, "Server") { fact ->
                        fact
                            .value(lightEngine.getLayerListener(LightLayer.SKY).getLightValue(feetPos))
                            .text("sky, ")
                            .value(lightEngine.getLayerListener(LightLayer.BLOCK).getLightValue(feetPos))
                            .text(" block)")
                    }
                } else {
                    displayer.addFactToGroup(DebugGroup.LIGHT, "Server") { fact -> fact.value("Unavailable") }
                }

                displayer.addFactToGroup(DebugGroup.LIGHT, "Client") { fact ->
                    populateClientLightFact(fact, minecraft, feetPos)
                }
            } else {
                displayer.addFactToGroup(DebugGroup.MISC, "Light") { fact ->
                    populateClientLightFact(fact, minecraft, feetPos)
                }
            }
        }
    }

    companion object {
        private fun populateClientLightFact(fact: DebugFact, minecraft: Minecraft, feetPos: BlockPos): DebugFact {
            return fact
                .value(minecraft.level!!.chunkSource.lightEngine.getRawBrightness(feetPos, 0))
                .text(" (")
                .value(minecraft.level!!.getBrightness(LightLayer.SKY, feetPos))
                .text(" sky, ")
                .value(minecraft.level!!.getBrightness(LightLayer.BLOCK, feetPos))
                .text(" block)")
        }
    }
}