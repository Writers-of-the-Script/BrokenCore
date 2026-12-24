package net.thebrokenscript.brokencore.api.brain.sensors

import net.minecraft.core.GlobalPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.brain.dsl.set
import net.thebrokenscript.brokencore.api.brain.impl.BaseSensor
import net.thebrokenscript.brokencore.api.brain.util.BrainRegistryHelper
import java.util.Optional

class LineOfSightSensor<T: LivingEntity>(scanTime: Int, val bounds: AABB = AABB.of(BoundingBox.infinite()), val predicate: (Entity) -> Boolean) : BaseSensor<T>(scanTime) {
    private val lastSeenAt: MemoryModuleType<Vec3> = MemoryModuleType(Optional.of(Vec3.CODEC))

    override fun doTick(level: ServerLevel, entity: T) {
        entity.level().getEntities(entity, bounds, predicate).forEach {
            if (entity.hasLineOfSight(it)) lastSeenAt.set(entity, it.position())
        }
    }

    override fun requires() = setOf(lastSeenAt)

    override fun register() {
        BrainRegistryHelper.registerMemory(BCApi.id("last_seen_at"), lastSeenAt)
    }
}