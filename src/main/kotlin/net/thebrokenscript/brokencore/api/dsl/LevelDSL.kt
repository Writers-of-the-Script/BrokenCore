@file:JvmName("LevelUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.*
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.BiomeResolver
import net.minecraft.world.level.biome.Climate
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.thebrokenscript.brokencore.api.data.LevelDataAttachment
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue
import net.thebrokenscript.brokencore.api.queue.WorkQueue
import net.thebrokenscript.brokencore.api.util.PreciseBlockHitResult
import net.thebrokenscript.brokencore.impl.registry.BCDataAttachments
import org.apache.commons.lang3.mutable.MutableInt
import org.joml.Intersectiond
import org.joml.RayAabIntersection
import org.joml.Vector2d
import org.joml.Vector3d

val Level.queue: WorkQueue
    get() = this.server?.queue ?: error("Cannot access queue from a non-server level")

operator fun BlockGetter.get(pos: BlockPos): BlockState = getBlockState(pos)

fun Level.clipPrecise(context: ClipContext): PreciseBlockHitResult {
    var resultHit: Vec3? = null
    val imprecise = clip(context)
    val bPos = imprecise.blockPos
    val state = getBlockState(imprecise.blockPos)
    val shape = state.getShape(this, imprecise.blockPos)
    val dir = context.to.subtract(context.from).normalize()
    val dirF = dir.toVector3f()
    val pos = context.from
    val posF = pos.toVector3f()
    val intersection = RayAabIntersection(posF.x, posF.y, posF.z, dirF.x, dirF.y, dirF.z)
    if (!imprecise.missed) shape.forAllBoxes { d, d1, d2, d3, d4, d5 ->
        if (intersection.test(
                d.toFloat() + bPos.x,
                d1.toFloat() + bPos.y,
                d2.toFloat() + bPos.z,
                d3.toFloat() + bPos.x,
                d4.toFloat() + bPos.y,
                d5.toFloat() + bPos.z
            )
        ) {
            val result = Vector2d(0.0)
            if (Intersectiond.intersectRayAab(
                    pos.toVector3d(),
                    dir.toVector3d(),
                    Vector3d(d + bPos.x, d1 + bPos.y, d2 + bPos.z),
                    Vector3d(d3 + bPos.x, d4 + bPos.y, d5 + bPos.z),
                    result
                )
            ) {
                val t = result.x
                val precise = pos.toVector3d().add(dir.toVector3d().mul(t))

                if (resultHit == null) resultHit = Vec3(
                    precise.x, precise.y, precise.z
                )
                else if (precise.distanceSquared(pos.toVector3d()) < resultHit!!.distanceToSqr(
                        precise.x, precise.y, precise.z
                    )
                ) resultHit = Vec3(precise.x, precise.y, precise.z)
            }
        }
    }

    return PreciseBlockHitResult(
        pos,
        resultHit,
        imprecise.direction,
        imprecise.blockPos,
        imprecise.isInside,
        if (resultHit == null) HitResult.Type.MISS else HitResult.Type.BLOCK
    )
}

/**
 * if [predicate] returns false the raycast will not stop
 */
fun Level.rayIntersection(
    context: ClipContext, predicate: (pos: BlockPos, state: BlockState) -> Boolean
): BlockHitResult {
    return BlockGetter.traverseBlocks<BlockHitResult, ClipContext>(
        context.from,
        context.to,
        context,
        { context: ClipContext, pos: BlockPos ->
            val blockState: BlockState = this.getBlockState(pos)
            val fluidState: FluidState = this.getFluidState(pos)
            val from = context.from
            val to = context.to
            val voxelShape = context.getBlockShape(blockState, this, pos)
            val blockHitResult: BlockHitResult? =
                this.clipWithInteractionOverride(from, to, pos, voxelShape, blockState)
            val voxelShape1 = context.getFluidShape(fluidState, this, pos)
            val blockHitResult1 = voxelShape1.clip(from, to, pos)
            val d0 =
                if (blockHitResult == null) 1.7976931348623157E308 else context.from.distanceToSqr(blockHitResult.getLocation())
            val d1 =
                if (blockHitResult1 == null) 1.7976931348623157E308 else context.from.distanceToSqr(blockHitResult1.getLocation())
            if (predicate(pos, getBlockState(pos))) if (d0 <= d1) blockHitResult else blockHitResult1
            else null
        },
        { context: ClipContext ->
            val vec3 = context.from.subtract(context.to)
            BlockHitResult.miss(
                context.to, Direction.getNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(context.to)
            )
        })
}

/**
 * Optimized "rangeless" version of [clipPrecise]
 * Steps over empty chunk sections (16x16x16 areas),
 * will miss if it goes out of build height or encounters an unloaded chunk.
 * Despite these optimizations, use sparingly as it is still possible for 100s of iterations to occur.
 */
fun Level.clipRangeless(
    origin: Vec3,
    dirVector: Vec3,
    blockHandling: ClipContext.Block = ClipContext.Block.OUTLINE,
    fluidHandling: ClipContext.Fluid = ClipContext.Fluid.NONE,
    entity: Entity
) = clipRangeless(origin, dirVector, blockHandling, fluidHandling, CollisionContext.of(entity))

/**
 * Optimized "rangeless" version of [clipPrecise]
 * Steps over empty chunk sections (16x16x16 areas),
 * will miss if it goes out of build height or encounters an unloaded chunk.
 * Despite these optimizations, use sparingly as it is still possible for 100s of iterations to occur.
 */
fun Level.clipRangeless(
    origin: Vec3,
    dirVector: Vec3,
    blockHandling: ClipContext.Block = ClipContext.Block.OUTLINE,
    fluidHandling: ClipContext.Fluid = ClipContext.Fluid.NONE,
    ctx: CollisionContext = CollisionContext.empty()
): PreciseBlockHitResult {
    val miss = PreciseBlockHitResult(origin, null, null, null, false, HitResult.Type.MISS)
    if (dirVector.lengthSqr() < 1e-12) return miss
    val dir = dirVector.normalize()

    var sx = Mth.floor(origin.x) shr 4
    var sy = Mth.floor(origin.y) shr 4
    var sz = Mth.floor(origin.z) shr 4
    val stepX = if (dir.x > 0) 1 else -1
    val stepY = if (dir.y > 0) 1 else -1
    val stepZ = if (dir.z > 0) 1 else -1

    fun firstBoundary(o: Double, d: Double, s: Int): Double {
        if (d == 0.0) return Double.POSITIVE_INFINITY
        val edge = (if (d > 0) s + 1 else s) * 16.0
        return (edge - o) / d
    }

    var tMaxX = firstBoundary(origin.x, dir.x, sx)
    var tMaxY = firstBoundary(origin.y, dir.y, sy)
    var tMaxZ = firstBoundary(origin.z, dir.z, sz)
    val tDeltaX = if (dir.x == 0.0) Double.POSITIVE_INFINITY else 16.0 / kotlin.math.abs(dir.x)
    val tDeltaY = if (dir.y == 0.0) Double.POSITIVE_INFINITY else 16.0 / kotlin.math.abs(dir.y)
    val tDeltaZ = if (dir.z == 0.0) Double.POSITIVE_INFINITY else 16.0 / kotlin.math.abs(dir.z)

    var tEnter = 0.0
    val minSection = minSection
    val maxSection = maxSection

    while (true) {
        if (sy !in minSection..<maxSection) return miss
        if (!hasChunk(sx, sz)) return miss

        val tExit = minOf(tMaxX, tMaxY, tMaxZ)
        val chunk = getChunk(sx, sz)
        val section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy))

        if (!section.hasOnlyAir()) {
            val from = origin.add(dir.scale(tEnter))
            val to = origin.add(dir.scale(tExit + 1e-4))
            val hit = clipPrecise(ClipContext(from, to, blockHandling, fluidHandling, ctx))
            if (!hit.missed) return hit
        }

        tEnter = tExit
        when (tExit) {
            tMaxX -> {
                sx += stepX; tMaxX += tDeltaX
            }

            tMaxY -> {
                sy += stepY; tMaxY += tDeltaY
            }

            else -> {
                sz += stepZ; tMaxZ += tDeltaZ
            }
        }
    }
}

