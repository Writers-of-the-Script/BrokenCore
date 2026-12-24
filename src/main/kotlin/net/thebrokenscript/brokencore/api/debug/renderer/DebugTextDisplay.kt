package net.thebrokenscript.brokencore.api.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.client.util.Billboarder
import net.thebrokenscript.brokencore.api.dsl.MC
import org.joml.Matrix4f

object DebugTextDisplay {

    fun render(text: String, position: Vec3, buffer: MultiBufferSource, poseStack: PoseStack, r: Float = 1f, g: Float = 1f, b: Float = 1f) {
        val col = FastColor.ARGB32.colorFromFloat(1f, r, g, b)
        val clear = FastColor.ARGB32.colorFromFloat(0f, 1f, 1f, 1f)
        val matrix = Matrix4f(poseStack.last().pose())
        matrix.translate(position.toVector3f())
        matrix.translate(0.5f,0.5f,0.5f)
        matrix.scale(0.03125f)
        matrix.rotate(Axis.ZP.rotationDegrees(180f))
        Billboarder.withCameraRotation(matrix)
        val width = MC.font.width(text) / -2f
        MC.font.drawInBatch(text, width, 0f, col, false, matrix, buffer, Font.DisplayMode.SEE_THROUGH, clear, 0, true)
    }


}