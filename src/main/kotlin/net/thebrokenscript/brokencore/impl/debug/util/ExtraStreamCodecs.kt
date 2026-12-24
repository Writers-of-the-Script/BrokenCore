package net.thebrokenscript.brokencore.impl.debug.util

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.util.ByIdMap
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.level.pathfinder.Node
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.level.pathfinder.Target
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.mixin.devtool.PathAccessor
import net.minecraft.util.Unit as MojUnit

object ExtraStreamCodecs {
    val UNIT: StreamCodec<ByteBuf, MojUnit> = StreamCodec.unit(MojUnit.INSTANCE)

    val BOUNDING_BOX: StreamCodec<ByteBuf, BoundingBox> = StreamCodec.composite(
        BlockPos.STREAM_CODEC,
        { BlockPos(it.minX(), it.minY(), it.minZ()) },
        BlockPos.STREAM_CODEC,
        { BlockPos(it.maxX(), it.maxY(), it.maxZ()) },
        { min, max -> BoundingBox(min.x, min.y, min.z, max.x, max.y, max.z) })

    private val PATH_TYPE_BY_ID =
        ByIdMap.continuous(PathType::ordinal, PathType.entries.toTypedArray(), ByIdMap.OutOfBoundsStrategy.ZERO)

    val PATH_TYPE: StreamCodec<ByteBuf, PathType> = ByteBufCodecs.idMapper(PATH_TYPE_BY_ID, PathType::ordinal)

    private fun <T : Node> createNodeStreamCodec(ctor: (Int, Int, Int) -> T) =
        BigStreamCodec.composite(
            ByteBufCodecs.INT,
            { it.x },
            ByteBufCodecs.INT,
            { it.y },
            ByteBufCodecs.INT,
            { it.z },
            ByteBufCodecs.FLOAT,
            { it.walkedDistance },
            ByteBufCodecs.FLOAT,
            { it.costMalus },
            ByteBufCodecs.BOOL,
            { it.closed },
            PATH_TYPE,
            { it.type },
            ByteBufCodecs.FLOAT,
            { it.f },
            { x, y, z, walkedDistance, costMalus, closed, type, f ->
                val node = ctor(x, y, z)
                node.walkedDistance = walkedDistance
                node.costMalus = costMalus
                node.closed = closed
                node.type = type
                node.f = f
                node
            })

    val NODE_DEBUG: StreamCodec<ByteBuf, Node> = createNodeStreamCodec(::Node)
    val TARGET_DEBUG: StreamCodec<ByteBuf, Target> = createNodeStreamCodec(::Target)

    val PATH_DEBUG_DATA: StreamCodec<ByteBuf, Path.DebugData> =
        StreamCodec.composite(
            NODE_DEBUG.apply(ByteBufCodecs.list()),
            { it.openSet.toList() },
            NODE_DEBUG.apply(ByteBufCodecs.list()),
            { it.closedSet.toList() },
            TARGET_DEBUG.apply(ByteBufCodecs.collection(::HashSet)),
            { it.targetNodes },
            { openSet, closedSet, targetNodes ->
                Path.DebugData(
                    openSet.toTypedArray(), closedSet.toTypedArray(), targetNodes
                )
            })

    val PATH_DEBUG: StreamCodec<ByteBuf, Path> = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        { (it as PathAccessor).`bc$reached`() },
        ByteBufCodecs.INT,
        { it.nextNodeIndex },
        BlockPos.STREAM_CODEC,
        { it.target },
        NODE_DEBUG.apply(ByteBufCodecs.list()),
        { (it as PathAccessor).`bc$nodes`() },
        PATH_DEBUG_DATA,
        {
            val data = (it as PathAccessor).`bc$debugData`()

            if (data != null && data.targetNodes.isNotEmpty()) {
                data
            } else {
                throw IllegalStateException("Missing debug data")
            }
        },
        { reached, nextNodeIndex, target, nodes, debugData ->
            val path = Path(nodes, target, reached)

            @Suppress("KotlinConstantConditions") (path as PathAccessor).`bc$setDebugData`(debugData)

            path.nextNodeIndex = nextNodeIndex

            path
        })

    val CHUNK_POS: StreamCodec<ByteBuf, ChunkPos> = ChunkPosStreamCodec()
    val VEC3: StreamCodec<ByteBuf, Vec3> = Vec3StreamCodec()

    private class ChunkPosStreamCodec : StreamCodec<ByteBuf, ChunkPos> {
        override fun decode(buf: ByteBuf): ChunkPos = ByteBufUtil.readChunkPos(buf)
        override fun encode(buf: ByteBuf, pos: ChunkPos) = ByteBufUtil.writeChunkPos(buf, pos)
    }

    private class Vec3StreamCodec : StreamCodec<ByteBuf, Vec3> {
        override fun decode(buf: ByteBuf) = Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble())

        override fun encode(buf: ByteBuf, vec: Vec3) {
            buf.writeDouble(vec.x)
            buf.writeDouble(vec.y)
            buf.writeDouble(vec.z)
        }
    }
}
