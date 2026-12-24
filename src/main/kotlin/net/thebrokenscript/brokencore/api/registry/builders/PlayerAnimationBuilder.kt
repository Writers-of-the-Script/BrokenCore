package net.thebrokenscript.brokencore.api.registry.builders

import com.zigythebird.playeranim.animation.PlayerAnimationController
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.PlayerAnimationLayers
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

class PlayerAnimationBuilder(private val reg: BrokenReg, private val name: String) {
    var priority: Int = 1000

    internal var controller: ((AbstractClientPlayer) -> PlayerAnimationController)? = null

    inline fun client(block: ClientScope.() -> Unit) {
        if (PlatformUtil.isClientSide()) apply { ClientScope(this).block() }
    }

    class ClientScope(private val builder: PlayerAnimationBuilder) {
        fun controller(factory: (AbstractClientPlayer) -> PlayerAnimationController) {
            builder.controller = factory
        }
    }

    fun configure(config: InstanceConsumer<PlayerAnimationBuilder>): ResourceLocation {
        gluedApply(config)
        val id = reg.id(name)
        require(id !in PlayerAnimationLayers.layers) { "Player animation layer '$id' already registered" }
        PlayerAnimationLayers.layers[id] = PlayerAnimationLayers.Layer(id, priority, controller)
        return id
    }
}