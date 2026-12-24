package net.thebrokenscript.brokencore.fabric

import com.bawnorton.mixinsquared.api.MixinCanceller

// TODO: remove once fixed upstream from owo!!

class OwoMixinCanceller : MixinCanceller {
    override fun shouldCancel(
        targetClassNames: List<String?>,
        mixinClassName: String
    ): Boolean {
        return mixinClassName == "io.wispforest.owo.mixin.ext.ItemStackMixin"
            && targetClassNames.contains("net.minecraft.world.item.ItemStack")
    }
}