package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ClientPacketListenerDebugExt
import java.util.*

object DebugRenderers {
    private var renderers: List<DebugRenderer> = listOf(
        ChunkBorderRenderer,
        PathfindingRenderer,
        WaterDebugRenderer,
        HeightMapRenderer,
        CollisionBoxRenderer,
        SupportBlockRenderer,
        NeighborUpdatesRenderer,
        StructureRenderer,
        LightDebugRenderer,
        SolidFaceRenderer,
        VillageSectionsDebugRenderer,
        BrainDebugRenderer,
        PoiDebugRenderer,
        BeeDebugRenderer,
        BeeHiveDebugRenderer,
        RaidDebugRenderer,
        GoalSelectorDebugRenderer,
        ChunkDebugRenderer,
        GameEventRenderer,
        GameEventListenerRenderer,
        SkyLightSectionDebugRenderer,
        BreezeDebugRenderer,
        EntityBlockIntersectionDebugRenderer,
        EntityHitboxDebugRenderer,
        ChunkCullingDebugRenderer,
        GameTestBlockHighlightRenderer,
    )

    @JvmStatic
    fun emitGizmos(frustum: Frustum, camX: Double, camY: Double, camZ: Double, partialTicks: Float) {
        val debugValues = (MC.connection as ClientPacketListenerDebugExt).`bc$createDebugValueAccess`()

        for (renderer in renderers) {
            if (!renderer.enabled) continue

            renderer.emitGizmos(camX, camY, camZ, debugValues, frustum, partialTicks)
        }
    }

    fun getTargetedEntity(cameraEntity: Entity?, maxTargetingRange: Int): Optional<Entity> {
        if (cameraEntity == null) {
            return Optional.empty()
        } else {
            val from = cameraEntity.eyePosition
            val pick = cameraEntity.getViewVector(1.0f).scale(maxTargetingRange.toDouble())
            val to = from.add(pick)
            val box = cameraEntity.boundingBox.expandTowards(pick).inflate(1.0)
            val rangeSquared = maxTargetingRange.toDouble() * maxTargetingRange

            val hitResult = ProjectileUtil.getEntityHitResult(
                cameraEntity, from, to, box, EntitySelector.ENTITY_STILL_ALIVE, rangeSquared
            )

            return if (hitResult == null) {
                Optional.empty()
            } else if (from.distanceToSqr(hitResult.getLocation()) > rangeSquared) {
                Optional.empty()
            } else {
                Optional.of(hitResult.entity)
            }
        }
    }
}
