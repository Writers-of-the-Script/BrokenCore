package net.thebrokenscript.brokencore.api.util.system

import net.minecraft.resources.ResourceLocation

fun ResourceLocation.join(with: String) = "$namespace$with$path"
fun ResourceLocation.assetPath(category: String, ext: String = "") = "assets/$namespace/$category/$path$ext"
fun ResourceLocation.modelPath() = assetPath("models", ".json")
