package net.thebrokenscript.brokencore.impl.debug.util

import com.mojang.datafixers.DSL
import net.minecraft.util.datafix.fixes.References

object ExtraReferences {
    val DEBUG_PROFILE: DSL.TypeReference = References.reference("debug_profile")
    val DEBUG_SCREEN_PROFILE: DSL.TypeReference = References.reference("debug_screen_profile")
}