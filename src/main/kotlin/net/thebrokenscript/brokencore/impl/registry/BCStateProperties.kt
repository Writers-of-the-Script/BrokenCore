package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.world.level.block.state.properties.EnumProperty
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.block.VerticalSlabType

@ForceRuntimeInit
object BCStateProperties {
    val VERTICAL_SLAB_TYPE: EnumProperty<VerticalSlabType> = EnumProperty.create("type", VerticalSlabType::class.java)
}
