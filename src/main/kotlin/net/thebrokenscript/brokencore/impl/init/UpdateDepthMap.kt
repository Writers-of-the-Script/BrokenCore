package net.thebrokenscript.brokencore.impl.init

import net.minecraft.world.level.gameevent.GameEvent
import net.thebrokenscript.brokencore.api.dsl.centerBlockPos
import net.thebrokenscript.brokencore.api.dsl.on
import net.thebrokenscript.brokencore.api.dsl.queue
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.PlayerEvents
import net.thebrokenscript.brokencore.api.event.game.WorldEvents
import net.thebrokenscript.brokencore.api.world.DepthMap
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.registry.BCDataAttachments

@ForceRuntimeInit
internal object UpdateDepthMap {
    init {
        WorldEvents.POST_CHUNK_SPAWN_GENERATION.on {
            repeat(16) { x ->
                repeat(16) { z ->
                    DepthMap.update(level, x, level.minBuildHeight, z)
                }
            }
        }

        PlayerEvents.PLACE_BLOCK.on {

            val level = ctx.level
            val pos = ctx.clickedPos
            val chunk = level.getChunk(pos)
            val curY = DepthMap.get(chunk, pos.x, pos.z)

            if (pos.y <= curY) {
                DepthMap.update(chunk, pos.x - chunk.pos.minBlockX, pos.y, pos.z - chunk.pos.minBlockZ)
            }
        }

        GameEvent.BLOCK_DESTROY.on {
            val level = sourceEntity?.level() ?: return@on
            val pos = it.centerBlockPos
            val chunk = level.getChunk(pos)
            val curY = DepthMap.get(chunk, pos.x, pos.z)

            if (pos.y <= curY) {
                level.queue.add(1) {
                    DepthMap.update(chunk, pos.x - chunk.pos.minBlockX, pos.y, pos.z - chunk.pos.minBlockZ)
                    BCDataAttachments.DEPTH_MAP.sync(chunk)
                }
            }
        }
    }
}