fun Level.rayCast(from: Vec3, to: Vec3): BlockHitResult =
    clip(ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()))

fun Level.canSeeVoid(x: Int, y: Int, z: Int) =
    y <= getChunkAt(BlockPos(x, y, z)).getData(BCDataAttachments.DEPTH_MAP).get(x, z)

fun Level.canSeeVoid(pos: BlockPos) = canSeeVoid(pos.x, pos.y, pos.z)

fun Level.getLowestPos(x: Int, z: Int): Int {
    val chunk = getChunkAt(BlockPos(x, 0, z))
    return chunk.getDataOrNull(BCDataAttachments.DEPTH_MAP)?.get(x - chunk.pos.minBlockX, z - chunk.pos.minBlockZ)
        ?: minBuildHeight
}

fun ServerLevel.fillBiome(from: BlockPos, to: BlockPos, biome: ResourceKey<Biome>, resend: Boolean = false) {
    fun quantize(value: Int) = QuartPos.toBlock(QuartPos.fromBlock(value))
    fun quantize(pos: BlockPos) = BlockPos(quantize(pos.x), quantize(pos.y), quantize(pos.z))
    val qFrom: BlockPos = quantize(from)
    val qTo: BlockPos = quantize(to)
    val box = BoundingBox.fromCorners(qFrom, qTo)
    fun makeResolver(
        biomeEntries: MutableInt,
        chunk: ChunkAccess,
        targetRegion: BoundingBox,
        replacementBiome: Holder<Biome?>,
    ) = BiomeResolver { x: Int, y: Int, z: Int, _: Climate.Sampler? ->
        val i = QuartPos.toBlock(x)
        val j = QuartPos.toBlock(y)
        val k = QuartPos.toBlock(z)
        val holder = chunk.getNoiseBiome(x, y, z)
        if (box.isInside(i, j, k)) {
            biomeEntries.increment()
            return@BiomeResolver replacementBiome
        } else return@BiomeResolver holder
    }

    val list = mutableListOf<ChunkAccess>()
    box.expand(16).forEachSteppedPos(16) {
        chunkSource.getChunkFuture(
            SectionPos.blockToSectionCoord(it.x), SectionPos.blockToSectionCoord(it.z), ChunkStatus.CARVERS, true
        ).getNow(null)?.ifSuccess { chunk ->
            list.add(chunk)
        }
    }

    val i = MutableInt(0)

    for (access in list) {


        access.fillBiomesFromNoise(
            makeResolver(
                i, access, box, registryAccess().lookup(Registries.BIOME).get().get(biome).get()
            ), chunkSource.randomState().sampler()
        )
        access.isUnsaved = true
    }
    if (resend) chunkSource.chunkMap.resendBiomesForChunks(list)
}

fun Level.isInsideBuildHeight(pos: BlockPos) = this.isInsideBuildHeight(pos.y)
fun Level.isInsideBuildHeight(blockY: Int) = blockY >= this.minBuildHeight && blockY <= this.maxBuildHeight

fun <T> Level.getData(attachment: LevelDataAttachment<T>) = attachment.get(this)
fun <T> Level.getDataOrNull(attachment: LevelDataAttachment<T>) = attachment.getOrNull(this)
fun <T> Level.setData(attachment: LevelDataAttachment<T>, v: T & Any) = attachment.set(this, v)
fun <T> Level.sync(attachment: LevelDataAttachment<T>) = attachment.sync(this)
