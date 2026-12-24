package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.DebugEntityNameGenerator
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.info.DebugBeeInfo
import net.thebrokenscript.brokencore.impl.debug.info.DebugGoalInfo
import net.thebrokenscript.brokencore.impl.debug.renderer.text.TextDebugger
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.util.*
import kotlin.math.roundToInt

object BeeDebugRenderer : TextDebugger<Entity, DebugBeeInfo>(DebugOptions.BEES) {
    // show for all
    var SHOW_GOAL_FOR_ALL_BEES = true
    var SHOW_NAME_FOR_ALL_BEES = true
    var SHOW_HIVE_FOR_ALL_BEES = true
    var SHOW_FLOWER_POS_FOR_ALL_BEES = true
    var SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true

    // show for selected
    var SHOW_GOAL_FOR_SELECTED_BEE = true
    var SHOW_NAME_FOR_SELECTED_BEE = true
    var SHOW_HIVE_FOR_SELECTED_BEE = true
    var SHOW_FLOWER_POS_FOR_SELECTED_BEE = true
    var SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true

    // limits & settings
    private const val MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30.0
    private const val MAX_TARGETING_DIST = 8
    private const val TEXT_SCALE = 0.32f

    // ARGB32
    private const val ORANGE = 0xFFFFA500.toInt()
    private const val GRAY = 0xFFCCCCCC.toInt()
    private const val PINK = 0xFFFE7F9C.toInt()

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
        debugValues.forEachEntity(DebugSubscriptions.BEES) { entity, beeInfo ->
            if (minecraft.player!!.closerThan(entity, MAX_RENDER_DIST_FOR_BEE_OVERLAY)) {
                renderBeeInfo(
                    entity, beeInfo, debugValues.getEntityValue(DebugSubscriptions.GOAL_SELECTORS, entity)
                )
            }
        }

