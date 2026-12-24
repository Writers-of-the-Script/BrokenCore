package net.thebrokenscript.brokencore.api.client.shader

import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.resources.ResourceLocation

data class ShaderInfo(val name: ResourceLocation, val vertexFormat: VertexFormat, val allowIris: Boolean = false)
