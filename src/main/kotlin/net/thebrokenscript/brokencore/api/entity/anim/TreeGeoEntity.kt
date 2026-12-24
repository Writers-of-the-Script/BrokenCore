
package net.thebrokenscript.brokencore.api.entity.anim

import net.thebrokenscript.brokencore.api.animation.gecko.AnimationTree
import net.thebrokenscript.brokencore.api.animation.gecko.AnimationTreeEnum
import software.bernie.geckolib.animatable.stateless.StatelessGeoEntity
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.animation.AnimationController


interface TreeGeoEntity<E, T: TreeGeoEntity<E, T>> : StatelessGeoEntity where E : AnimationTreeEnum<E>, E : Enum<E> {
    val tree: AnimationTree<E, T>
    val controllerName: String
    val transitionTime get() = 0
    val readyForRendering get() = tree.firstClientUpdate

    val currentAnimation: String? get() = tree.currentAnimation?.animName

    fun clientUpdate(old: E?, new: E) {}

    override fun registerControllers(reg: AnimatableManager.ControllerRegistrar) {
        reg.add(AnimationController(this, controllerName, transitionTime) {
            it.controller.transitionLength(transitionTime)
            it.setAndContinue(it.controller.currentRawAnimation)
        })
    }
}