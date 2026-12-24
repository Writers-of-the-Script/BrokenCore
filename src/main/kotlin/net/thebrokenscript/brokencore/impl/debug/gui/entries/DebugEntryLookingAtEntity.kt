package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryLookingAtEntity : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.crosshairPickEntity

        if (entity != null) {
            displayer.addFactToGroup(DebugGroup.LOOKING_AT_ENTITY, "Coordinates") { fact ->
                fact
                    .formattedValue("%.2f", entity.x)
                    .text(", ")
                    .formattedValue("%.2f", entity.y)
                    .text(", ")
                    .formattedValue("%.2f", entity.z)
            }

            displayer.addFactToGroup(DebugGroup.LOOKING_AT_ENTITY, "Type") { fact ->
                fact.value(BuiltInRegistries.ENTITY_TYPE.getKey(entity.type).toString())
            }
        }
    }
}