package net.thebrokenscript.brokencore.api.render.geo

import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.MeshData
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation

interface BakeableQuadGeo {
    fun render() {}
    fun collectQuads(dest: ArrayList<TexturedBakedQuad>, texture: ResourceLocation) {}
    fun collectQuads(dest: ArrayList<TexturedBakedQuad>, direction: Direction) {}

}
