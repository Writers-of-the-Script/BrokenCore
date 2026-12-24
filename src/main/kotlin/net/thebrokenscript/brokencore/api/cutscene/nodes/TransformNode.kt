package net.thebrokenscript.brokencore.api.cutscene.nodes

import com.mojang.math.Axis
import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.network.chat.Component
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.nodes.TransformNodeEditor
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.client.event.RenderStage
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.miximpl.overrides
import net.thebrokenscript.brokencore.api.dsl.miximpl.updateOverrides
import net.thebrokenscript.brokencore.api.dsl.pushPop
import net.thebrokenscript.brokencore.api.dsl.translate
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.math.Rotation
import net.thebrokenscript.brokencore.api.util.math.Transform
import net.thebrokenscript.brokencore.api.util.math.lerpf
import org.joml.Vector3f

class TransformNode(var transform: Transform = Transform()) : CutsceneNode() {
    override val type: CutsceneNodeType<*> = Type

    override fun copy() = TransformNode(transform.copy())

    @SideOnly(Side.CLIENT)
    override fun createUI() = TransformNodeEditor(this)

    @SideOnly(Side.CLIENT)
    override fun liveUpdate() {
    }

    @SideOnly(Side.CLIENT)
    override fun render(event: RenderEvents.LevelStageData) {
    }

    @SideOnly(Side.CLIENT)
    override fun renderPreview(event: RenderEvents.LevelStageData) {
        if (event.stage != RenderStage.AFTER_SOLID_BLOCKS) return

        val off = event.camera.position.reverse()

        event.poseStack.pushPop {
            event.poseStack.translate(off)
            event.poseStack.translate(Vec3(transform.position))
            event.poseStack.mulPose(Axis.XP.rotationDegrees(transform.rotation.pitch))
            event.poseStack.mulPose(Axis.YP.rotationDegrees(transform.rotation.yaw))

            DebugRenderer.renderFilledBox(
                event.poseStack, event.bufs.bufferSource(), AABB.unitCubeFromLowerCorner(Vec3.ZERO), 0f, 0f, 1f, .5f
            )
        }
    }

    @SideOnly(Side.CLIENT)
    override fun setup() {
        MC.gameRenderer.mainCamera.overrides.active = true
    }

    @SideOnly(Side.CLIENT)
    override fun cleanup() {
        MC.gameRenderer.mainCamera.overrides.active = false
    }

    @SideOnly(Side.CLIENT)
    override fun applyEffects() {
        MC.gameRenderer.mainCamera.overrides.transform = transform
        MC.gameRenderer.mainCamera.updateOverrides()
    }

    object Type : CutsceneNodeType<TransformNode>(BCApi.id("transform")) {
        override val endec: Endec<TransformNode> = StructEndecBuilder.of(
            Transform.ENDEC.fieldOf("transform", TransformNode::transform), ::TransformNode
        )

        override val name: Component get() = "Transform".c

        override fun create() = TransformNode()

        override fun interpolate(delta: Float, a: TransformNode, b: TransformNode): TransformNode {
            val pos = a.transform.position.lerp(b.transform.position, delta, Vector3f())
            val pitch = lerpf(delta, a.transform.rotation.pitch, b.transform.rotation.pitch)
            val yaw = lerpf(delta, a.transform.rotation.yaw, b.transform.rotation.yaw)
            val rot = Rotation(pitch, yaw)

            return TransformNode(Transform(pos, rot))
        }
    }
}