        renderFlowerInfos(debugValues)
    }

    private fun renderFlowerInfos(debugValues: DebugValueAccess) {
        val beesPerFlower = mutableMapOf<BlockPos, MutableSet<UUID>>()

        debugValues.forEachEntity(DebugSubscriptions.BEES) { entity, bee ->
            if (bee.flowerPos.isPresent) {
                beesPerFlower.computeIfAbsent(bee.flowerPos.get()) { mutableSetOf() }.add(entity.getUUID())
            }
        }

        beesPerFlower.forEach { (flowerPos, beesWithThisFlower) ->
            val beeNames = beesWithThisFlower.map { DebugEntityNameGenerator.getEntityName(it) }.toSet()
            var row = 1

            Gizmos.billboardTextOverBlock(beeNames.toString(), flowerPos, row++, 0xFFFFFF00.toInt(), TEXT_SCALE)
            Gizmos.billboardTextOverBlock("Flower", flowerPos, row, 0xFFFFFFFF.toInt(), TEXT_SCALE)
            Gizmos.cuboid(flowerPos, 0.05f, GizmoStyle.fill(ARGB.colorFromFloat(0.3f, 0.8f, 0.8f, 0.0f)))
        }
    }

    override fun isSelected(entity: Entity) = Objects.equals(lastLookedAtUuid, entity.getUUID())

    private fun renderBeeInfo(entity: Entity, beeInfo: DebugBeeInfo, goalInfo: DebugGoalInfo?) {
        val selected = isSelected(entity)
        var row = 0

        if (selected) {
            if (SHOW_NAME_FOR_SELECTED_BEE) {
                Gizmos.billboardTextOverMob(entity, row++, beeInfo.toString(), 0xFFFFFFFF.toInt(), 0.48f)
            }

            if (SHOW_HIVE_FOR_SELECTED_BEE) {
                if (beeInfo.hivePos.isEmpty) {
                    Gizmos.billboardTextOverMob(entity, row++, "No hive", PINK, TEXT_SCALE)
                } else {
                    Gizmos.billboardTextOverMob(
                        entity,
                        row++,
                        "Hive: " + getPosDescription(entity, beeInfo.hivePos.get()),
                        0xFFFFFF00.toInt(),
                        TEXT_SCALE
                    )
                }
            }

            if (SHOW_FLOWER_POS_FOR_SELECTED_BEE) {
                if (beeInfo.flowerPos.isEmpty) {
                    Gizmos.billboardTextOverMob(entity, row++, "No flower", PINK, TEXT_SCALE)
                } else {
                    Gizmos.billboardTextOverMob(
                        entity,
                        row++,
                        "Flower: " + getPosDescription(entity, beeInfo.flowerPos.get()),
                        0xFFFFFF00.toInt(),
                        TEXT_SCALE
                    )
                }
            }

            if (SHOW_GOAL_FOR_SELECTED_BEE && goalInfo != null) {
                for ((_, isRunning, name) in goalInfo.goals) {
                    if (isRunning) {
                        Gizmos.billboardTextOverMob(entity, row++, name, 0xFF00FF00.toInt(), TEXT_SCALE)
                    }
                }
            }

            if (SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE && beeInfo.travelTicks > 0) {
                val color = if (beeInfo.travelTicks < 2400) GRAY else ORANGE

                Gizmos.billboardTextOverMob(
                    entity, row, "Travelling: " + beeInfo.travelTicks + " ticks", color, TEXT_SCALE
                )
            }
        } else {
            if (SHOW_NAME_FOR_ALL_BEES) {
                Gizmos.billboardTextOverMob(entity, row++, beeInfo.toString(), 0xFFFFFFFF.toInt(), 0.48f)
            }

            if (SHOW_HIVE_FOR_ALL_BEES) {
                if (beeInfo.hivePos.isEmpty) {
                    Gizmos.billboardTextOverMob(entity, row++, "No hive", PINK, TEXT_SCALE)
                } else {
                    Gizmos.billboardTextOverMob(
                        entity,
                        row++,
                        "Hive: " + getPosDescription(entity, beeInfo.hivePos.get()),
                        0xFFFFFF00.toInt(),
                        TEXT_SCALE
                    )
                }
            }

            if (SHOW_FLOWER_POS_FOR_ALL_BEES) {
                if (beeInfo.flowerPos.isEmpty) {
                    Gizmos.billboardTextOverMob(entity, row++, "No flower", PINK, TEXT_SCALE)
                } else {
                    Gizmos.billboardTextOverMob(
                        entity,
                        row++,
                        "Flower: " + getPosDescription(entity, beeInfo.flowerPos.get()),
                        0xFFFFFF00.toInt(),
                        TEXT_SCALE
                    )
                }
            }

            if (SHOW_GOAL_FOR_ALL_BEES && goalInfo != null) {
                for ((_, isRunning, name) in goalInfo.goals) {
                    if (isRunning) {
                        Gizmos.billboardTextOverMob(entity, row++, name, 0xFF00FF00.toInt(), TEXT_SCALE)
                    }
                }
            }

            if (SHOW_TRAVEL_TICKS_FOR_ALL_BEES && beeInfo.travelTicks > 0) {
                val color = if (beeInfo.travelTicks < 2400) GRAY else ORANGE

                Gizmos.billboardTextOverMob(
                    entity, row, "Travelling: " + beeInfo.travelTicks + " ticks", color, TEXT_SCALE
                )
            }
        }
    }

    private fun getPosDescription(entity: Entity, pos: BlockPos): String {
        val dist = pos.distToCenterSqr(entity.position())
        val distRounded = (dist * 10.0).roundToInt() / 10.0

        return pos.toShortString() + " (dist " + distRounded + ")"
    }

    private fun updateLastLookedAtUuid() {
        DebugRenderers
            .getTargetedEntity(minecraft.getCameraEntity(), MAX_TARGETING_DIST)
            .ifPresent { lastLookedAtUuid = it.getUUID() }
    }
}