package net.thebrokenscript.brokencore.impl.debug.gui.entries

import com.google.common.collect.Maps
import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.levelgen.Heightmap
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry

class DebugEntryHeightmap : DebugScreenEntry {
    companion object {
        private val HEIGHTMAP_NAMES: MutableMap<Heightmap.Types, String> = Maps.newEnumMap(
            mapOf(
                Heightmap.Types.WORLD_SURFACE_WG to "SW",
                Heightmap.Types.WORLD_SURFACE to "S",
                Heightmap.Types.OCEAN_FLOOR_WG to "OW",
                Heightmap.Types.OCEAN_FLOOR to "O",
                Heightmap.Types.MOTION_BLOCKING to "M",
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES to "ML"
            )
        )
    }

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()

        if (entity != null && minecraft.level != null && clientChunk != null) {
            val feetPos = entity.blockPosition()

            for (type in Heightmap.Types.entries) {
                displayer.addFactToGroup(DebugGroup.HEIGHTMAP, HEIGHTMAP_NAMES[type]!!) { fact ->
                    val clientHeight = clientChunk.getHeight(type, feetPos.x, feetPos.z)
                    val serverHeight = serverChunk?.getHeight(type, feetPos.x, feetPos.z) ?: -1
                    val verbose = type.sendToClient() && serverChunk != null && clientHeight != serverHeight

                    if (verbose) {
                        fact.value(clientHeight).text(" (client), ").value(serverHeight).text(" (server)")
                    } else if (type.sendToClient()) {
                        fact.value(clientHeight)
                    } else if (serverChunk != null) {
                        fact.value(serverHeight)
                    }
                }
            }

        }
    }
}