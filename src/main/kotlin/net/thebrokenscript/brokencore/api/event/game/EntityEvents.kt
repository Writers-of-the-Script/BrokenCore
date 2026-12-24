package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent

object EntityEvents {
    @JvmField
    val MOUNT = GameEvent<Mount>()

    @JvmField
    val SPAWN = GameEvent<Spawn>()

    @JvmField
    val PLAY_SOUND = GameEvent<PlaySound>()

    open class Spawn(
        val entity: Entity, override var canceled: Boolean = false
    ) : Cancelable

    open class PlaySound @JvmOverloads constructor(
        val entity: Entity,
        val level: Level,
        val soundEvent: SoundEvent,
        val category: SoundSource,
        val position: Vec3,
        val volume: Float,
        val pitch: Float,
        val clientSide: Boolean,
        override var canceled: Boolean = false
    ) : Cancelable

    open class Mount @JvmOverloads constructor(
        val mounting: Entity,
        val vehicle: Entity,
        val level: Level,
        val isMounting: Boolean,
        val isDismounting: Boolean = !isMounting,
        override var canceled: Boolean = false
    ) : Cancelable
}
