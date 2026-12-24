package net.thebrokenscript.brokencore.impl.debug.renderer

import com.google.common.collect.ImmutableList
import net.minecraft.Util
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.CollisionContext
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.util.function.DoubleSupplier

object SupportBlockRenderer : DebugRenderer(DebugOptions.SUPPORT_BLOCKS) {
    private var lastUpdateTime = Double.MIN_VALUE
    private var surroundEntities = mutableListOf<Entity>()

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val time = Util.getNanos().toDouble()

        if (time - lastUpdateTime > 1.0E8) {
            lastUpdateTime = time

            val cameraEntity = minecraft.getCameraEntity()

            if (cameraEntity != null) {
                surroundEntities = ImmutableList.copyOf(
                    cameraEntity.level().getEntities(cameraEntity, cameraEntity.boundingBox.inflate(16.0))
                )
            }
        }

        val player = minecraft.player

        if (player != null && player.mainSupportingBlockPos.isPresent) {
            drawHighlights(player, { 0.0 }, 0xFFFF0000.toInt())
        }

        for (entity in surroundEntities) {
            if (entity !== player && !entity.isInvisible) {
                drawHighlights(entity, { getBias(entity) }, 0xFF00FF00.toInt())
            }
        }
    }

    private fun drawHighlights(entity: Entity, biasGetter: DoubleSupplier, color: Int) {
        entity.mainSupportingBlockPos.ifPresent {
            val bias = biasGetter.asDouble
            val supportingBlock = entity.onPos

            highlightPosition(supportingBlock, 0.02 + bias, color)

            val effect = entity.onPosLegacy

            if (effect != supportingBlock) {
                highlightPosition(effect, 0.04 + bias, 0xFF00FFFF.toInt())
            }
        }
    }

    private fun getBias(entity: Entity): Double {
        return 0.02 * ((entity.id + 0.132453657).toString().hashCode() % 1000) / 1000.0
    }

    private fun highlightPosition(pos: BlockPos, offset: Double, color: Int) {
        val fromX = pos.x - 2.0 * offset
        val fromY = pos.y - 2.0 * offset
        val fromZ = pos.z - 2.0 * offset
        val toX = fromX + 1.0 + 4.0 * offset
        val toY = fromY + 1.0 + 4.0 * offset
        val toZ = fromZ + 1.0 + 4.0 * offset

        Gizmos.cuboid(AABB(fromX, fromY, fromZ, toX, toY, toZ), GizmoStyle.stroke(ARGB.color(0.4f, color)))

        val shape =
            minecraft.level!!
                .getBlockState(pos)
                .getCollisionShape(minecraft.level!!, pos, CollisionContext.empty())
                .move(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())

        val style = GizmoStyle.stroke(color)

        for (aabb in shape.toAabbs()) {
            Gizmos.cuboid(aabb, style)
        }
    }
}