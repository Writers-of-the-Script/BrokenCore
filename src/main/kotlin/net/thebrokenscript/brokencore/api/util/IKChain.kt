package net.thebrokenscript.brokencore.api.util

import com.github.elenterius.fabiko.core.FabrikBone3f
import com.github.elenterius.fabiko.core.FabrikChain3f
import com.github.elenterius.fabiko.core.FabrikSolver3f
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.server.level.ServerLevel
import net.thebrokenscript.brokencore.api.dsl.normalFacing
import net.thebrokenscript.brokencore.api.dsl.pushPop
import net.thebrokenscript.brokencore.api.global.toRadians
import org.joml.Vector3f
import org.joml.Vector3fc

class IKChain private constructor(val chain: FabrikChain3f) {
    val target = Vector3f(0f)
    var level: ServerLevel? = null
    val position = Vector3f(0f)
    val length: Float get() = chain.length
    val solver = FabrikSolver3f()

    private var reachableInternal = false

    fun update(reachEpsilon: Float = 0.01f) {
        val t = Vector3f(target).sub(position)

        solver.solveForTarget(chain, t)

        reachableInternal = t.distance(chain.endEffectorBone.endLocation) < reachEpsilon
    }

    fun getBoneQuaternion(index: Int) = chain.getBone(index)?.orientation

    @SideOnly(Side.CLIENT)
    fun renderDebug(
        poseStack: PoseStack, buffer: MultiBufferSource
    ) {
        poseStack.pushPop {
            forEachBone { startOrig, endOrig ->
                val start = Vector3f(startOrig)
                val end = Vector3f(endOrig)
                val buff = buffer.getBuffer(RenderType.debugLineStrip(4.0))

                buff.addVertex(poseStack.last(), start).setColor(0.0f, 1f, 1f, 1.0f)
                buff.addVertex(poseStack.last(), end).setColor(0.0f, 1f, 1f, 1.0f)
            }
        }
    }

    fun forEachBone(consumer: (start: Vector3fc, end: Vector3fc) -> Unit) {
        chain.bones.forEach {
            consumer(it.startLocation, it.endLocation)
        }
    }

    fun forEachBoneIndexed(consumer: (start: Vector3fc, end: Vector3fc, bone: FabrikBone3f, index: Int) -> Unit) {
        chain.bones.forEachIndexed { index, f ->
            consumer(f.startLocation, f.endLocation, chain.getBone(index), index)
        }
    }

    class MultiRestraintBuilder internal constructor(private var currentPos: Vector3f) {
        private val chain = FabrikChain3f.builder()
        private lateinit var builder: FabrikChain3f.ConsecutiveBoneBuilder
        private var baseAdded = false

        fun rotor(pos: Vector3f, restraintAngleDeg: Float, local: Boolean = true) {
            val normal = currentPos.normalFacing(pos)
            val distance = currentPos.distance(pos)
            val angleRadians = restraintAngleDeg.toRadians

            if (baseAdded) {
                builder.addRotorConstrainedBone(normal, distance, angleRadians, local)
            } else {
                builder = chain.addRotorConstrainedBaseBone(currentPos, normal, distance, angleRadians, false)
                baseAdded = true
            }

            currentPos = pos
        }

        fun hinge(pos: Vector3f, axis: Vector3f, refAxis: Vector3f, restraintAngleDeg: Float, local: Boolean = true) {
            val normal = currentPos.normalFacing(pos)
            val distance = currentPos.distance(pos)
            val angleRadians = restraintAngleDeg.toRadians

            if (baseAdded) {
                builder.addHingeConstrainedBone(
                    normal, distance, axis, angleRadians, angleRadians, refAxis, local
                )
            } else {
                builder = chain.addHingeConstrainedBaseBone(
                    currentPos, normal, distance, axis, angleRadians, angleRadians, refAxis, false
                )
                baseAdded = true
            }

            currentPos = pos
        }

        fun build(): IKChain {
            val chain = builder.build()

            check(chain.boneCount >= 2) { "IKChain must have more than 1 bone or 3 joints" }

            return IKChain(chain)
        }
    }

    class SingleRestraintBuilder internal constructor(val angleRadians: Float, private var currentPos: Vector3f) {
        private val chain = FabrikChain3f.builder()
        private lateinit var builder: FabrikChain3f.ConsecutiveBoneBuilder
        private var baseAdded = false

        fun rotor(init: SingleRestraintBuilder.() -> Vector3f) {
            val pos = init()
            val normal = currentPos.normalFacing(pos)
            val distance = currentPos.distance(pos)

            if (baseAdded) {
                builder.addRotorConstrainedBone(normal, distance, angleRadians, true)
            } else {
                builder = chain.addRotorConstrainedBaseBone(pos, normal, distance, angleRadians, false)
                baseAdded = true
            }

            currentPos = pos
        }

        fun build(): IKChain {
            val chain = builder.build()

            check(chain.boneCount >= 2) { "IKChain must have more than 1 bone or 3 joints" }

            return IKChain(chain)
        }
    }

    companion object {
        operator fun invoke(startPos: Vector3fc, init: MultiRestraintBuilder.() -> Unit) =
            MultiRestraintBuilder(Vector3f(startPos)).apply(init).build()

        operator fun invoke(
            angleDegrees: Float, startPos: Vector3fc, init: SingleRestraintBuilder.() -> Unit
        ) = SingleRestraintBuilder(angleDegrees.toRadians, Vector3f(startPos)).apply(init).build()
    }
}
