package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.event.GameEvent
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
object ClientWorldEvents {
    @JvmField
    val BLOCK_CHANGED = GameEvent<BlockChanged>()

    open class BlockChanged(
        val level: ClientLevel,
        val pos: BlockPos,
        val old: BlockState,
        val new: BlockState,
        val flags: Int,
    )
}