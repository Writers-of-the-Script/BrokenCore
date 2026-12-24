package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateHolder
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


abstract class DebugEntryLookingAt : DebugScreenEntry {
    companion object {
        private const val RANGE = 20
    }

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val cameraEntity = Minecraft.getInstance().getCameraEntity()

        val clientOrServerLevel =
            if (DebugOptions.SHOW_SERVER_DEBUG_VALUES.enabled) serverOrClientLevel else Minecraft.getInstance().level

        if (cameraEntity != null && clientOrServerLevel != null) {
            val block = this.getHitResult(cameraEntity)
            val result = mutableListOf<String>()

            if (block.type == HitResult.Type.BLOCK) {
                val pos = (block as BlockHitResult).blockPos

                this.extractInfo(displayer, result, clientOrServerLevel, pos)
            }

            displayer.addToGroup(this.group(), result)
        }
    }

    abstract fun getHitResult(cameraEntity: Entity): HitResult
    abstract fun extractInfo(displayer: DebugScreenDisplayer, result: MutableList<String>, level: Level, pos: BlockPos)
    abstract fun group(): DebugGroup

    class BlockStateInfo : DebugEntryLookingAtState<Block, BlockState>("Targeted Block") {
        override fun getHitResult(cameraEntity: Entity): HitResult = cameraEntity.pick(RANGE.toDouble(), 0.0f, false)
        public override fun getInstance(level: Level, pos: BlockPos): BlockState = level.getBlockState(pos)
        override fun group() = DebugGroup.LOOKING_AT_BLOCK

        override fun extractInfo(
            displayer: DebugScreenDisplayer, result: MutableList<String>, level: Level, pos: BlockPos
        ) {
            val stateInstance = this.getInstance(level, pos)

            displayer.addFactToGroup(this.group(), "Coordinates") { fact ->
                fact.value(pos.x).text(", ").value(pos.y).text(", ").value(pos.z)
            }

            displayer.addFactToGroup(this.group(), "Type") { fact ->
                fact.value(stateInstance.blockHolder.registeredName)
            }

            addStateProperties(displayer, stateInstance)
        }
    }

    class BlockTagInfo : DebugEntryLookingAtTags<BlockState>() {
        override fun getHitResult(cameraEntity: Entity): HitResult = cameraEntity.pick(RANGE.toDouble(), 0.0f, false)
        public override fun getInstance(level: Level, pos: BlockPos): BlockState = level.getBlockState(pos)
        override fun group() = DebugGroup.LOOKING_AT_BLOCK

        override fun extractInfo(
            displayer: DebugScreenDisplayer, result: MutableList<String>, level: Level, pos: BlockPos
        ) {
            val inst = getInstance(level, pos)

            inst.tags.map { "#" + it.location() }.forEach(result::add)
        }
    }

    abstract class DebugEntryLookingAtState<OwnerType, StateType> protected constructor(protected val prefix: String) :
        DebugEntryLookingAt() where StateType : StateHolder<OwnerType, StateType> {
        protected abstract fun getInstance(level: Level, pos: BlockPos): StateType

        protected fun addStateProperties(displayer: DebugScreenDisplayer, stateHolder: StateHolder<*, *>) {
            stateHolder.values.forEach { entry ->
                displayer.addFactToGroup(this.group(), entry.key.name) { fact ->
                    when (entry.value) {
                        true -> {
                            fact.text(Component.literal("true").withColor(-16711936))
                        }
                        false -> {
                            fact.text(Component.literal("false").withColor(-65536))
                        }
                        else -> {
                            @Suppress(
                                "UNCHECKED_CAST", "UPPER_BOUND_VIOLATED_IN_TYPE_OPERATOR_OR_PARAMETER_BOUNDS_WARNING"
                            ) fact.value((entry.key as Property<Comparable<Any>>).getName(entry.value as Comparable<Any>))
                        }
                    }
                }
            }
        }

        companion object {
//            protected fun addStateProperties(result: MutableList<String>, stateHolder: StateHolder<*, *>) =
//                stateHolder.values.forEach { result.add(getPropertyValueString(it)) }

//            protected fun getPropertyValueString(entry: Map.Entry<Property<*>, Comparable<*>>): String {
//                var valueString = entry.value.toString()
//
//                if (entry.value == true) {
//                    valueString = ChatFormatting.GREEN.toString() + valueString
//                } else if (entry.value == false) {
//                    valueString = ChatFormatting.RED.toString() + valueString
//                }
//
//                return entry.key.name + ": " + valueString
//            }
        }
    }

    abstract class DebugEntryLookingAtTags<T> : DebugEntryLookingAt() {
        protected abstract fun getInstance(level: Level, pos: BlockPos): T
    }

    class FluidStateInfo : DebugEntryLookingAtState<Fluid, FluidState>("Targeted Fluid") {
        override fun getHitResult(cameraEntity: Entity): HitResult = cameraEntity.pick(RANGE.toDouble(), 0.0f, true)
        public override fun getInstance(level: Level, pos: BlockPos): FluidState = level.getFluidState(pos)
        override fun group() = DebugGroup.LOOKING_AT_FLUID

        override fun extractInfo(
            displayer: DebugScreenDisplayer, result: MutableList<String>, level: Level, pos: BlockPos
        ) {
            val stateInstance = getInstance(level, pos)

            displayer.addFactToGroup(this.group(), "Coordinates") { fact ->
                fact.value(pos.x).text(", ").value(pos.y).text(", ").value(pos.z)
            }

            displayer.addFactToGroup(this.group(), "Type") { fact ->
                fact.value(stateInstance.holder().registeredName)
            }

            addStateProperties(displayer, stateInstance)
        }
    }

    class FluidTagInfo : DebugEntryLookingAtTags<FluidState>() {
        override fun getHitResult(cameraEntity: Entity): HitResult = cameraEntity.pick(RANGE.toDouble(), 0.0f, true)
        public override fun getInstance(level: Level, pos: BlockPos): FluidState = level.getFluidState(pos)
        override fun group() = DebugGroup.LOOKING_AT_FLUID

        override fun extractInfo(
            displayer: DebugScreenDisplayer, result: MutableList<String>, level: Level, pos: BlockPos
        ) {
            val inst = getInstance(level, pos)

            inst.tags.map { "#" + it.location() }.forEach(result::add)
        }
    }
}