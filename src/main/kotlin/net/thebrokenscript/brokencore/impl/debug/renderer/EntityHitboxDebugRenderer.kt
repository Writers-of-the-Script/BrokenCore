package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.SharedConstants
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import net.thebrokenscript.brokencore.impl.debug.util.isEntityVisible
import kotlin.math.min

object EntityHitboxDebugRenderer : DebugRenderer(DebugOptions.ENTITY_HITBOXES) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        if (minecraft.level != null) {
            for (entity in minecraft.level!!.entitiesForRendering()) {
                if (!entity.isInvisible) {
                    val entityPartialTicks = minecraft.timer.getGameTimeDeltaPartialTick(
                        !minecraft.level!!.tickRateManager().isEntityFrozen(entity)
                    )

                    if (minecraft.level.isEntityVisible(
                            entity, frustum, camX, camY, camZ
                        ) && (entity !== minecraft.getCameraEntity() || minecraft.options.cameraType !== CameraType.FIRST_PERSON)
                    ) {
                        showHitboxes(entity, entityPartialTicks, false)

                        if (SharedConstants.DEBUG_SHOW_LOCAL_SERVER_ENTITY_HIT_BOXES) {
                            val serverEntity = getServerEntity(entity)

                            if (serverEntity != null) {
                                showHitboxes(entity, entityPartialTicks, true)
                            } else {
                                Gizmos.billboardText(
                                    "Missing Server Entity",
                                    entity
                                        .getPosition(entityPartialTicks)
                                        .add(0.0, entity.boundingBox.ysize + 1.5, 0.0),
                                    TextGizmo.Style.forColorAndCentered(-65536)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun getServerEntity(entity: Entity): Entity? {
        val server = minecraft.singleplayerServer

        if (server != null) {
            val level = server.getLevel(entity.level().dimension())

            if (level != null) return level.getEntity(entity.id)
        }

        return null
    }

    private fun showHitboxes(entity: Entity, partialTicks: Float, isServerEntity: Boolean) {
        val latestPosition = entity.position()
        val currentPosition = entity.getPosition(partialTicks)
        val offset = currentPosition.subtract(latestPosition)
        val mainColor = if (isServerEntity) -16711936 else -1

        Gizmos.cuboid(entity.boundingBox.move(offset), GizmoStyle.stroke(mainColor))
        Gizmos.point(currentPosition, mainColor, 2.0f)

        val vehicle = entity.vehicle

        if (vehicle != null) {
            val width: Float = min(vehicle.bbWidth, entity.bbWidth) / 2.0f
            val height = 0.0625f
            val position = vehicle.getPassengerRidingPosition(entity).add(offset)

            Gizmos.cuboid(
                AABB(
                    position.x - width,
                    position.y,
                    position.z - width,
                    position.x + width,
                    position.y + height,
                    position.z + width
                ), GizmoStyle.stroke(-256)
            )
        }

        if (entity is LivingEntity) {
            val bb = entity.boundingBox.move(offset)
            val padding = 0.01f

            Gizmos.cuboid(
                AABB(
                    bb.minX,
                    bb.minY + entity.eyeHeight - padding,
                    bb.minZ,
                    bb.maxX,
                    bb.minY + entity.eyeHeight + padding,
                    bb.maxZ
                ), GizmoStyle.stroke(-65536)
            )
        }

        if (entity is EnderDragon) {
            for (subEntity in entity.subEntities) {
                val latestSubPosition = subEntity.position()
                val currentSubPosition = subEntity.getPosition(partialTicks)
                val subOffset = currentSubPosition.subtract(latestSubPosition)

                Gizmos.cuboid(
                    subEntity.boundingBox.move(subOffset),
                    GizmoStyle.stroke(ARGB.colorFromFloat(1.0F, 0.25F, 1.0F, 0.0F))
                )
            }
        }

        val eyePosition = currentPosition.add(0.0, entity.eyeHeight.toDouble(), 0.0)
        val viewVector = entity.getViewVector(partialTicks)

        Gizmos.arrow(eyePosition, eyePosition.add(viewVector.scale(2.0)), -16776961)

        if (isServerEntity) {
            Gizmos.arrow(currentPosition, currentPosition.add(entity.deltaMovement), -256)
        }
    }
}