package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.Camera
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.DebugEntityNameGenerator
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.info.DebugBeeInfo
import net.thebrokenscript.brokencore.impl.debug.info.DebugHiveInfo
import net.thebrokenscript.brokencore.impl.debug.renderer.text.TextDebugger
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.util.*

object BeeHiveDebugRenderer : TextDebugger<Entity, DebugBeeInfo>(DebugOptions.BEE_HIVES) {
    // show
    var SHOW_HIVE_MEMBERS = true
    var SHOW_BLACKLISTS = true

    // limits & settings
    private const val MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30.0
    private const val MAX_TARGETING_DIST = 8
    private const val TEXT_SCALE = 0.32f

    // ARGB32
    private const val ORANGE = 0xFFFFA500.toInt()
    private const val GRAY = 0xFFCCCCCC.toInt()

    private fun getBeeUuidsAsString(uuids: Collection<UUID>): String = if (uuids.isEmpty()) {
        "-"
    } else {
        if (uuids.size > 3) uuids.size.toString() + " bees"
        else uuids.joinToString(", ") { DebugEntityNameGenerator.getEntityName(it) }
    }

    private fun highlightHive(hivePos: BlockPos) {
        val padding = 0.05f

        Gizmos.cuboid(hivePos, padding, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)))
    }

    private fun renderTextOverHive(text: String, hivePos: BlockPos, row: Int, color: Int) {
        Gizmos.billboardTextOverBlock(text, hivePos, row, color, TEXT_SCALE)
    }

    private var lastLookedAtUuid: UUID? = null

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        doRender(values)

        if (!minecraft.player!!.isSpectator) {
            updateLastLookedAtUuid()
        }
    }

    private fun doRender(debugValues: DebugValueAccess) {
        val playerPos = camera.blockPosition
        val hiveBlacklistMap = createHiveBlacklistMap(debugValues)

        debugValues.forEachBlock(DebugSubscriptions.BEE_HIVES) { pos, hive ->
            if (playerPos.closerThan(pos, MAX_RENDER_DIST_FOR_HIVE_OVERLAY)) {
                highlightHive(pos)
                val beesWhoBlacklistThisHive = hiveBlacklistMap.getOrDefault(pos, mutableSetOf())
                renderHiveInfo(pos, hive, beesWhoBlacklistThisHive, debugValues)
            }
        }

        getGhostHives(debugValues).forEach { (ghostHivePos, value) ->
            if (playerPos.closerThan(ghostHivePos, MAX_RENDER_DIST_FOR_HIVE_OVERLAY)) {
                renderGhostHive(ghostHivePos, value)
            }
        }
    }

    private fun createHiveBlacklistMap(debugValues: DebugValueAccess) = debugValues
        .flatMapEachEntity(DebugSubscriptions.BEES) { ent, bee -> bee.blacklistedHives.map { it to ent.uuid } }
        .groupBy({ it.first }) { it.second }
        .mapValues { it.value.toSet() }

    private fun renderGhostHive(ghostHivePos: BlockPos, hiveMemberNames: List<String>) {
        val padding = 0.05f

        Gizmos.cuboid(ghostHivePos, padding, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.2f, 0.2f, 1.0f)))
        Gizmos.billboardTextOverBlock(hiveMemberNames.toString(), ghostHivePos, 0, 0xFFFFFF00.toInt(), TEXT_SCALE)
        Gizmos.billboardTextOverBlock("Ghost Hive", ghostHivePos, 1, 0xFFFF0000.toInt(), TEXT_SCALE)
    }

    private fun renderHiveInfo(
        hivePos: BlockPos,
        hive: DebugHiveInfo,
        beesWhoBlacklistThisHive: Collection<UUID>,
        debugValues: DebugValueAccess
    ) {
        var row = 0

        if (SHOW_BLACKLISTS && !beesWhoBlacklistThisHive.isEmpty()) {
            renderTextOverHive(
                "Blacklisted by " + getBeeUuidsAsString(beesWhoBlacklistThisHive), hivePos, row++, 0xFFFF0000.toInt()
            )
        }

        if (SHOW_HIVE_MEMBERS) {
            renderTextOverHive(
                "Out: " + getBeeUuidsAsString(getHiveMembers(hivePos, debugValues)), hivePos, row++, GRAY
            )

            when (hive.occupantCount) {
                0 -> renderTextOverHive("In: -", hivePos, row++, 0xFFFFFF00.toInt())
                1 -> renderTextOverHive("In: 1 bee", hivePos, row++, 0xFFFFFF00.toInt())
                else -> renderTextOverHive("In: ${hive.occupantCount} bees", hivePos, row++, 0xFFFFFF00.toInt())
            }
        }

        renderTextOverHive("Honey: " + hive.honeyLevel, hivePos, row++, ORANGE)

        renderTextOverHive(
            hive.type.name.string + (if (hive.sedated) " (sedated)" else ""), hivePos, row, 0xFFFFFFFF.toInt()
        )
    }

    override fun isSelected(entity: Entity) = Objects.equals(lastLookedAtUuid, entity.getUUID())

    private val camera: Camera
        get() = minecraft.gameRenderer.mainCamera

    private fun getHiveMembers(hivePos: BlockPos, debugValues: DebugValueAccess): Collection<UUID> =
        debugValues.mapEachEntityNotNull(DebugSubscriptions.BEES) { ent, info -> if (info.hasHive(hivePos)) ent.uuid else null }

    private fun getGhostHives(debugValues: DebugValueAccess): Map<BlockPos, List<String>> =
        debugValues.mapEachEntityNotNull(DebugSubscriptions.BEES) { ent, bee ->
            if (bee.hivePos.isPresent && debugValues.getBlockValue(
                    DebugSubscriptions.BEE_HIVES, bee.hivePos.get()
                ) == null
            ) bee.hivePos.get() to DebugEntityNameGenerator.getEntityName(ent) else null
        }.groupBy({ it.first }) { it.second }

    private fun updateLastLookedAtUuid() {
        DebugRenderers
            .getTargetedEntity(minecraft.getCameraEntity(), MAX_TARGETING_DIST)
            .ifPresent { lastLookedAtUuid = it.getUUID() }
    }
}