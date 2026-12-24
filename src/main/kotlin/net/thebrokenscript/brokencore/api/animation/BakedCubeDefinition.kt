package net.thebrokenscript.brokencore.api.animation

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.builders.CubeDefinition
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.core.Direction
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi

@ExperimentalAnimationApi
class BakedCubeDefinition(private val cube: PerFaceCuboid) : CubeDefinition("",0f,0f,0f,0f,0f,0f,0f,0f, CubeDeformation(0f),false,0f,0f, setOf<Direction>()) {
    override fun bake(texWidth: Int, texHeight: Int): ModelPart.Cube {
        return cube
    }
}