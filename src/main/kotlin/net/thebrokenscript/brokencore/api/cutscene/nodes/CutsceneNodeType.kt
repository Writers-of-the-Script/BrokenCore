package net.thebrokenscript.brokencore.api.cutscene.nodes

import io.wispforest.endec.Endec
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation

abstract class CutsceneNodeType<T : CutsceneNode>(val id: ResourceLocation) {
    abstract val endec: Endec<T>
    abstract val name: Component

    abstract fun create(): T
    abstract fun interpolate(delta: Float, a: T, b: T): T
}
