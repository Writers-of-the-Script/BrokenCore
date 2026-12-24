package net.thebrokenscript.brokencore.impl.debug.gui.entries

import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.ViewArea
import net.minecraft.core.SectionPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.*
import net.thebrokenscript.brokencore.impl.mixin.devtool.LevelRendererAccessor
import net.thebrokenscript.brokencore.impl.mixin.devtool.ViewAreaAccessor
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.LevelLightEngineDebugExt
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.RenderSectionDebugExt
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ViewAreaDebugExt


class DebugEntryChunkSectionStatus : DebugScreenEntry, DebugCustomRenderer {
    companion object {
        private const val CHUNK_SECTION_SIZE_PX = 3
        private const val CHUNK_SECTION_MARGIN_PX = 2
    }

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        if (serverOrClientLevel != null) {
            displayer.addToGroup(DebugGroup.CHUNK_RENDERING, this);
        }
    }

    override fun render(graphics: GuiGraphics, left: Int, top: Int, side: ScreenSide) {
        val acc = Minecraft.getInstance().levelRenderer as LevelRendererAccessor
        val viewArea = acc.`bc$viewArea`()

        if (viewArea != null) {
            val acc2 = viewArea as ViewAreaDebugExt
            val xo = acc2.`bc$centerSectionX`()
            val zo = acc2.`bc$centerSectionZ`()
            if (xo == Int.MIN_VALUE || zo == Int.MIN_VALUE) return
            val radius = (viewArea as ViewAreaAccessor).`bc$viewDistance`()
            val visibleSections = LongOpenHashSet()
            val x = acc.`bc$visibleSections`().iterator()

            while (x.hasNext()) {
                val section = x.next()
                val sectionNode = SectionPos.blockToSection(section.origin.asLong())

                visibleSections.add(SectionPos.getZeroNode(sectionNode))
            }

            for (xx in -radius..radius) {
                for (z in -radius..radius) {
                    val color = getColorForSection(viewArea, xx + xo, z + zo)
                    val x0 = left + (radius + xx) * 5
                    val y0 = top + (radius + z) * 5

                    if (visibleSections.contains(SectionPos.getZeroNode(xx + xo, z + zo))) {
                        graphics.fill(
                            x0 - 1,
                            y0 - 1,
                            x0 + CHUNK_SECTION_SIZE_PX + 1,
                            y0 + CHUNK_SECTION_SIZE_PX + 1,
                            -1,
                        )
                    }

                    graphics.fill(x0, y0, x0 + CHUNK_SECTION_SIZE_PX, y0 + CHUNK_SECTION_SIZE_PX, color)
                }
            }
        }
    }

    private fun getColorForSection(viewArea: ViewArea, x: Int, z: Int): Int {
        val sections = (viewArea as ViewAreaAccessor).`bc$sections`()
        var hasPendingCompile = false

        for (y in viewArea.levelHeightAccessor.maxSection downTo viewArea.levelHeightAccessor.minSection) {
            val index = (viewArea as ViewAreaAccessor).`bc$getSectionIndex`(x, y, z)
            val section = sections[index]

            if (section != null) {
                val ext = section as RenderSectionDebugExt

                if (ext.`bc$hasCompileTaskScheduled`()) {
                    hasPendingCompile = true
                }

                if (!ext.`bc$getCompiled`().hasNoRenderableLayers()) {
                    return -16711936
                }
            }
        }

        if (hasPendingCompile) {
            return -256
        } else {
            val level = Minecraft.getInstance().level

            if (level == null || level.getChunk(x, z).isEmpty) {
                return -65536
            } else {
                val engine = (level.lightEngine as LevelLightEngineDebugExt)

                return if (!engine.`bc$lightOnInColumn`(SectionPos.getZeroNode(x, z))) -13108 else -16777216
            }
        }
    }

    override fun height(): Int {
        val viewArea = (Minecraft.getInstance().levelRenderer as LevelRendererAccessor).`bc$viewArea`()
        val acc = viewArea as ViewAreaAccessor?

        return if (acc == null) 0 else (acc.`bc$viewDistance`() * CHUNK_SECTION_MARGIN_PX + 1) * 5 - CHUNK_SECTION_MARGIN_PX
    }

    override fun width(groupWidth: Int): Int = height()
}