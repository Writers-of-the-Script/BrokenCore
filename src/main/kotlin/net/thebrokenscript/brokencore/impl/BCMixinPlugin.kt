package net.thebrokenscript.brokencore.impl

import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.SoundCategoryRegistry
import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo

class BCMixinPlugin : IMixinConfigPlugin {
    override fun onLoad(mixinPackage: String) {
        SoundCategoryRegistry.initAll()
    }
    override fun getRefMapperConfig(): String? = null

    private val hasIMMPTL by lazy {
        PlatformUtil.isModLoadedEarly("imm_ptl_core") ||
            PlatformUtil.isModLoadedEarly("immersive_portals") ||
            PlatformUtil.isModLoadedEarly("immersive_portals_core")
    }

    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String): Boolean {
        if (mixinClassName.contains("compat.distanthorizons")) {
            return PlatformUtil.isModLoadedEarly("distanthorizons")
        }

        if (mixinClassName.contains("compat.sodium")) {
            return PlatformUtil.isModLoadedEarly("sodium")
        }

        if (mixinClassName.contains("compat.iris")) {
            return PlatformUtil.isModLoadedEarly("iris")
        }

        if (mixinClassName.contains("compat.sable.sodium.sV6")) {
            return PlatformUtil.isModLoadedEarly("sable") && PlatformUtil.isModLoadedEarly("sodium")
                && PlatformUtil.isModVersionAtMost("sable", "1.2.2")
                && PlatformUtil.isModVersionAtMost("sodium", "0.6.13")
        }

        if (mixinClassName.contains("compat.sable")) {
            return PlatformUtil.isModLoadedEarly("sable")
        }

        if (mixinClassName.contains("compat.simulated")) {
            return PlatformUtil.isModLoadedEarly("simulated")
        }

        if (mixinClassName.contains("compat.veil")) {
            return PlatformUtil.isModLoadedEarly("veil")
        }

        if (mixinClassName.contains("compat.vivecraft")) {
            return PlatformUtil.isModLoadedEarly("vivecraft")
        }

        if (mixinClassName.contains("RenderTypeMixin")) {
            return !PlatformUtil.isModLoadedEarly("veil")
        }

        if (mixinClassName.contains("compat.cameraOverhaul")) {
            return PlatformUtil.isModLoadedEarly("cameraoverhaul")
        }

        if (mixinClassName.contains("compat.immptl")) {
            return hasIMMPTL
        }

        if (mixinClassName.endsWith("devtool.TrackedEntityVanillaMixin")) {
            return !hasIMMPTL
        }

        return true
    }

    override fun acceptTargets(myTargets: Set<String>, otherTargets: Set<String>) {}
    override fun getMixins(): List<String>? = null

    override fun preApply(
        targetClassName: String, targetClass: ClassNode, mixinClassName: String, mixinInfo: IMixinInfo
    ) {
    }

    override fun postApply(
        targetClassName: String, targetClass: ClassNode, mixinClassName: String, mixinInfo: IMixinInfo
    ) {
    }
}
