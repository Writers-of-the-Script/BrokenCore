package net.thebrokenscript.brokencore.api.util.serde

import kotlinx.serialization.Serializable
import net.minecraft.resources.ResourceLocation

typealias SerResourceLocation = @Serializable(ResourceLocationSerializer::class) ResourceLocation
