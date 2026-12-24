@file:JvmName("BlockPosUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.biome.Biomes
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3i
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random


fun BlockPos.isInCave(level: ServerLevel): Boolean {
    val biome = level.getBiome(this)
    val isInCaveBiome =
        biome.`is`(Biomes.LUSH_CAVES) || biome.`is`(Biomes.DRIPSTONE_CAVES) || biome.`is`(Biomes.DEEP_DARK)

    if (isInCaveBiome) return true

    if (level.canSeeSky(this)) return false

    val skyLight = level.getBrightness(LightLayer.SKY, this)
    if (skyLight > 0) return false

    val surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, this.x, this.z)
    val depthBelowSurface = surfaceY - this.y

    if (depthBelowSurface < 5) return false

    val airSpaceScore = checkAirSpace(level, this)
    return airSpaceScore >= 5
}

fun BlockPos(v: Vector3f) = BlockPos(v.x.toInt(), v.y.toInt(), v.z.toInt())
fun BlockPos(v: Vector3d) = BlockPos(v.x.toInt(), v.y.toInt(), v.z.toInt())
fun BlockPos(v: Vec3) = BlockPos(v.x.toInt(), v.y.toInt(), v.z.toInt())
fun BlockPos(v: Vector3i) = BlockPos(v.x, v.y, v.z)
fun BlockPos() = BlockPos(0,0,0)
fun BlockPos(x: Float, y: Float, z: Float) = BlockPos(x.toInt(), y.toInt(), z.toInt())
fun BlockPos(x: Double, y: Double, z: Double) = BlockPos(x.toInt(), y.toInt(), z.toInt())
fun BlockPos(y: Number) = BlockPos().withY(y)

@Suppress("NOTHING_TO_INLINE")
inline fun Vec3i.rowMajorOrder(orig: Vec3i, w: Int, h: Int) =
    x - orig.x + ((y - orig.y) * w) + ((z - orig.z) * w * h)

@Suppress("NOTHING_TO_INLINE")
inline fun Vec3i.rowMajorOrder(oX: Int, oY: Int, oZ: Int, w: Int, h: Int) =
    x -  oX + ((y - oY) * w) + ((z - oZ) * w * h)

fun BlockPos.circularHorizonalOffset(minRange: Int, maxRange: Int): BlockPos {
    val rot = Random.nextDouble(-PI, PI)
    val x = (cos(rot) * Random.nextInt(minRange, maxRange)).roundToInt()
    val z = (sin(rot) * Random.nextInt(minRange, maxRange)).roundToInt()
    return offset(x, 0, z)
}
fun BlockPos.circularHorizonalOffset(exactRange: Int): BlockPos {
    val rot = Random.nextDouble(-PI, PI)
    val x = (cos(rot) * exactRange).roundToInt()
    val z = (sin(rot) * exactRange).roundToInt()
    return offset(x, 0, z)
}


fun BlockPos.voxelStep(direction: Vector3d, distance: Double, exitCond: ((BlockPos) -> Boolean)? = null, step: (BlockPos) -> Unit) {
    val notNullCond = exitCond != null
    fun raycast(origin: Vector3d, direction: Vector3d, distance: Double) {
        var t = 0.0
        val px = origin[0]
        val py = origin[1]
        val pz = origin[2]
        val dx = direction[0]
        val dy = direction[1]
        val dz = direction[2]
        var ix = kotlin.math.floor(px).toInt()
        var iy = kotlin.math.floor(py).toInt()
        var iz = kotlin.math.floor(pz).toInt()

        val stepx = if (dx > 0) 1 else -1
        val stepy = if (dy > 0) 1 else -1
        val stepz = if (dz > 0) 1 else -1

        // dx,dy,dz are already normalized
        val txDelta = abs(1 / dx)
        val tyDelta = abs(1 / dy)
        val tzDelta = abs(1 / dz)

        val xdist = if (stepx > 0) (ix + 1 - px) else (px - ix)
        val ydist = if (stepy > 0) (iy + 1 - py) else (py - iy)
        val zdist = if (stepz > 0) (iz + 1 - pz) else (pz - iz)

        // location of nearest voxel boundary, in units of t
        var txMax = if (txDelta < Double.POSITIVE_INFINITY)  txDelta * xdist else Double.POSITIVE_INFINITY
        var tyMax = if (tyDelta < Double.POSITIVE_INFINITY)  tyDelta * ydist else Double.POSITIVE_INFINITY
        var tzMax = if (tzDelta < Double.POSITIVE_INFINITY)  tzDelta * zdist else Double.POSITIVE_INFINITY

        // main loop along raycast vector
        while (t <= distance) {
            // advance t to next nearest voxel boundary
            if (txMax < tyMax) {
                if (txMax < tzMax) {
                    ix += stepx
                    t = txMax
                    txMax += txDelta
                } else {
                    iz += stepz
                    t = tzMax
                    tzMax += tzDelta
                }
            } else {
                if (tyMax < tzMax) {
                    iy += stepy
                    t = tyMax
                    tyMax += tyDelta
                } else {
                    iz += stepz
                    t = tzMax
                    tzMax += tzDelta
                }
            }
            val pos = BlockPos(ix, iy, iz)
            if (notNullCond && exitCond(pos)) return
            step(pos)
        }

    }
    var dx = direction[0]
    var dy = direction[1]
    var dz = direction[2]
    val ds = sqrt(dx * dx + dy * dy + dz * dz)

    if (ds == 0.0) throw RuntimeException("Can't raycast along a zero vector")
    dx /= ds
    dy /= ds
    dz /= ds
    raycast(Vector3d(x.toDouble(), y.toDouble(), z.toDouble()), Vector3d(dx, dy, dz), distance)
}
