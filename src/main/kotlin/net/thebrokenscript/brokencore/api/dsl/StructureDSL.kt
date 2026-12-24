@file:JvmName("StructureUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerChunkCache
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate

fun ServerLevel.getStructure(id: ResourceLocation): StructureTemplate = structureManager.getOrCreate(id)

fun ServerLevel.placeStructure(id: ResourceLocation, pos: BlockPos) = getStructure(id).placeInWorld(
    this,
    pos,
    pos,
    StructurePlaceSettings().addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
        .setRotation(Rotation.getRandom(random)).setMirror(Mirror.entries[random.nextInt(2)])
        .setIgnoreEntities(false),
    random,
    Block.UPDATE_ALL
)

fun ServerLevel.placeStructureForced(id: ResourceLocation, pos: BlockPos, rotation: Rotation): Boolean {
    val structure = getStructure(id)

    val settings = StructurePlaceSettings()
        .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
        .setRotation(rotation)
        .setIgnoreEntities(false)

    val box = structure.getBoundingBox(settings, pos)
    val minChunk = ChunkPos(BlockPos(box.minX() - 1, 0, box.minZ() - 1))
    val maxChunk = ChunkPos(BlockPos(box.maxX() + 1, 0, box.maxZ() + 1))

    for (cx in minChunk.x..maxChunk.x)
        for (cz in minChunk.z..maxChunk.z)
            (level.chunkSource as ServerChunkCache).getChunk(cx, cz, ChunkStatus.FULL, true)

    return structure.placeInWorld(this, pos, pos, settings, random, Block.UPDATE_ALL)
}
fun ServerLevel.getAndPlaceStructureForced(id: ResourceLocation, pos: BlockPos, rotation: Rotation): StructurePlaceData {
    val structure = getStructure(id)

    val settings = StructurePlaceSettings()
        .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK)
        .setRotation(rotation)
        .setIgnoreEntities(false)

    val box = structure.getBoundingBox(settings, pos)
    val minChunk = ChunkPos(BlockPos(box.minX() - 1, 0, box.minZ() - 1))
    val maxChunk = ChunkPos(BlockPos(box.maxX() + 1, 0, box.maxZ() + 1))

    for (cx in minChunk.x..maxChunk.x)
        for (cz in minChunk.z..maxChunk.z)
            (level.chunkSource as ServerChunkCache).getChunk(cx, cz, ChunkStatus.FULL, true)

    return StructurePlaceData(
        structure.placeInWorld(this, pos, pos, settings, random, Block.UPDATE_ALL),
        minChunk,
        maxChunk,
        box
    )
}

class StructurePlaceData(val success: Boolean, val minChunk: ChunkPos, val maxChunk: ChunkPos, val box: BoundingBox)


fun StructureTemplate.place(level: ServerLevelAccessor, pos: BlockPos) = placeInWorld(
    level,
    pos,
    pos,
    StructurePlaceSettings().setRotation(Rotation.getRandom(level.random))
        .setMirror(Mirror.entries[level.random.nextInt(2)]).setIgnoreEntities(false),
    level.random,
    Block.UPDATE_ALL
)

fun ServerLevel.placeStructureNormal(id: ResourceLocation, pos: BlockPos) = getStructure(id).placeInWorld(
    this,
    pos,
    pos,
    StructurePlaceSettings().setRotation(Rotation.NONE).setMirror(Mirror.NONE).setIgnoreEntities(false),
    random,
    Block.UPDATE_ALL
)

fun LevelAccessor.tryPlaceStructure(id: ResourceLocation, pos: BlockPos) {
    if (this is ServerLevel) placeStructure(id, pos)
}
