package net.thebrokenscript.brokencore.api.registry.handlers

import com.zigythebird.playeranim.animation.PlayerAnimationController
import com.zigythebird.playeranim.animation.PlayerRawAnimationBuilder
import com.zigythebird.playeranim.api.PlayerAnimationAccess
import com.zigythebird.playeranim.api.PlayerAnimationFactory
import com.zigythebird.playeranimcore.animation.Animation
import com.zigythebird.playeranimcore.enums.PlayState
import net.minecraft.client.Minecraft
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.objects.PlayerAnimationLayers
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.BrokenCore.LOGGER
import net.thebrokenscript.brokencore.impl.packets.AnimatePlayerEndecData
import java.util.*

object ClientPlayerAnimationHandler {
    @Volatile
    var syncCamera = false

    @Volatile
    var bodyVisible = false

    fun registerAll() {
        PlayerAnimationLayers.layers.values.forEach { layer ->
            PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(layer.id, layer.priority) { player ->
                layer.controller?.invoke(player)
                    ?: PlayerAnimationController(player) { _, _, _ -> PlayState.CONTINUE }
            }
        }
    }

    @SideOnly(Side.CLIENT)
    fun trigger(data: AnimatePlayerEndecData) {
        val player = Minecraft.getInstance().level
            ?.getPlayerByUUID(data.playerUUID) as? AbstractClientPlayer ?: return

        val layerId = ResourceLocation.tryBuild(data.modID, data.layer) ?: return
        val animId = ResourceLocation.tryBuild(data.modID, data.animation) ?: return

        val layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, layerId)
        if (layer == null) {
            LOGGER.warn("No animation layer '{}' on player. Registered: {}", layerId, PlayerAnimationLayers.ids)
            return
        }
        val controller = layer as? PlayerAnimationController
        if (controller == null) {
            LOGGER.warn("Layer '{}' is {} not PlayerAnimationController", layerId, layer::class.java)
            return
        }

        val anim = PlayerRawAnimationBuilder.begin()
            .then(animId, if (data.loop) Animation.LoopType.LOOP else Animation.LoopType.DEFAULT)
            .build()

        syncCamera = data.syncCamera
        bodyVisible = data.bodyVisible

        controller.triggerAnimation(anim)
    }

    @SideOnly(Side.CLIENT)
    fun stopAll(playerUUID: UUID) {
        val player = Minecraft.getInstance().level
            ?.getPlayerByUUID(playerUUID) as? AbstractClientPlayer ?: return

        for (layerId in PlayerAnimationLayers.ids) {
            val controller = PlayerAnimationAccess.getPlayerAnimationLayer(player, layerId)
                as? PlayerAnimationController ?: continue
            controller.stopTriggeredAnimation()
            controller.stop()
        }
    }
}