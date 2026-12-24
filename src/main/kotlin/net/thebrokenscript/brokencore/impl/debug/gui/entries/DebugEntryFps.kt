package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.debug.util.refreshRateLabel
import net.thebrokenscript.brokencore.impl.mixin.devtool.WindowAccessor
import org.lwjgl.glfw.GLFW


class DebugEntryFps : DebugScreenEntry {
    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val framerateLimit = minecraft.options.framerateLimit().get()
        val sm = (minecraft.window as WindowAccessor).`bc$screenManager`()
        val monitor = sm.getMonitor(GLFW.glfwGetPrimaryMonitor())
        val activeMode = monitor?.currentMode

        displayer.addPriorityLine(
            String.format(
                "%d fps T: %s @%sHz",
                minecraft.fps,
                if (framerateLimit == 260) "inf" else framerateLimit,
                activeMode?.refreshRateLabel ?: "0"
            )
        )
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true
}