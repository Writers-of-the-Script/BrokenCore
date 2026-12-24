package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.client.shader.PostShaderManager
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryPostEffects : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val effectIds = PostShaderManager.ids()

        if (effectIds.isNotEmpty()) {
            displayer.addFactToGroup(DebugGroup.MISC, "Post Effects") { fact ->
                fact.value(effectIds.joinToString(", ", transform = ResourceLocation::toString))
            }
        }
    }
}