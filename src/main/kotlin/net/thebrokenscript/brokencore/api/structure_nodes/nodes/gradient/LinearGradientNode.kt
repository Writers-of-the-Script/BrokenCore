package net.thebrokenscript.brokencore.api.structure_nodes.nodes.gradient

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.putVec3
import net.thebrokenscript.brokencore.api.dsl.putVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractGradientNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes
import org.joml.Quaterniond
import org.joml.Vector3d

@UnfinishedApi
class LinearGradientNode(nodePos: BlockPos) : AbstractGradientNode(nodePos) {
    var x by slot(nodePos.x)
    var y by slot(nodePos.y)
    var z by slot(nodePos.z)
    var xR by slot(0.0)
    var yR by slot(0.0)
    var zR by slot(0.0)
    var length by slot(1.0)
    private var quaternion: Quaterniond? = null

    override val type = BCStructureNodeTypes.LINEAR_GRADIENT.key
    override fun toNBT() = CompoundTag().apply {
        putVec3i("pos", x, y, z)
        putVec3("angle", xR, yR, zR)
        putDouble("length", length)
        putDouble("min", minVal)
        putDouble("max", maxVal)
    }

    override fun canLinkFrom(node: AbstractStructureNode) = isGradient

    override fun sample(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Double {
        if (quaternion == null || changed) {
            quaternion = Quaterniond().lookAlong(
                Vector3d(xR, yR, zR).normalize(),
                Vector3d(0.0, 1.0, 0.0)
            )
        }
        val vec = Vector3d(
            pos.x.toDouble(),
            pos.y.toDouble(),
            pos.z.toDouble()
        ).rotate(quaternion)
        return ((vec.y - pos.y.toDouble()) / length * range) + minVal

    }
}