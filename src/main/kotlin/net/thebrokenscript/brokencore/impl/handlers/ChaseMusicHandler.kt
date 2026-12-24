package net.thebrokenscript.brokencore.impl.handlers

import net.minecraft.sounds.SoundEvent
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.LevelTickEvents
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.registry.objects.ChaseRegistry
import net.thebrokenscript.brokencore.api.registry.util.ChaseSightTracker
import net.thebrokenscript.brokencore.api.media.sound.FancyAudio
import net.thebrokenscript.brokencore.api.media.sound.FancySoundInstance
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.registry.BCSoundCategories

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object ChaseMusicHandler {

    var music: FancySoundInstance? = null
    var currentSound: SoundEvent? = null

    init {
        LevelTickEvents.POST.on {
            if (level.isClientSide) {
                val player = MC.player ?: return@on

                if (level.gameTime % 10 != 0L) return@on

                val aabb = AABB(player.blockPosition()).inflate(192.0)

                var shouldPlay = false
                var soundToPlay: SoundEvent? = null

                outer@ for ((entityClass, rules) in ChaseRegistry.allGroups()) {
                    val entities = level.getEntitiesOfClass(entityClass, aabb)

                    if (rules.any { it.requiresSight }) {
                        entities.forEach { ChaseSightTracker.update(it, player) }
                    }

                    for (rule in rules) {
                        if (entities.any { rule.invokeIsChasing(it, player) }) {
                            shouldPlay = true
                            soundToPlay = rule.sound.get()
                            break@outer
                        }
                    }
                }

                if (shouldPlay) {
                    if (music == null || music!!.isStopped || currentSound != soundToPlay) {
                        music?.let { FancyAudio.stop(it) }
                        music = FancyAudio.play(soundToPlay!!, BCSoundCategories.BC_CHASE, 0.75f, looping = true)
                        currentSound = soundToPlay
                    }
                } else {
                    if (music != null) {
                        FancyAudio.stop(music!!)
                        music = null
                        currentSound = null
                    }
                }
            }
        }
    }
}