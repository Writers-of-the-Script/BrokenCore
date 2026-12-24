package net.thebrokenscript.brokencore.api.cutscene.nodes

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.serde.TaggedEndec

object CutsceneNodes {
    @JvmField
    val ENDEC = TaggedEndec<CutsceneNode>()

    @JvmField
    val TYPES = mutableMapOf<ResourceLocation, CutsceneNodeType<*>>()

    @JvmField
    val TRANSFORM = register(TransformNode.Type)

    fun <N : CutsceneNode, T : CutsceneNodeType<N>> register(ty: T): T {
        ENDEC.register(ty.id.toString(), ty.endec)
        TYPES[ty.id] = ty
        return ty
    }
}
