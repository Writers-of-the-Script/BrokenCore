package net.thebrokenscript.brokencore.api.entity.fake_player

import net.minecraft.network.DisconnectionDetails
import net.minecraft.network.PacketSendListener
import net.minecraft.network.chat.ChatType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.PlayerChatMessage
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.network.protocol.game.*
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.CommonListenerCookie
import net.minecraft.server.network.ServerGamePacketListenerImpl
import net.minecraft.world.entity.RelativeMovement

class FakePlayerPacketListener(server: MinecraftServer, player: ServerPlayer) : ServerGamePacketListenerImpl(
    server, DUMMY_CONNECTION, player, CommonListenerCookie.createInitial(player.gameProfile, false)
) {
    override fun tick() {}
    override fun resetPosition() {}
    override fun disconnect(message: Component) {}
    override fun handlePlayerInput(packet: ServerboundPlayerInputPacket) {}
    override fun handleMoveVehicle(packet: ServerboundMoveVehiclePacket) {}
    override fun handleAcceptTeleportPacket(packet: ServerboundAcceptTeleportationPacket) {}
    override fun handleRecipeBookSeenRecipePacket(packet: ServerboundRecipeBookSeenRecipePacket) {}
    override fun handleRecipeBookChangeSettingsPacket(packet: ServerboundRecipeBookChangeSettingsPacket) {}
    override fun handleSeenAdvancements(packet: ServerboundSeenAdvancementsPacket) {}
    override fun handleCustomCommandSuggestions(packet: ServerboundCommandSuggestionPacket) {}
    override fun handleSetCommandBlock(packet: ServerboundSetCommandBlockPacket) {}
    override fun handleSetCommandMinecart(packet: ServerboundSetCommandMinecartPacket) {}
    override fun handlePickItem(packet: ServerboundPickItemPacket) {}
    override fun handleRenameItem(packet: ServerboundRenameItemPacket) {}
    override fun handleSetBeaconPacket(packet: ServerboundSetBeaconPacket) {}
    override fun handleSetStructureBlock(packet: ServerboundSetStructureBlockPacket) {}
    override fun handleSetJigsawBlock(packet: ServerboundSetJigsawBlockPacket) {}
    override fun handleJigsawGenerate(packet: ServerboundJigsawGeneratePacket) {}
    override fun handleSelectTrade(packet: ServerboundSelectTradePacket) {}
    override fun handleEditBook(packet: ServerboundEditBookPacket) {}
    override fun handleEntityTagQuery(packet: ServerboundEntityTagQueryPacket) {}
    override fun handleBlockEntityTagQuery(packet: ServerboundBlockEntityTagQueryPacket) {}
    override fun handleMovePlayer(packet: ServerboundMovePlayerPacket) {}
    override fun teleport(x: Double, y: Double, z: Double, yaw: Float, pitch: Float) {}
    override fun handlePlayerAction(packet: ServerboundPlayerActionPacket) {}
    override fun handleUseItemOn(packet: ServerboundUseItemOnPacket) {}
    override fun handleUseItem(packet: ServerboundUseItemPacket) {}
    override fun handleTeleportToEntityPacket(packet: ServerboundTeleportToEntityPacket) {}
    override fun handleResourcePackResponse(packet: ServerboundResourcePackPacket) {}
    override fun handlePaddleBoat(packet: ServerboundPaddleBoatPacket) {}
    override fun onDisconnect(details: DisconnectionDetails) {}
    override fun send(packet: Packet<*>) {}
    override fun send(packet: Packet<*>, sendListener: PacketSendListener?) {}
    override fun handleSetCarriedItem(packet: ServerboundSetCarriedItemPacket) {}
    override fun handleChat(packet: ServerboundChatPacket) {}
    override fun handleAnimate(packet: ServerboundSwingPacket) {}
    override fun handlePlayerCommand(packet: ServerboundPlayerCommandPacket) {}
    override fun handleInteract(packet: ServerboundInteractPacket) {}
    override fun handleClientCommand(packet: ServerboundClientCommandPacket) {}
    override fun handleContainerClose(packet: ServerboundContainerClosePacket) {}
    override fun handleContainerClick(packet: ServerboundContainerClickPacket) {}
    override fun handlePlaceRecipe(packet: ServerboundPlaceRecipePacket) {}
    override fun handleContainerButtonClick(packet: ServerboundContainerButtonClickPacket) {}
    override fun handleSetCreativeModeSlot(packet: ServerboundSetCreativeModeSlotPacket) {}
    override fun handleSignUpdate(packet: ServerboundSignUpdatePacket) {}
    override fun handleKeepAlive(packet: ServerboundKeepAlivePacket) {}
    override fun handleCustomPayload(packet: ServerboundCustomPayloadPacket) {}
    override fun handleClientInformation(packet: ServerboundClientInformationPacket) {}
    override fun handlePlayerAbilities(packet: ServerboundPlayerAbilitiesPacket) {}
    override fun handleChangeDifficulty(packet: ServerboundChangeDifficultyPacket) {}
    override fun handleLockDifficulty(packet: ServerboundLockDifficultyPacket) {}

    override fun teleport(
        x: Double, y: Double, z: Double, yaw: Float, pitch: Float, relativeSet: MutableSet<RelativeMovement>
    ) {
    }

    override fun ackBlockChangesUpTo(sequence: Int) {}
    override fun handleChatCommand(packet: ServerboundChatCommandPacket) {}
    override fun handleChatAck(packet: ServerboundChatAckPacket) {}
    override fun addPendingMessage(message: PlayerChatMessage) {}
    override fun sendPlayerChatMessage(message: PlayerChatMessage, boundChatType: ChatType.Bound) {}
    override fun sendDisguisedChatMessage(content: Component, boundChatType: ChatType.Bound) {}
    override fun handleChatSessionUpdate(packet: ServerboundChatSessionUpdatePacket) {}

    // this might not be doable properly :(
    // i dont have a channel implementation because netty sucks

    companion object {
        private val DUMMY_CONNECTION = FakeConnection()
    }
}