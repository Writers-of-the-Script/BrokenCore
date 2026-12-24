package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.CraftingContainer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent

object PlayerEvents {
    @JvmField
    val CHANGE_DIMENSION = GameEvent<ChangeDimension>()

    @JvmField
    val INTERACT_BLOCK = GameEvent<InteractBlock>()

    @JvmField
    val BLOCK_HITSOUND_EMIT = GameEvent<BlockHitSoundEmit>()

    @JvmField
    val INTERACT_ENTITY = GameEvent<InteractEntity>()

    @JvmField
    val USE_ITEM = GameEvent<UseItem>()

    @JvmField
    val SLEEP = GameEvent<Sleep>()

    @JvmField
    val LOGGED_IN = GameEvent<PlayerData>()

    @JvmField
    val LOGGED_OUT = GameEvent<PlayerData>()

    @JvmField
    val RESPAWN = GameEvent<PlayerData>()

    @JvmField
    val TICK_PRE = GameEvent<PlayerData>()

    @JvmField
    val TICK_POST = GameEvent<PlayerData>()

    @JvmField
    val CRAFT_ITEM = GameEvent<CraftItem>()

    @JvmField
    val ATTACK_ENTITY = GameEvent<AttackEntity>()

    @JvmField
    val BREAK_BLOCK = GameEvent<BreakBlock>()

    @JvmField
    val PLACE_BLOCK = GameEvent<PlaceBlock>()

    @JvmField
    val CLONE = GameEvent<Clone>()

    @JvmField
    val CHAT = GameEvent<Chat>()

    open class PlayerData(val player: Player)

    open class HitResultData(val player: Player, val hitResult: BlockHitResult)

    open class BlockHitSoundEmitData(
        val hitPos: BlockPos,
        val hitDirection: Direction,
        val state: BlockState,
        val level: Level,
        val soundType: SoundType
    )

    open class ServerPlayerData(val player: ServerPlayer)

    open class ChangeDimension @JvmOverloads constructor(
        player: ServerPlayer,
        val from: ResourceKey<Level>,
        val to: ResourceKey<Level>,
        override var canceled: Boolean = false
    ) : ServerPlayerData(player), Cancelable

    open class InteractBlock @JvmOverloads constructor(
        player: ServerPlayer,
        hitResult: BlockHitResult,
        val hand: InteractionHand,
        override var canceled: Boolean = false
    ) : HitResultData(player, hitResult), Cancelable

    open class BlockHitSoundEmit @JvmOverloads constructor(
        hitPos: BlockPos,
        hitDirection: Direction,
        state: BlockState,
        level: Level,
        soundType: SoundType,
        override var canceled: Boolean = false
    ) : BlockHitSoundEmitData(hitPos, hitDirection, state, level, soundType), Cancelable

    open class InteractEntity @JvmOverloads constructor(
        player: Player,
        val hand: InteractionHand,
        val pos: BlockPos,
        val face: Direction?,
        val target: Entity,
        override var canceled: Boolean = false
    ) : PlayerData(player), Cancelable

    open class UseItem @JvmOverloads constructor(
        player: Player, val item: ItemStack, override var canceled: Boolean = false
    ) : PlayerData(player), Cancelable

    open class Sleep @JvmOverloads constructor(
        player: ServerPlayer, override var canceled: Boolean = false
    ) : ServerPlayerData(player), Cancelable

    open class CraftItem(
        val player: Player,
        val resultItem: ItemStack,
        val craftingMatrix: CraftingContainer,
    )

    open class AttackEntity @JvmOverloads constructor(
        val player: Player, val target: Entity, override var canceled: Boolean = false
    ) : Cancelable

    open class BreakBlock @JvmOverloads constructor(
        val level: LevelAccessor,
        val pos: BlockPos,
        val state: BlockState,
        val player: Player,
        override var canceled: Boolean = false
    ) : Cancelable

    open class PlaceBlock @JvmOverloads constructor(
        val ctx: BlockPlaceContext,
        val state: BlockState,
        override var canceled: Boolean = false
    ) : Cancelable

    open class Clone(
        val player: Player,
        val original: Player,
        val wasDeath: Boolean,
    )

    open class Chat @JvmOverloads constructor(
        val player: Player,
        private var messageInner: Component,
        val username: String,
        val rawText: String,
        override var canceled: Boolean = false,
        private var messageModified: Boolean = false,
    ) : Cancelable {
        val modified get() = messageModified

        var message
            get() = messageInner
            set(value) {
                messageInner = value
                messageModified = true
            }
    }
}