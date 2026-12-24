package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.Util
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo

object GameTestBlockHighlightRenderer : DebugRenderer(DebugOptions.GAME_TEST_BLOCK_HIGHLIGHTS) {
    private const val SHOW_POS_DURATION_MS = 10000L
    private const val PADDING = 0.02f
    private val markers = mutableMapOf<BlockPos, Marker>()

    fun highlightPos(absolutePos: BlockPos, relativePos: BlockPos) {
        val text = relativePos.toShortString()

        markers[absolutePos] = Marker(1610678016, text, Util.getMillis() + SHOW_POS_DURATION_MS)
    }

    fun clear() {
        markers.clear()
    }

    private fun renderMarker(pos: BlockPos, marker: Marker) {
        Gizmos.cuboid(pos, PADDING, GizmoStyle.fill(marker.color))

        if (marker.text.isNotEmpty()) {
            Gizmos.billboardText(
                marker.text,
                Vec3.atLowerCornerWithOffset(pos, 0.5, 1.2, 0.5),
                TextGizmo.Style.whiteAndCentered().withScale(0.16f)
            ).setAlwaysOnTop()
        }
    }

    override fun emitGizmos(
        camX: Double,
        camY: Double,
        camZ: Double,
        values: DebugValueAccess,
        frustum: Frustum,
        partialTicks: Float,
    ) {
        val time = Util.getMillis()

        markers.entries.removeIf { time > it.value.removeAtTime }
        markers.forEach { (pos, marker) -> renderMarker(pos, marker) }
    }

    @JvmRecord
    private data class Marker(val color: Int, val text: String, val removeAtTime: Long)
}