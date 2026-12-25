/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.gson.*
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Direction
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.*
import net.thebrokenscript.brokencore.impl.block.VerticalSlabBlock
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.jetbrains.annotations.VisibleForTesting
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer
import java.util.function.Function

/**
 * Data provider for blockstate files. Extends [BlockModelProvider] so that
 * blockstates and their referenced models can be provided in tandem.
 */
@Suppress("unused")
abstract class BlockStateProvider(
    private val output: PackOutput, private val id: ResourceLocation, exFileHelper: ExistingFileHelper
) : DataProvider {
    @VisibleForTesting
    protected val registeredBlocks: MutableMap<Block, IGeneratedBlockState> = LinkedHashMap()

    private val blockModels: BlockModelProvider = object : BlockModelProvider(
        output, id, exFileHelper
    ) {
        override fun run(cache: CachedOutput): CompletableFuture<*> = CompletableFuture.allOf()

        override fun registerModels() {
        }
    }

    private val itemModels: ItemModelProvider = object : ItemModelProvider(
        output, id, this@BlockStateProvider.blockModels.existingFileHelper
    ) {
        override fun registerModels() {
        }

        override fun run(cache: CachedOutput): CompletableFuture<*> = CompletableFuture.allOf()
    }

    override fun run(cache: CachedOutput): CompletableFuture<*> {
        models().clear()
        itemModels().clear()
        registeredBlocks.clear()
        registerStatesAndModels()
        val futures = arrayOfNulls<CompletableFuture<*>>(2 + this.registeredBlocks.size)
        var i = 0
        futures[i++] = models().generateAll(cache)
        futures[i++] = itemModels().generateAll(cache)
        for (entry in registeredBlocks.entries) {
            futures[i++] = saveBlockState(cache, entry.value.toJson(), entry.key)
        }
        return CompletableFuture.allOf(*futures)
    }

    abstract fun registerStatesAndModels()

    fun getVariantBuilder(b: Block): VariantBlockStateBuilder {
        if (registeredBlocks.containsKey(b)) {
            val old = registeredBlocks[b]
            Preconditions.checkState(old is VariantBlockStateBuilder)
            return old as VariantBlockStateBuilder
        } else {
            val ret = VariantBlockStateBuilder(b)
            registeredBlocks[b] = ret
            return ret
        }
    }

    fun getMultipartBuilder(b: Block): MultiPartBlockStateBuilder {
        if (registeredBlocks.containsKey(b)) {
            val old = registeredBlocks[b]
            Preconditions.checkState(old is MultiPartBlockStateBuilder)
            return old as MultiPartBlockStateBuilder
        } else {
            val ret = MultiPartBlockStateBuilder(b)
            registeredBlocks[b] = ret
            return ret
        }
    }

    fun models(): BlockModelProvider = blockModels
    fun itemModels(): ItemModelProvider = itemModels
    fun modLoc(name: String): ResourceLocation = id.withPath(name)
    fun mcLoc(name: String): ResourceLocation = ResourceLocation.parse(name)

    fun key(block: Block): ResourceLocation = BuiltInRegistries.BLOCK.getKey(block)
    fun name(block: Block): String = key(block).path

    fun blockTexture(block: Block): ResourceLocation = ResourceLocation.fromNamespaceAndPath(
        key(block).namespace, ModelProvider.BLOCK_FOLDER + "/" + key(block).path
    )

    fun blockTexture(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(
        id.namespace, ModelProvider.BLOCK_FOLDER + "/" + name
    )

    private fun extend(rl: ResourceLocation, suffix: String): ResourceLocation =
        ResourceLocation.fromNamespaceAndPath(rl.namespace, rl.path + suffix)

    fun cubeAll(block: Block): ModelFile = models().cubeAll(name(block), blockTexture(block))
    fun cubeAllWithRenderType(block: Block): ModelFile = models().cubeAll(name(block), blockTexture(block))

    fun simpleBlock(block: Block, expander: Function<ModelFile, Array<ConfiguredModel>>) {
        simpleBlock(block, *expander.apply(cubeAll(block)))
    }

    @JvmOverloads
    fun simpleBlock(block: Block, model: ModelFile = cubeAll(block)) {
        simpleBlock(block, ConfiguredModel(model))
    }

    fun simpleBlockWithRenderType(block: Block, renderType: String) {
        simpleBlock(block, models().cubeAll(name(block), blockTexture(block)).renderType(renderType))
    }

    fun simpleBlockItem(block: Block, model: ModelFile) {
        itemModels().getBuilder(key(block).path).parent(model)
    }

    fun simpleBlockWithItem(block: Block, model: ModelFile) {
        simpleBlock(block, model)
        simpleBlockItem(block, model)
    }

    fun simpleBlock(block: Block, vararg models: ConfiguredModel) {
        getVariantBuilder(block).partialState().setModels(*models)
    }

    fun logBlock(block: RotatedPillarBlock) {
        axisBlock(block, blockTexture(block), extend(blockTexture(block), "_top"))
    }

    @JvmOverloads
    fun axisBlock(block: RotatedPillarBlock, baseName: ResourceLocation = blockTexture(block)) {
        axisBlock(block, extend(baseName, "_side"), extend(baseName, "_end"))
    }

    fun axisBlock(block: RotatedPillarBlock, side: ResourceLocation, end: ResourceLocation) {
        axisBlock(
            block,
            models().cubeColumn(name(block), side, end),
            models().cubeColumnHorizontal(name(block) + "_horizontal", side, end)
        )
    }

    fun axisBlockWithRenderType(block: RotatedPillarBlock, renderType: String) {
        axisBlockWithRenderType(block, blockTexture(block), renderType)
    }

    fun logBlockWithRenderType(block: RotatedPillarBlock, renderType: String) {
        axisBlockWithRenderType(block, blockTexture(block), extend(blockTexture(block), "_top"), renderType)
    }

    fun axisBlockWithRenderType(block: RotatedPillarBlock, baseName: ResourceLocation, renderType: String) {
        axisBlockWithRenderType(block, extend(baseName, "_side"), extend(baseName, "_end"), renderType)
    }

    fun axisBlockWithRenderType(
        block: RotatedPillarBlock, side: ResourceLocation, end: ResourceLocation, renderType: String
    ) {
        axisBlock(
            block,
            models().cubeColumn(name(block), side, end).renderType(renderType),
            models().cubeColumnHorizontal(name(block) + "_horizontal", side, end).renderType(renderType)
        )
    }

    fun axisBlockWithRenderType(block: RotatedPillarBlock, renderType: ResourceLocation) {
        axisBlockWithRenderType(block, blockTexture(block), renderType)
    }

    fun logBlockWithRenderType(block: RotatedPillarBlock, renderType: ResourceLocation) {
        axisBlockWithRenderType(block, blockTexture(block), extend(blockTexture(block), "_top"), renderType)
    }

    fun axisBlockWithRenderType(
        block: RotatedPillarBlock, baseName: ResourceLocation, renderType: ResourceLocation
    ) {
        axisBlockWithRenderType(block, extend(baseName, "_side"), extend(baseName, "_end"), renderType)
    }

    fun axisBlockWithRenderType(
        block: RotatedPillarBlock, side: ResourceLocation, end: ResourceLocation, renderType: ResourceLocation
    ) {
        axisBlock(
            block,
            models().cubeColumn(name(block), side, end).renderType(renderType),
            models().cubeColumnHorizontal(name(block) + "_horizontal", side, end).renderType(renderType)
        )
    }

    fun axisBlock(block: RotatedPillarBlock, vertical: ModelFile, horizontal: ModelFile) {
        getVariantBuilder(block)
            .partialState()
            .with(RotatedPillarBlock.AXIS, Direction.Axis.Y)
            .modelForState()
            .modelFile(vertical)
            .addModel()
            .partialState()
            .with(RotatedPillarBlock.AXIS, Direction.Axis.Z)
            .modelForState()
            .modelFile(horizontal)
            .rotationX(90)
            .addModel()
            .partialState()
            .with(RotatedPillarBlock.AXIS, Direction.Axis.X)
            .modelForState()
            .modelFile(horizontal)
            .rotationX(90)
            .rotationY(90)
            .addModel()
    }

    fun horizontalBlock(block: Block, side: ResourceLocation, front: ResourceLocation, top: ResourceLocation) {
        horizontalBlock(block, models().orientable(name(block), side, front, top))
    }

    @JvmOverloads
    fun horizontalBlock(block: Block, model: ModelFile, angleOffset: Int = DEFAULT_ANGLE_OFFSET) {
        horizontalBlock(block, { model }, angleOffset)
    }

    @JvmOverloads
    fun horizontalBlock(
        block: Block, modelFunc: Function<BlockState, ModelFile>, angleOffset: Int = DEFAULT_ANGLE_OFFSET
    ) {
        getVariantBuilder(block).forAllStates { state: BlockState ->
            ConfiguredModel.builder().modelFile(modelFunc.apply(state)).rotationY(
                (state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot().toInt() + angleOffset) % 360
            ).build()
        }
    }

    @JvmOverloads
    fun horizontalFaceBlock(block: Block, model: ModelFile, angleOffset: Int = DEFAULT_ANGLE_OFFSET) {
        horizontalFaceBlock(block, { model }, angleOffset)
    }

    @JvmOverloads
    fun horizontalFaceBlock(
        block: Block, modelFunc: Function<BlockState, ModelFile>, angleOffset: Int = DEFAULT_ANGLE_OFFSET
    ) {
        getVariantBuilder(block).forAllStates {
            ConfiguredModel
                .builder()
                .modelFile(modelFunc.apply(it))
                .rotationX(it.getValue(BlockStateProperties.ATTACH_FACE).ordinal * 90)
                .rotationY(
                    ((it
                        .getValue(BlockStateProperties.HORIZONTAL_FACING)
                        .toYRot()
                        .toInt() + angleOffset) + (if (it.getValue(BlockStateProperties.ATTACH_FACE) == AttachFace.CEILING) 180 else 0)) % 360
                )
                .build()
        }
    }

    @JvmOverloads
    fun directionalBlock(block: Block, model: ModelFile, angleOffset: Int = DEFAULT_ANGLE_OFFSET) {
        directionalBlock(block, { model }, angleOffset)
    }

    @JvmOverloads
    fun directionalBlock(
        block: Block, modelFunc: Function<BlockState, ModelFile>, angleOffset: Int = DEFAULT_ANGLE_OFFSET
    ) {
        getVariantBuilder(block).forAllStates { state: BlockState ->
            val dir = state.getValue(BlockStateProperties.FACING)
            ConfiguredModel
                .builder()
                .modelFile(modelFunc.apply(state))
                .rotationX(if (dir == Direction.DOWN) 180 else if (dir.axis.isHorizontal) 90 else 0)
                .rotationY(if (dir.axis.isVertical) 0 else ((dir.toYRot().toInt()) + angleOffset) % 360)
                .build()
        }
    }

    fun stairsBlock(block: StairBlock, texture: ResourceLocation) {
        stairsBlock(block, texture, texture, texture)
    }

    fun stairsBlock(block: StairBlock, name: String, texture: ResourceLocation) {
        stairsBlock(block, name, texture, texture, texture)
    }

    fun stairsBlock(block: StairBlock, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation) {
        stairsBlockInternal(block, key(block).toString(), side, bottom, top)
    }

    fun stairsBlock(
        block: StairBlock, name: String, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ) {
        stairsBlockInternal(block, name + "_stairs", side, bottom, top)
    }

    fun stairsBlockWithRenderType(block: StairBlock, texture: ResourceLocation, renderType: String) {
        stairsBlockWithRenderType(block, texture, texture, texture, renderType)
    }

    fun stairsBlockWithRenderType(block: StairBlock, name: String, texture: ResourceLocation, renderType: String) {
        stairsBlockWithRenderType(block, name, texture, texture, texture, renderType)
    }

    fun stairsBlockWithRenderType(
        block: StairBlock, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation, renderType: String
    ) {
        stairsBlockInternalWithRenderType(
            block, key(block).toString(), side, bottom, top, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun stairsBlockWithRenderType(
        block: StairBlock,
        name: String,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation,
        renderType: String
    ) {
        stairsBlockInternalWithRenderType(
            block, name + "_stairs", side, bottom, top, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun stairsBlockWithRenderType(block: StairBlock, texture: ResourceLocation, renderType: ResourceLocation) {
        stairsBlockWithRenderType(block, texture, texture, texture, renderType)
    }

    fun stairsBlockWithRenderType(
        block: StairBlock, name: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        stairsBlockWithRenderType(block, name, texture, texture, texture, renderType)
    }

    fun stairsBlockWithRenderType(
        block: StairBlock,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation,
        renderType: ResourceLocation
    ) {
        stairsBlockInternalWithRenderType(block, key(block).toString(), side, bottom, top, renderType)
    }

    fun stairsBlockWithRenderType(
        block: StairBlock,
        name: String,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation,
        renderType: ResourceLocation
    ) {
        stairsBlockInternalWithRenderType(block, name + "_stairs", side, bottom, top, renderType)
    }

    private fun stairsBlockInternal(
        block: StairBlock, baseName: String, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ) {
        val stairs: ModelFile = models().stairs(baseName, side, bottom, top)
        val stairsInner: ModelFile = models().stairsInner(baseName + "_inner", side, bottom, top)
        val stairsOuter: ModelFile = models().stairsOuter(baseName + "_outer", side, bottom, top)
        stairsBlock(block, stairs, stairsInner, stairsOuter)
    }

    private fun stairsBlockInternalWithRenderType(
        block: StairBlock,
        baseName: String,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation,
        renderType: ResourceLocation
    ) {
        val stairs: ModelFile = models().stairs(baseName, side, bottom, top).renderType(renderType)
        val stairsInner: ModelFile = models().stairsInner(baseName + "_inner", side, bottom, top).renderType(renderType)
        val stairsOuter: ModelFile = models().stairsOuter(baseName + "_outer", side, bottom, top).renderType(renderType)
        stairsBlock(block, stairs, stairsInner, stairsOuter)
    }

    fun stairsBlock(block: StairBlock, stairs: ModelFile, stairsInner: ModelFile, stairsOuter: ModelFile) {
        getVariantBuilder(block).forAllStatesExcept(
            {
                val facing = it.getValue(StairBlock.FACING)
                val half = it.getValue(StairBlock.HALF)
                val shape = it.getValue(StairBlock.SHAPE)
                var yRot =
                    facing.clockWise.toYRot().toInt() // Stairs model is rotated 90 degrees clockwise for some reason
                if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                    yRot += 270 // Left facing stairs are rotated 90 degrees clockwise
                }
                if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                    yRot += 90 // Top stairs are rotated 90 degrees clockwise
                }
                yRot %= 360
                val uvlock = yRot != 0 || half == Half.TOP // Don't set uvlock for states that have no rotation
                ConfiguredModel
                    .builder()
                    .modelFile(if (shape == StairsShape.STRAIGHT) stairs else if (shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT) stairsInner else stairsOuter)
                    .rotationX(if (half == Half.BOTTOM) 0 else 180)
                    .rotationY(yRot)
                    .uvLock(uvlock)
                    .build()
            }, StairBlock.WATERLOGGED
        )
    }

    fun slabBlock(block: SlabBlock, texture: ResourceLocation) {
        slabBlock(block, texture, texture, texture, texture)
    }

    fun slabBlock(
        block: SlabBlock,
        doubleTexture: ResourceLocation,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation
    ) {
        slabBlock(
            block,
            models().slab(name(block), side, bottom, top),
            models().slabTop(name(block) + "_top", side, bottom, top),
            models().cubeAll(name(block) + "_double", doubleTexture)
        )
    }

    fun slabBlock(block: SlabBlock, bottom: ModelFile, top: ModelFile, double: ModelFile) {
        getVariantBuilder(block)
            .partialState()
            .with(SlabBlock.TYPE, SlabType.BOTTOM)
            .addModels(ConfiguredModel(bottom))
            .partialState()
            .with(SlabBlock.TYPE, SlabType.TOP)
            .addModels(ConfiguredModel(top))
            .partialState()
            .with(SlabBlock.TYPE, SlabType.DOUBLE)
            .addModels(ConfiguredModel(double))
    }

    fun verticalSlabBlock(block: VerticalSlabBlock, texture: ResourceLocation) =
        verticalSlabBlock(block, texture, texture, texture, texture)

    fun verticalSlabBlock(
        block: VerticalSlabBlock,
        doubleTexture: ResourceLocation,
        side: ResourceLocation,
        front: ResourceLocation,
        back: ResourceLocation
    ) = verticalSlabBlock(
        block,
        models().verticalSlab(name(block), side, front, back),
        models().cubeAll(name(block) + "_double", doubleTexture)
    )

    fun verticalSlabBlock(block: VerticalSlabBlock, slab: ModelFile, double: ModelFile) {
        getVariantBuilder(block).forAllStatesExcept({ state ->
            val direction = state.getValue(VerticalSlabBlock.TYPE).direction
                ?: return@forAllStatesExcept arrayOf(ConfiguredModel(double))

            arrayOf(
                ConfiguredModel(slab, 0, (direction.toYRot().toInt() + 270) % 360, true)
            )
        }, VerticalSlabBlock.WATERLOGGED)
    }

    fun buttonBlock(block: ButtonBlock, texture: ResourceLocation) {
        val button: ModelFile = models().button(name(block), texture)
        val buttonPressed: ModelFile = models().buttonPressed(name(block) + "_pressed", texture)

        buttonBlock(block, button, buttonPressed)
    }

    fun buttonBlock(block: ButtonBlock, button: ModelFile, buttonPressed: ModelFile) {
        getVariantBuilder(block).forAllStates { state: BlockState ->
            val facing = state.getValue(ButtonBlock.FACING)
            val face = state.getValue(ButtonBlock.FACE)
            val powered = state.getValue(ButtonBlock.POWERED)
            ConfiguredModel
                .builder()
                .modelFile(if (powered) buttonPressed else button)
                .rotationX(if (face == AttachFace.FLOOR) 0 else (if (face == AttachFace.WALL) 90 else 180))
                .rotationY((if (face == AttachFace.CEILING) facing else facing.opposite).toYRot().toInt())
                .uvLock(face == AttachFace.WALL)
                .build()
        }
    }

    fun pressurePlateBlock(block: PressurePlateBlock, texture: ResourceLocation) {
        val pressurePlate: ModelFile = models().pressurePlate(name(block), texture)
        val pressurePlateDown: ModelFile = models().pressurePlateDown(name(block) + "_down", texture)
        pressurePlateBlock(block, pressurePlate, pressurePlateDown)
    }

    fun pressurePlateBlock(block: PressurePlateBlock, pressurePlate: ModelFile, pressurePlateDown: ModelFile) {
        getVariantBuilder(block)
            .partialState()
            .with(PressurePlateBlock.POWERED, true)
            .addModels(ConfiguredModel(pressurePlateDown))
            .partialState()
            .with(PressurePlateBlock.POWERED, false)
            .addModels(ConfiguredModel(pressurePlate))
    }

    fun signBlock(signBlock: StandingSignBlock, wallSignBlock: WallSignBlock, texture: ResourceLocation) {
        val sign: ModelFile = models().sign(name(signBlock), texture)
        signBlock(signBlock, wallSignBlock, sign)
    }

    fun signBlock(signBlock: StandingSignBlock, wallSignBlock: WallSignBlock, sign: ModelFile) {
        simpleBlock(signBlock, sign)
        simpleBlock(wallSignBlock, sign)
    }

    fun hangingSignBlock(
        hangingSignBlock: CeilingHangingSignBlock, wallHangingSignBlock: WallHangingSignBlock, texture: ResourceLocation
    ) {
        val hangingSign: ModelFile = models().sign(name(hangingSignBlock), texture)
        hangingSignBlock(hangingSignBlock, wallHangingSignBlock, hangingSign)
    }

    fun hangingSignBlock(
        hangingSignBlock: CeilingHangingSignBlock, wallHangingSignBlock: WallHangingSignBlock, hangingSign: ModelFile
    ) {
        simpleBlock(hangingSignBlock, hangingSign)
        simpleBlock(wallHangingSignBlock, hangingSign)
    }

    fun fourWayBlock(block: CrossCollisionBlock, post: ModelFile, side: ModelFile) {
        val builder = getMultipartBuilder(block).part().modelFile(post).addModel().end()
        fourWayMultipart(builder, side)
    }

    fun fourWayMultipart(builder: MultiPartBlockStateBuilder, side: ModelFile) {
        PipeBlock.PROPERTY_BY_DIRECTION.entries.forEach(Consumer { e: MutableMap.MutableEntry<Direction, BooleanProperty> ->
            val dir = e.key
            if (dir.axis.isHorizontal) {
                builder
                    .part()
                    .modelFile(side)
                    .rotationY(((dir.toYRot().toInt()) + 180) % 360)
                    .uvLock(true)
                    .addModel()
                    .condition(e.value, true)
            }
        })
    }

    fun fenceBlock(block: FenceBlock, texture: ResourceLocation) {
        val baseName = key(block).toString()
        fourWayBlock(
            block, models().fencePost(baseName + "_post", texture), models().fenceSide(baseName + "_side", texture)
        )
    }

    fun fenceBlock(block: FenceBlock, name: String, texture: ResourceLocation) {
        fourWayBlock(
            block, models().fencePost(name + "_fence_post", texture), models().fenceSide(name + "_fence_side", texture)
        )
    }

    fun fenceBlockWithRenderType(block: FenceBlock, texture: ResourceLocation, renderType: String) {
        val baseName = key(block).toString()
        fourWayBlock(
            block,
            models().fencePost(baseName + "_post", texture).renderType(renderType),
            models().fenceSide(baseName + "_side", texture).renderType(renderType)
        )
    }

    fun fenceBlockWithRenderType(block: FenceBlock, name: String, texture: ResourceLocation, renderType: String) {
        fourWayBlock(
            block,
            models().fencePost(name + "_fence_post", texture).renderType(renderType),
            models().fenceSide(name + "_fence_side", texture).renderType(renderType)
        )
    }

    fun fenceBlockWithRenderType(block: FenceBlock, texture: ResourceLocation, renderType: ResourceLocation) {
        val baseName = key(block).toString()
        fourWayBlock(
            block,
            models().fencePost(baseName + "_post", texture).renderType(renderType),
            models().fenceSide(baseName + "_side", texture).renderType(renderType)
        )
    }

    fun fenceBlockWithRenderType(
        block: FenceBlock, name: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        fourWayBlock(
            block,
            models().fencePost(name + "_fence_post", texture).renderType(renderType),
            models().fenceSide(name + "_fence_side", texture).renderType(renderType)
        )
    }

    fun fenceGateBlock(block: FenceGateBlock, texture: ResourceLocation) {
        fenceGateBlockInternal(block, key(block).toString(), texture)
    }

    fun fenceGateBlock(block: FenceGateBlock, name: String, texture: ResourceLocation) {
        fenceGateBlockInternal(block, name + "_fence_gate", texture)
    }

    fun fenceGateBlockWithRenderType(block: FenceGateBlock, texture: ResourceLocation, renderType: String) {
        fenceGateBlockInternalWithRenderType(
            block, key(block).toString(), texture, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun fenceGateBlockWithRenderType(
        block: FenceGateBlock, name: String, texture: ResourceLocation, renderType: String
    ) {
        fenceGateBlockInternalWithRenderType(
            block, name + "_fence_gate", texture, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun fenceGateBlockWithRenderType(
        block: FenceGateBlock, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        fenceGateBlockInternalWithRenderType(block, key(block).toString(), texture, renderType)
    }

    fun fenceGateBlockWithRenderType(
        block: FenceGateBlock, name: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        fenceGateBlockInternalWithRenderType(block, name + "_fence_gate", texture, renderType)
    }

    private fun fenceGateBlockInternal(block: FenceGateBlock, baseName: String, texture: ResourceLocation) {
        val gate: ModelFile = models().fenceGate(baseName, texture)
        val gateOpen: ModelFile = models().fenceGateOpen(baseName + "_open", texture)
        val gateWall: ModelFile = models().fenceGateWall(baseName + "_wall", texture)
        val gateWallOpen: ModelFile = models().fenceGateWallOpen(baseName + "_wall_open", texture)
        fenceGateBlock(block, gate, gateOpen, gateWall, gateWallOpen)
    }

    private fun fenceGateBlockInternalWithRenderType(
        block: FenceGateBlock, baseName: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        val gate: ModelFile = models().fenceGate(baseName, texture).renderType(renderType)
        val gateOpen: ModelFile = models().fenceGateOpen(baseName + "_open", texture).renderType(renderType)
        val gateWall: ModelFile = models().fenceGateWall(baseName + "_wall", texture).renderType(renderType)
        val gateWallOpen: ModelFile =
            models().fenceGateWallOpen(baseName + "_wall_open", texture).renderType(renderType)
        fenceGateBlock(block, gate, gateOpen, gateWall, gateWallOpen)
    }

    fun fenceGateBlock(
        block: FenceGateBlock, gate: ModelFile, gateOpen: ModelFile, gateWall: ModelFile, gateWallOpen: ModelFile
    ) {
        getVariantBuilder(block).forAllStatesExcept(
            { state: BlockState ->
                var model = gate
                if (state.getValue(FenceGateBlock.IN_WALL)) {
                    model = gateWall
                }
                if (state.getValue(FenceGateBlock.OPEN)) {
                    model = if (model === gateWall) gateWallOpen else gateOpen
                }
                ConfiguredModel
                    .builder()
                    .modelFile(model)
                    .rotationY(state.getValue(FenceGateBlock.FACING).toYRot().toInt())
                    .uvLock(true)
                    .build()
            }, FenceGateBlock.POWERED
        )
    }

    fun wallBlock(block: WallBlock, texture: ResourceLocation) {
        wallBlockInternal(block, key(block).toString(), texture)
    }

    fun wallBlock(block: WallBlock, name: String, texture: ResourceLocation) {
        wallBlockInternal(block, name + "_wall", texture)
    }

    fun wallBlockWithRenderType(block: WallBlock, texture: ResourceLocation, renderType: String) {
        wallBlockInternalWithRenderType(block, key(block).toString(), texture, ResourceLocation.tryParse(renderType)!!)
    }

    fun wallBlockWithRenderType(block: WallBlock, name: String, texture: ResourceLocation, renderType: String) {
        wallBlockInternalWithRenderType(block, name + "_wall", texture, ResourceLocation.tryParse(renderType)!!)
    }

    fun wallBlockWithRenderType(block: WallBlock, texture: ResourceLocation, renderType: ResourceLocation) {
        wallBlockInternalWithRenderType(block, key(block).toString(), texture, renderType)
    }

    fun wallBlockWithRenderType(
        block: WallBlock, name: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        wallBlockInternalWithRenderType(block, name + "_wall", texture, renderType)
    }

    private fun wallBlockInternal(block: WallBlock, baseName: String, texture: ResourceLocation) {
        wallBlock(
            block,
            models().wallPost(baseName + "_post", texture),
            models().wallSide(baseName + "_side", texture),
            models().wallSideTall(baseName + "_side_tall", texture)
        )
    }

    private fun wallBlockInternalWithRenderType(
        block: WallBlock, baseName: String, texture: ResourceLocation, renderType: ResourceLocation
    ) {
        wallBlock(
            block,
            models().wallPost(baseName + "_post", texture).renderType(renderType),
            models().wallSide(baseName + "_side", texture).renderType(renderType),
            models().wallSideTall(baseName + "_side_tall", texture).renderType(renderType)
        )
    }

    fun wallBlock(block: WallBlock, post: ModelFile, side: ModelFile, sideTall: ModelFile) {
        val builder = getMultipartBuilder(block).part().modelFile(post).addModel().condition(WallBlock.UP, true).end()

        WALL_PROPS.entries.stream().filter { it.key.axis.isHorizontal }.forEach {
            wallSidePart(builder, side, it!!, WallSide.LOW)
            wallSidePart(builder, sideTall, it, WallSide.TALL)
        }
    }

    private fun wallSidePart(
        builder: MultiPartBlockStateBuilder,
        model: ModelFile,
        entry: MutableMap.MutableEntry<Direction, Property<WallSide>>,
        height: WallSide
    ) {
        builder
            .part()
            .modelFile(model)
            .rotationY((entry.key.toYRot().toInt() + 180) % 360)
            .uvLock(true)
            .addModel()
            .condition(entry.value, height)
    }

    fun paneBlock(block: IronBarsBlock, pane: ResourceLocation, edge: ResourceLocation) {
        paneBlockInternal(block, key(block).toString(), pane, edge)
    }

    fun paneBlock(block: IronBarsBlock, name: String, pane: ResourceLocation, edge: ResourceLocation) {
        paneBlockInternal(block, name + "_pane", pane, edge)
    }

    fun paneBlockWithRenderType(
        block: IronBarsBlock, pane: ResourceLocation, edge: ResourceLocation, renderType: String
    ) {
        paneBlockInternalWithRenderType(
            block, key(block).toString(), pane, edge, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun paneBlockWithRenderType(
        block: IronBarsBlock, name: String, pane: ResourceLocation, edge: ResourceLocation, renderType: String
    ) {
        paneBlockInternalWithRenderType(block, name + "_pane", pane, edge, ResourceLocation.tryParse(renderType)!!)
    }

    fun paneBlockWithRenderType(
        block: IronBarsBlock, pane: ResourceLocation, edge: ResourceLocation, renderType: ResourceLocation
    ) {
        paneBlockInternalWithRenderType(block, key(block).toString(), pane, edge, renderType)
    }

    fun paneBlockWithRenderType(
        block: IronBarsBlock, name: String, pane: ResourceLocation, edge: ResourceLocation, renderType: ResourceLocation
    ) {
        paneBlockInternalWithRenderType(block, name + "_pane", pane, edge, renderType)
    }

    private fun paneBlockInternal(
        block: IronBarsBlock, baseName: String, pane: ResourceLocation, edge: ResourceLocation
    ) {
        val post: ModelFile = models().panePost(baseName + "_post", pane, edge)
        val side: ModelFile = models().paneSide(baseName + "_side", pane, edge)
        val sideAlt: ModelFile = models().paneSideAlt(baseName + "_side_alt", pane, edge)
        val noSide: ModelFile = models().paneNoSide(baseName + "_noside", pane)
        val noSideAlt: ModelFile = models().paneNoSideAlt(baseName + "_noside_alt", pane)
        paneBlock(block, post, side, sideAlt, noSide, noSideAlt)
    }

    private fun paneBlockInternalWithRenderType(
        block: IronBarsBlock,
        baseName: String,
        pane: ResourceLocation,
        edge: ResourceLocation,
        renderType: ResourceLocation
    ) {
        val post: ModelFile = models().panePost(baseName + "_post", pane, edge).renderType(renderType)
        val side: ModelFile = models().paneSide(baseName + "_side", pane, edge).renderType(renderType)
        val sideAlt: ModelFile = models().paneSideAlt(baseName + "_side_alt", pane, edge).renderType(renderType)
        val noSide: ModelFile = models().paneNoSide(baseName + "_noside", pane).renderType(renderType)
        val noSideAlt: ModelFile = models().paneNoSideAlt(baseName + "_noside_alt", pane).renderType(renderType)
        paneBlock(block, post, side, sideAlt, noSide, noSideAlt)
    }

    fun paneBlock(
        block: IronBarsBlock,
        post: ModelFile,
        side: ModelFile,
        sideAlt: ModelFile,
        noSide: ModelFile,
        noSideAlt: ModelFile
    ) {
        val builder = getMultipartBuilder(block).part().modelFile(post).addModel().end()

        PipeBlock.PROPERTY_BY_DIRECTION.entries.forEach { e ->
            val dir = e.key

            if (dir.axis.isHorizontal) {
                val alt = dir == Direction.SOUTH

                builder
                    .part()
                    .modelFile(if (alt || dir == Direction.WEST) sideAlt else side)
                    .rotationY(if (dir.axis === Direction.Axis.X) 90 else 0)
                    .addModel()
                    .condition(e.value, true)
                    .end()
                    .part()
                    .modelFile(if (alt || dir == Direction.EAST) noSideAlt else noSide)
                    .rotationY(if (dir == Direction.WEST) 270 else if (dir == Direction.SOUTH) 90 else 0)
                    .addModel()
                    .condition(e.value, false)
            }
        }
    }

    fun doorBlock(block: DoorBlock, bottom: ResourceLocation, top: ResourceLocation) {
        doorBlockInternal(block, key(block).toString(), bottom, top)
    }

    fun doorBlock(block: DoorBlock, name: String, bottom: ResourceLocation, top: ResourceLocation) {
        doorBlockInternal(block, name + "_door", bottom, top)
    }

    fun doorBlockWithRenderType(
        block: DoorBlock, bottom: ResourceLocation, top: ResourceLocation, renderType: String
    ) {
        doorBlockInternalWithRenderType(
            block, key(block).toString(), bottom, top, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun doorBlockWithRenderType(
        block: DoorBlock, name: String, bottom: ResourceLocation, top: ResourceLocation, renderType: String
    ) {
        doorBlockInternalWithRenderType(block, name + "_door", bottom, top, ResourceLocation.tryParse(renderType)!!)
    }

    fun doorBlockWithRenderType(
        block: DoorBlock, bottom: ResourceLocation, top: ResourceLocation, renderType: ResourceLocation
    ) {
        doorBlockInternalWithRenderType(block, key(block).toString(), bottom, top, renderType)
    }

    fun doorBlockWithRenderType(
        block: DoorBlock, name: String, bottom: ResourceLocation, top: ResourceLocation, renderType: ResourceLocation
    ) {
        doorBlockInternalWithRenderType(block, name + "_door", bottom, top, renderType)
    }

    private fun doorBlockInternal(
        block: DoorBlock, baseName: String, bottom: ResourceLocation, top: ResourceLocation
    ) {
        val bottomLeft: ModelFile = models().doorBottomLeft(baseName + "_bottom_left", bottom, top)
        val bottomLeftOpen: ModelFile = models().doorBottomLeftOpen(baseName + "_bottom_left_open", bottom, top)
        val bottomRight: ModelFile = models().doorBottomRight(baseName + "_bottom_right", bottom, top)
        val bottomRightOpen: ModelFile = models().doorBottomRightOpen(baseName + "_bottom_right_open", bottom, top)
        val topLeft: ModelFile = models().doorTopLeft(baseName + "_top_left", bottom, top)
        val topLeftOpen: ModelFile = models().doorTopLeftOpen(baseName + "_top_left_open", bottom, top)
        val topRight: ModelFile = models().doorTopRight(baseName + "_top_right", bottom, top)
        val topRightOpen: ModelFile = models().doorTopRightOpen(baseName + "_top_right_open", bottom, top)
        doorBlock(
            block,
            bottomLeft,
            bottomLeftOpen,
            bottomRight,
            bottomRightOpen,
            topLeft,
            topLeftOpen,
            topRight,
            topRightOpen
        )
    }

    private fun doorBlockInternalWithRenderType(
        block: DoorBlock,
        baseName: String,
        bottom: ResourceLocation,
        top: ResourceLocation,
        renderType: ResourceLocation
    ) {
        val bottomLeft: ModelFile =
            models().doorBottomLeft(baseName + "_bottom_left", bottom, top).renderType(renderType)
        val bottomLeftOpen: ModelFile =
            models().doorBottomLeftOpen(baseName + "_bottom_left_open", bottom, top).renderType(renderType)
        val bottomRight: ModelFile =
            models().doorBottomRight(baseName + "_bottom_right", bottom, top).renderType(renderType)
        val bottomRightOpen: ModelFile =
            models().doorBottomRightOpen(baseName + "_bottom_right_open", bottom, top).renderType(renderType)
        val topLeft: ModelFile = models().doorTopLeft(baseName + "_top_left", bottom, top).renderType(renderType)
        val topLeftOpen: ModelFile =
            models().doorTopLeftOpen(baseName + "_top_left_open", bottom, top).renderType(renderType)
        val topRight: ModelFile = models().doorTopRight(baseName + "_top_right", bottom, top).renderType(renderType)
        val topRightOpen: ModelFile =
            models().doorTopRightOpen(baseName + "_top_right_open", bottom, top).renderType(renderType)
        doorBlock(
            block,
            bottomLeft,
            bottomLeftOpen,
            bottomRight,
            bottomRightOpen,
            topLeft,
            topLeftOpen,
            topRight,
            topRightOpen
        )
    }

    fun doorBlock(
        block: DoorBlock,
        bottomLeft: ModelFile,
        bottomLeftOpen: ModelFile,
        bottomRight: ModelFile,
        bottomRightOpen: ModelFile,
        topLeft: ModelFile,
        topLeftOpen: ModelFile,
        topRight: ModelFile,
        topRightOpen: ModelFile
    ) {
        getVariantBuilder(block).forAllStatesExcept(
            { state ->
                var yRot = (state.getValue(DoorBlock.FACING).toYRot().toInt()) + 90
                val right = state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT
                val open = state.getValue(DoorBlock.OPEN)
                val lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                if (open) {
                    yRot += 90
                }
                if (right && open) {
                    yRot += 180
                }
                yRot %= 360

                var model: ModelFile? = null

                if (lower && right && open) {
                    model = bottomRightOpen
                } else if (lower && !right && open) {
                    model = bottomLeftOpen
                }

                if (lower && right && !open) {
                    model = bottomRight
                } else if (lower && !right && !open) {
                    model = bottomLeft
                }

                if (!lower && right && open) {
                    model = topRightOpen
                } else if (!lower && !right && open) {
                    model = topLeftOpen
                }

                if (!lower && right && !open) {
                    model = topRight
                } else if (!lower && !right && !open) {
                    model = topLeft
                }

                ConfiguredModel.builder().modelFile(model!!).rotationY(yRot).build()
            }, DoorBlock.POWERED
        )
    }

    fun trapdoorBlock(block: TrapDoorBlock, texture: ResourceLocation, orientable: Boolean) {
        trapdoorBlockInternal(block, key(block).toString(), texture, orientable)
    }

    fun trapdoorBlock(block: TrapDoorBlock, name: String, texture: ResourceLocation, orientable: Boolean) {
        trapdoorBlockInternal(block, name + "_trapdoor", texture, orientable)
    }

    fun trapdoorBlockWithRenderType(
        block: TrapDoorBlock, texture: ResourceLocation, orientable: Boolean, renderType: String
    ) {
        trapdoorBlockInternalWithRenderType(
            block, key(block).toString(), texture, orientable, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun trapdoorBlockWithRenderType(
        block: TrapDoorBlock, name: String, texture: ResourceLocation, orientable: Boolean, renderType: String
    ) {
        trapdoorBlockInternalWithRenderType(
            block, name + "_trapdoor", texture, orientable, ResourceLocation.tryParse(renderType)!!
        )
    }

    fun trapdoorBlockWithRenderType(
        block: TrapDoorBlock, texture: ResourceLocation, orientable: Boolean, renderType: ResourceLocation
    ) {
        trapdoorBlockInternalWithRenderType(block, key(block).toString(), texture, orientable, renderType)
    }

    fun trapdoorBlockWithRenderType(
        block: TrapDoorBlock, name: String, texture: ResourceLocation, orientable: Boolean, renderType: ResourceLocation
    ) {
        trapdoorBlockInternalWithRenderType(block, name + "_trapdoor", texture, orientable, renderType)
    }

    private fun trapdoorBlockInternal(
        block: TrapDoorBlock, baseName: String, texture: ResourceLocation, orientable: Boolean
    ) {
        val bottom: ModelFile = if (orientable) models().trapdoorOrientableBottom(
            baseName + "_bottom", texture
        ) else models().trapdoorBottom(baseName + "_bottom", texture)
        val top: ModelFile =
            if (orientable) models().trapdoorOrientableTop(baseName + "_top", texture) else models().trapdoorTop(
                baseName + "_top", texture
            )
        val open: ModelFile =
            if (orientable) models().trapdoorOrientableOpen(baseName + "_open", texture) else models().trapdoorOpen(
                baseName + "_open", texture
            )
        trapdoorBlock(block, bottom, top, open, orientable)
    }

    private fun trapdoorBlockInternalWithRenderType(
        block: TrapDoorBlock,
        baseName: String,
        texture: ResourceLocation,
        orientable: Boolean,
        renderType: ResourceLocation
    ) {
        val bottom: ModelFile =
            if (orientable) models()
                .trapdoorOrientableBottom(baseName + "_bottom", texture)
                .renderType(renderType) else models()
                .trapdoorBottom(baseName + "_bottom", texture)
                .renderType(renderType)
        val top: ModelFile =
            if (orientable) models()
                .trapdoorOrientableTop(baseName + "_top", texture)
                .renderType(renderType) else models().trapdoorTop(baseName + "_top", texture).renderType(renderType)
        val open: ModelFile =
            if (orientable) models()
                .trapdoorOrientableOpen(baseName + "_open", texture)
                .renderType(renderType) else models().trapdoorOpen(baseName + "_open", texture).renderType(renderType)
        trapdoorBlock(block, bottom, top, open, orientable)
    }

    fun trapdoorBlock(
        block: TrapDoorBlock, bottom: ModelFile, top: ModelFile, open: ModelFile, orientable: Boolean
    ) {
        getVariantBuilder(block).forAllStatesExcept(
            { state: BlockState ->
                var xRot = 0
                var yRot = state.getValue(TrapDoorBlock.FACING).toYRot().toInt() + 180
                val isOpen = state.getValue(TrapDoorBlock.OPEN)
                if (orientable && isOpen && state.getValue(TrapDoorBlock.HALF) == Half.TOP) {
                    xRot += 180
                    yRot += 180
                }
                if (!orientable && !isOpen) {
                    yRot = 0
                }
                yRot %= 360
                ConfiguredModel
                    .builder()
                    .modelFile(if (isOpen) open else if (state.getValue(TrapDoorBlock.HALF) == Half.TOP) top else bottom)
                    .rotationX(xRot)
                    .rotationY(yRot)
                    .build()
            }, TrapDoorBlock.POWERED, TrapDoorBlock.WATERLOGGED
        )
    }

    fun crossBlock(block: Block, texture: ResourceLocation) {
        crossBlock(
            block,
            models().cross(name(block), texture).renderType("cutout")
        )
    }

    fun crossBlock(block: Block, model: ModelFile) {
        getVariantBuilder(block)
            .partialState()
            .addModels(ConfiguredModel(model))

    }

    fun crossBlockWithRenderType(block: Block, texture: ResourceLocation, renderType: String) {
        crossBlock(
            block,
            models().cross(name(block), texture).renderType(renderType)
        )
    }

    fun pottedFlowerBlock(block: Block, texture: ResourceLocation) {
        pottedFlowerBlock(
            block,
            models().flowerPot(name(block), texture).renderType("cutout")
        )
    }

    fun pottedFlowerBlock(block: Block, model: ModelFile) {
        getVariantBuilder(block)
            .partialState()
            .addModels(ConfiguredModel(model))
    }

    private fun saveBlockState(cache: CachedOutput, stateJson: JsonObject, owner: Block): CompletableFuture<*> {
        val blockName = Preconditions.checkNotNull<ResourceLocation>(key(owner))
        val outputPath =
            this.output
                .getOutputFolder(PackOutput.Target.RESOURCE_PACK)
                .resolve(blockName.namespace)
                .resolve("blockstates")
                .resolve(blockName.path + ".json")
        return DataProvider.saveStable(cache, stateJson, outputPath)
    }

    fun getStateJsons(): Map<String, JsonElement> =
        mapOf(*registeredBlocks.entries.map { getStringPath(it.key) to it.value.toJson() }.toTypedArray())

    protected fun getStringPath(block: Block): String =
        key(block).let { "assets/${it.namespace}/blockstates/${it.path}.json" }

    override fun getName(): String = "Block States: $id"

    class ConfiguredModelList private constructor(models: MutableList<ConfiguredModel>) {
        private val models: MutableList<ConfiguredModel>

        init {
            Preconditions.checkArgument(!models.isEmpty())
            this.models = models
        }

        constructor(model: ConfiguredModel) : this(ImmutableList.of<ConfiguredModel>(model))
        constructor(vararg models: ConfiguredModel) : this(mutableListOf<ConfiguredModel>(*models))

        fun toJSON(): JsonElement {
            if (models.size == 1) {
                return models[0].toJSON(false)
            } else {
                val ret = JsonArray()
                for (m in models) {
                    ret.add(m.toJSON(true))
                }
                return ret
            }
        }

        fun append(vararg models: ConfiguredModel): ConfiguredModelList {
            return ConfiguredModelList(
                ImmutableList.builder<ConfiguredModel>().addAll(this.models).add(*models).build()
            )
        }
    }

    companion object {
        private val LOGGER: Logger = LogManager.getLogger()
        private val GSON: Gson = (GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create()

        private const val DEFAULT_ANGLE_OFFSET = 180

        val WALL_PROPS: ImmutableMap<Direction, Property<WallSide>> =
            ImmutableMap
                .builder<Direction, Property<WallSide>>()
                .put(Direction.EAST, BlockStateProperties.EAST_WALL)
                .put(Direction.NORTH, BlockStateProperties.NORTH_WALL)
                .put(Direction.SOUTH, BlockStateProperties.SOUTH_WALL)
                .put(Direction.WEST, BlockStateProperties.WEST_WALL)
                .build()
    }
}
