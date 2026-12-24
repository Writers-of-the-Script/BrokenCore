package net.thebrokenscript.brokencore.impl.debug.renderer

import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.world.level.LightLayer
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object LightDebugRenderer : DebugRenderer(DebugOptions.LIGHTING) {
    private const val MAX_RENDER_DIST = 10

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val level = minecraft.level ?: return
        val playerPos = BlockPos.containing(camX, camY, camZ)
        val set = LongOpenHashSet()

        for (blockPos in BlockPos.betweenClosed(
            playerPos.offset(-MAX_RENDER_DIST, -MAX_RENDER_DIST, -MAX_RENDER_DIST),
            playerPos.offset(MAX_RENDER_DIST, MAX_RENDER_DIST, MAX_RENDER_DIST)
        )) {
            val skyBrightness = level.getBrightness(LightLayer.SKY, blockPos)
            val sectionNode = SectionPos.blockToSection(blockPos.asLong())

            if (set.add(sectionNode)) {
                Gizmos.billboardText(
                    level.chunkSource.lightEngine.getDebugData(LightLayer.SKY, SectionPos.of(sectionNode)), Vec3(
                        SectionPos.sectionToBlockCoord(SectionPos.x(sectionNode), 8).toDouble(),
                        SectionPos.sectionToBlockCoord(SectionPos.y(sectionNode), 8).toDouble(),
                        SectionPos.sectionToBlockCoord(SectionPos.z(sectionNode), 8).toDouble()
                    ), TextGizmo.Style.forColorAndCentered(0xFFFF0000.toInt()).withScale(4.8f)
                )
            }

            if (skyBrightness != 15 && DebugOptions.LIGHTING_SHOW_SKY_LIGHT.enabled) {
                val color = ARGB.srgbLerp(skyBrightness / 15.0f, 0xFF0000FF.toInt(), 0xFF00FFFF.toInt())

                Gizmos.billboardText(
                    skyBrightness.toString(),
                    Vec3.atLowerCornerWithOffset(blockPos, 0.5, 0.25, 0.5),
                    TextGizmo.Style.forColorAndCentered(color)
                )
            }

            if (DebugOptions.LIGHTING_SHOW_BLOCK_LIGHT.enabled) {
                val blockBrightness = level.getBrightness(LightLayer.BLOCK, blockPos)

                if (blockBrightness != 0) {
                    val color = ARGB.srgbLerp(blockBrightness / 15.0f, 0xFFAA0000.toInt(), 0xFFFFFF00.toInt())

                    Gizmos.billboardText(
                        level.getBrightness(LightLayer.BLOCK, blockPos).toString(),
                        Vec3.atCenterOf(blockPos),
                        TextGizmo.Style.forColorAndCentered(color)
                    )
                }
            }
        }
    }
}