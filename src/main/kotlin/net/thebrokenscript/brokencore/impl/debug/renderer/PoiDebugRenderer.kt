package net.thebrokenscript.brokencore.impl.debug.renderer

import com.google.common.collect.Iterables
import com.google.common.collect.Lists
import com.google.common.collect.Maps
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.DebugEntityNameGenerator
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.info.DebugPoiInfo
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object PoiDebugRenderer : DebugRenderer(DebugOptions.POIS) {
    private const val MAX_RENDER_DIST_FOR_POI_INFO = 30.0
    private const val TEXT_SCALE = 0.32f
    private const val ORANGE = 0xFFFFA500.toInt()

    private fun highlightPoi(poiPos: BlockPos) {
        val padding = 0.05f

        Gizmos.cuboid(poiPos, padding, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)))
    }

    private fun renderTextOverPoi(text: String, poi: DebugPoiInfo, row: Int, color: Int) {
        Gizmos.billboardTextOverBlock(text, poi.pos, row, color, TEXT_SCALE)
    }

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val playerPos = BlockPos.containing(camX, camY, camZ)

        values.forEachBlock(DebugSubscriptions.POIS) { pos, poi ->
            if (playerPos.closerThan(pos, MAX_RENDER_DIST_FOR_POI_INFO)) {
                highlightPoi(pos)
                renderPoiInfo(poi, values)
            }
        }

        getGhostPois(values).forEach { (poiPos, value) ->
            if (values.getBlockValue(DebugSubscriptions.POIS, poiPos) == null) {
                if (playerPos.closerThan(poiPos, MAX_RENDER_DIST_FOR_POI_INFO)) {
                    renderGhostPoi(poiPos, value)
                }
            }
        }
    }

    private fun getGhostPois(debugValues: DebugValueAccess): MutableMap<BlockPos, MutableList<String>> {
        val ghostPois: MutableMap<BlockPos, MutableList<String>> = Maps.newHashMap()

        debugValues.forEachEntity(
            DebugSubscriptions.BRAINS
        ) { _, brainDump ->
            for (poiPos in Iterables.concat(brainDump.pois, brainDump.potentialPois)) {
                ghostPois.computeIfAbsent(poiPos) { Lists.newArrayList() }.add(brainDump.name)
            }
        }

        return ghostPois
    }

    private fun renderGhostPoi(poiPos: BlockPos, names: MutableList<String>) {
        val padding = 0.05f

        Gizmos.cuboid(poiPos, padding, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)))
        Gizmos.billboardTextOverBlock(names.toString(), poiPos, 0, 0xFFFFFF00.toInt(), TEXT_SCALE)
        Gizmos.billboardTextOverBlock("Ghost POI", poiPos, 1, 0xFFFF0000.toInt(), TEXT_SCALE)
    }

    private fun renderPoiInfo(poi: DebugPoiInfo, debugValues: DebugValueAccess) {
        var row = 0

        if (BrainDebugRenderer.enabled) {
            val ticketHolderNames = getTicketHolderNames(poi, false, debugValues)

            if (ticketHolderNames.size < 4) {
                renderTextOverPoi("Owners: $ticketHolderNames", poi, row, 0xFFFFFF00.toInt())
            } else {
                renderTextOverPoi(ticketHolderNames.size.toString() + " ticket holders", poi, row, 0xFFFFFF00.toInt())
            }

            row++

            val potentialTicketHolderNames = getTicketHolderNames(poi, true, debugValues)

            if (potentialTicketHolderNames.size < 4) {
                renderTextOverPoi("Candidates: $potentialTicketHolderNames", poi, row, ORANGE)
            } else {
                renderTextOverPoi(potentialTicketHolderNames.size.toString() + " potential owners", poi, row, ORANGE)
            }

            row++
        }

        renderTextOverPoi("Free tickets: " + poi.freeTicketCount, poi, row, 0xFFFFFF00.toInt())
        renderTextOverPoi(poi.poiType, poi, ++row, 0xFFFFFFFF.toInt())
    }

    private fun getTicketHolderNames(
        poi: DebugPoiInfo, potential: Boolean, debugValues: DebugValueAccess
    ): MutableList<String> {
        val names = mutableListOf<String>()

        debugValues.forEachEntity(DebugSubscriptions.BRAINS) { entity, brainDump ->
            val include = if (potential) brainDump.hasPotentialPoi(poi.pos) else brainDump.hasPoi(poi.pos)

            if (include) {
                names.add(DebugEntityNameGenerator.getEntityName(entity.getUUID()))
            }
        }

        return names
    }
}