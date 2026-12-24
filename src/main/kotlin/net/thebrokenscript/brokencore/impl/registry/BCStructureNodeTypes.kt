package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.nbt.Tag
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.getBlockState
import net.thebrokenscript.brokencore.api.dsl.getVec3
import net.thebrokenscript.brokencore.api.dsl.getVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.RootStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.blockstate.RandomBlockStateNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.blockstate.SimpleBlockStateNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.condition.RandomChanceNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.distortion.JumbleNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.distortion.SmearNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.gradient.LinearGradientNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.CosineNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.DistanceNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.DivideNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.MinusNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.ModulusNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.NumberNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.PlusNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.SineNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.TangentNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.math.TimesNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape.BoxNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape.EllipsoidNode
import net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape.LineNode
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
@UnfinishedApi
object BCStructureNodeTypes {
    @JvmField val ROOT = BCReg.structureNodeType("root") { nodePos, _, _ ->
        RootStructureNode(nodePos)
    }
    //region Block State Nodes
    @JvmField val SIMPLE_STATE = BCReg.structureNodeType("simple_state") { nodePos, data, level ->
        SimpleBlockStateNode(nodePos).apply { state = data.getBlockState("state", level) }
    }

    @JvmField val RANDOM_STATE = BCReg.structureNodeType("random_state") { nodePos, data, level ->
        RandomBlockStateNode(nodePos).apply { states = buildList {
            data.getList("state", Tag.TAG_COMPOUND.toInt()).forEach {
                add(NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK), it as CompoundTag))
            }
        }}
    }
    //endregion
    //region Gradient Nodes
    @JvmField val LINEAR_GRADIENT = BCReg.structureNodeType("linear_gradient") { nodePos, data, _ ->
        LinearGradientNode(nodePos).apply {
            val pos = data.getVec3i("pos")
            val angle = data.getVec3("angle")
            xR = angle.x
            yR = angle.y
            zR = angle.z
            x = pos.x
            y = pos.y
            z = pos.z
        }
    }
    //endregion
    //region Distortion Nodes
    @JvmField val JUMBLE = BCReg.structureNodeType("jumble") { nodePos, data, _ ->
        JumbleNode(nodePos).apply {
            val range = data.getVec3i("range")
            xRange = range.x
            yRange = range.y
            zRange = range.z
            chance = data.getDouble("chance")
        }
    }
    @JvmField val SMEAR = BCReg.structureNodeType("smear") { nodePos, data, _ ->
        SmearNode(nodePos).apply {
            val angle = data.getVec3("angle")
            xR = angle.x
            yR = angle.y
            zR = angle.z
            mi = data.getDouble("min")
            mx = data.getDouble("max")
            chance = data.getDouble("chance")
        }
    }
    //endregion

    //region Condition Nodes
    @JvmField val RANDOM_CHANCE = BCReg.structureNodeType("random_chance") { nodePos, data, _ ->
        RandomChanceNode(nodePos).apply { chance = data.getDouble("state") }
    }
    //region Shape Nodes
    @JvmField val ELLIPSOID = BCReg.structureNodeType("ellipsoid") { nodePos, data, level ->
        EllipsoidNode(nodePos).apply {
            val scale = data.getVec3("scale")
            loadBaseVars(data, level)
            xScale = scale.x
            yScale = scale.y
            zScale = scale.z
        }
    }
    @JvmField val BOX = BCReg.structureNodeType("box") { nodePos, data, level ->
        BoxNode(nodePos).apply {
            val size = data.getVec3i("size")
            loadBaseVars(data, level)
            xSize = size.x
            ySize = size.y
            zSize = size.z
        }
    }
    @JvmField val LINE = BCReg.structureNodeType("line") { nodePos, data, level ->
        LineNode(nodePos).apply {
            val a = data.getVec3i("a")
            val b = data.getVec3i("b")
            val d = data.getDouble("dist")
            loadBaseVars(data, level)
            xA = a.x
            yA = a.y
            zA = a.z
            xB = b.x
            yB = b.y
            zB = b.z
            dist = d
        }
    }
    //endregion
    //region Math Nodes
    @JvmField val PLUS = BCReg.structureNodeType("plus") { nodePos, data, _ ->
        PlusNode(nodePos).apply {
            a = data.getDouble("a")
            b = data.getDouble("b")
        }
    }
    @JvmField val MINUS = BCReg.structureNodeType("minus") { nodePos, data, _ ->
        MinusNode(nodePos).apply {
            a = data.getDouble("a")
            b = data.getDouble("b")
        }
    }
    @JvmField val TIMES = BCReg.structureNodeType("times") { nodePos, data, _ ->
        TimesNode(nodePos).apply {
            a = data.getDouble("a")
            b = data.getDouble("b")
        }
    }
    @JvmField val DIVIDE = BCReg.structureNodeType("divide") { nodePos, data, _ ->
        DivideNode(nodePos).apply {
            a = data.getDouble("a")
            b = data.getDouble("b")
        }
    }
    @JvmField val MODULUS = BCReg.structureNodeType("modulus") { nodePos, data, _ ->
        ModulusNode(nodePos).apply {
            a = data.getDouble("a")
            b = data.getDouble("b")
        }
    }
    @JvmField val NUMBER = BCReg.structureNodeType("number") { nodePos, data, _ ->
        NumberNode(nodePos).apply {
            value = data.getDouble("val")
        }
    }
    @JvmField val SINE = BCReg.structureNodeType("sin") { nodePos, data, _ ->
        SineNode(nodePos).apply {
            x = data.getDouble("x")
        }
    }
    @JvmField val COSINE = BCReg.structureNodeType("cos") { nodePos, data, _ ->
        CosineNode(nodePos).apply {
            x = data.getDouble("x")
        }
    }
    @JvmField val TANGENT = BCReg.structureNodeType("tan") { nodePos, data, _ ->
        TangentNode(nodePos).apply {
            x = data.getDouble("x")
        }
    }


    @JvmField val DISTANCE = BCReg.structureNodeType("distance") { nodePos, data, _ ->
        DistanceNode(nodePos).apply {
            a = data.getVec3i("a")
            b = data.getVec3i("b")
        }
    }
    //enderegion


}