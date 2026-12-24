package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.info.DebugBrainDump
import net.thebrokenscript.brokencore.impl.debug.renderer.text.TextDebugger
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import java.util.*

object BrainDebugRenderer : TextDebugger<Entity, DebugBrainDump>(DebugOptions.BRAINS) {
    // limits & settings
    private const val MAX_RENDER_DIST_FOR_BRAIN_INFO = 30.0
    private const val MAX_TARGETING_DIST = 8
    private const val TEXT_SCALE = 0.32f

    // ARGB32
    private const val CYAN = 0xFF00FFFF.toInt()
    private const val GRAY = 0xFFCCCCCC.toInt()
    private const val PINK = 0xFFFE7F9C.toInt()
    private const val ORANGE = 0xFFFFA500.toInt()

    private var lastLookedAtUuid: UUID? = null

    init {
        textLine(
            DebugOptions.BRAIN_TEXT_NAME,
            scale = 0.48f,
            color = 0xFFFFFFFF.toInt(),
        ) { _, dump -> dump.name }

        textLine(
            DebugOptions.BRAIN_TEXT_PROFESSION,
            scale = TEXT_SCALE,
            color = 0xFFFFFFFF.toInt(),
        ) { _, dump -> "${dump.profession} ${dump.xp} xp" }

        textLine(
            DebugOptions.BRAIN_TEXT_HEALTH,
            scale = TEXT_SCALE,
            color = { _, dump, _ -> if (dump.health < dump.maxHealth) ORANGE else 0xFFFFFFFF.toInt() },
        ) { _, dump ->
            "health: ${String.format("%.1f", dump.health)} / ${String.format("%.1f", dump.maxHealth)}"
        }

        textLine(
            DebugOptions.BRAIN_TEXT_INVENTORY,
            scale = TEXT_SCALE,
            color = PINK,
        ) { _, dump -> dump.inventory }

        text(
            DebugOptions.BRAIN_TEXT_BEHAVIORS,
            scale = TEXT_SCALE,
            color = CYAN,
        ) { _, dump -> dump.behaviors }

        text(
            DebugOptions.BRAIN_TEXT_ACTIVITIES,
            scale = TEXT_SCALE,
            color = 0xFF00FF00.toInt(),
        ) { _, dump -> dump.activities }

        textLine(
            DebugOptions.BRAIN_TEXT_ANGER_LEVEL,
            scale = TEXT_SCALE,
            color = PINK,
        ) { _, dump ->
            if (dump.angerLevel != 0xFFFFFFFF.toInt()) "Anger Level: ${dump.angerLevel}" else null
        }

        text(
            DebugOptions.BRAIN_TEXT_GOSSIPS,
            scale = TEXT_SCALE,
            color = { _, dump, line -> if (line.startsWith(dump.name)) 0xFFFFFFFF.toInt() else ORANGE },
        ) { _, dump -> dump.gossips }

        textLine(
            DebugOptions.BRAIN_TEXT_WANTS_GOLEM,
            scale = TEXT_SCALE,
            color = ORANGE,
        ) { _, dump ->
            if (dump.wantsGolem) "Wants Golem" else null
        }

        text(
            DebugOptions.BRAIN_TEXT_MEMORIES,
            scale = TEXT_SCALE,
            color = GRAY,
        ) { _, dump -> dump.memories.reversed() }
    }

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        values.forEachEntity(DebugSubscriptions.BRAINS) { entity, brainDump ->
            if (minecraft.player!!.closerThan(entity, MAX_RENDER_DIST_FOR_BRAIN_INFO)) {
                renderTexts(entity, brainDump)
            }
        }

        if (!minecraft.player!!.isSpectator) {
            DebugRenderers
                .getTargetedEntity(minecraft.getCameraEntity(), MAX_TARGETING_DIST)
                .ifPresent { entity -> lastLookedAtUuid = entity.getUUID() }
        }
    }

    override fun isSelected(entity: Entity) = Objects.equals(lastLookedAtUuid, entity.getUUID())
}