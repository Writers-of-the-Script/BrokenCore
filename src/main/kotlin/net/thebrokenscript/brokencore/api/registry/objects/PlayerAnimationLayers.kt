package net.thebrokenscript.brokencore.api.registry.objects

import com.zigythebird.playeranim.animation.PlayerAnimationController
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.resources.ResourceLocation

object PlayerAnimationLayers {
    class Layer(
        val id: ResourceLocation,
        val priority: Int,
        val controller: ((AbstractClientPlayer) -> PlayerAnimationController)? = null
    )

    val layers = linkedMapOf<ResourceLocation, Layer>()
    val ids: Set<ResourceLocation> get() = layers.keys
}