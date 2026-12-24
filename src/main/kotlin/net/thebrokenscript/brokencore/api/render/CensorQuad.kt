package net.thebrokenscript.brokencore.api.render

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.worldProjectionMatrix
import net.thebrokenscript.brokencore.api.dsl.rayIntersection
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.impl.mixin.client.features.layers.RenderStateShardNameAccessor
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Vector2f
import org.joml.Vector3f
import org.joml.Vector4f
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object CensorQuad {


    fun projectPositionToScreen(vec3: Vec3, tickDelta: Float): Vector2f {
        val client = Minecraft.getInstance()
        val plr = client.player!!
        val result = Vector4f()
        val cam = client.gameRenderer.mainCamera
        val width = client.window.guiScaledWidth
        val height = client.window.guiScaledHeight
        val pPos = plr.getPosition(tickDelta).add(0.0, plr.eyeHeight.toDouble(),0.0)
        val vert = vec3.toVector3f().sub(pPos.toVector3f())
        val r = cam.rotation()
        val projMat = client.gameRenderer.getProjectionMatrix(client.options.fov().get().toDouble())
        vert.rotate(Quaternionf(-r.x, -r.y, -r.z, r.w))
        projMat.project(Vector3f(vert.x, -vert.y, vert.z), intArrayOf(0, 0, width, height), result)
        return Vector2f(result.x,  result.y)
    }
    fun projectPositionToScreen(vec3: Vector3f, tickDelta: Float = MC.timer.gameTimeDeltaTicks): Vector3f {
        val client = Minecraft.getInstance()
        val plr = client.player!!
        val result = Vector4f()
        val cam = client.gameRenderer.mainCamera
        val width = client.window.guiScaledWidth
        val height = client.window.guiScaledHeight
        val pPos = plr.getPosition(tickDelta).add(0.0, plr.eyeHeight.toDouble(),0.0)
        val vert = vec3.sub(pPos.toVector3f())
        val r = cam.rotation()
        val projMat = client.gameRenderer.getProjectionMatrix(client.options.fov().get().toDouble())
        vert.rotate(Quaternionf(-r.x, -r.y, -r.z, r.w))
        projMat.project(Vector3f(vert.x, -vert.y, vert.z), intArrayOf(0, 0, width, height), result)
        return Vector3f(result.x,  result.y, result.z)
    }


    /**
     * Width is on x-axis height is z
     * @param w width of the quad in both directions
     * @param h height of the quad in both directions
     * @param mat matrix to transform the quad with
     * @return X and Y coords of the rectangle with its size as Z and W
     */
    fun getQuadProjectedRect(w: Float, h: Float, mat: Matrix4f) = getBoundingBoxProjectedVerts(
        arrayOf(
            Vector3f(-w,0f,-h).mulPosition(mat),
            Vector3f(w,0f,-h).mulPosition(mat),
            Vector3f(w,0f,h).mulPosition(mat),
            Vector3f(-w,0f,h).mulPosition(mat),
        )
    )

    /**
     * @param box box to get the bounds of
     * @return X and Y coords of the rectangle with its size as Z and W
     */
    fun getBoundingBoxProjectedRect(box: AABB) = getBoundingBoxProjectedVerts(getBoxVerts(box))

    /**
     * @param box box to get the bounds of
     * @return X and Y coords of the rectangle with its size as Z and W
     */
    fun getBoundingBoxProjectedVerts(vertexes: Array<Vector3f>): Vector4f {
        val client = Minecraft.getInstance()
        val width = client.window.guiScaledWidth
        val height = client.window.guiScaledHeight
        val cam = client.gameRenderer.mainCamera
        var minXPos = Float.MAX_VALUE
        var minYPos = Float.MAX_VALUE
        var maxXPos = Float.MIN_VALUE
        var maxYPos = Float.MIN_VALUE
        var failCount = 0
        for (i in vertexes.indices) {
            val plr = client.player
            val vert: Vector3f = Vector3f(vertexes[i]).sub(
                cam.position.subtract(plr?.eyePosition ?: Vec3(0.0,0.0,0.0)).toVector3f().mul(1f,-1f,1f)
            )
            val screenVert = Vector4f(0f)
            val world = client.level
            if (plr != null && world != null) {
                val pPos = cam.position
                val ofs = Vec3(Vector3f(Vector3f(vert).mul(1f, -1f, 1f)).add(pPos.toVector3f()))
                val raycast =
                    world.rayIntersection(ClipContext(pPos, ofs, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, plr)) { pos, state ->
                        val types = PlatformRendering.getBlockStateRenderTypes(world, state, pos)
                        types.any {
                            val self = (it as RenderStateShardNameAccessor).`bc$renderTypeName`()
                            self == "solid" && state.isCollisionShapeFullBlock(world, pos)
                        }
                    }
                if (raycast.type != HitResult.Type.MISS) { // if it misses we know there's no obstruction for this vert
                    failCount += 1
                }
            }
            val r = cam.rotation()
            val projMat = client.worldProjectionMatrix
            vert.rotate(Quaternionf(r.x, -r.y, r.z, r.w))
            projMat.project(vert, intArrayOf(0, 0, width, height), screenVert)
            if (screenVert.z > 1) continue
            minXPos = min(minXPos, screenVert.x)
            minYPos = min(minYPos, screenVert.y)
            maxXPos = max(maxXPos, screenVert.x)
            maxYPos = max(maxYPos, screenVert.y)
        }
        if (failCount == 8) return Vector4f(0f)
        val xSize = abs(maxXPos - minXPos)
        val ySize = abs(maxYPos - minYPos)
        val pastVerticalPositive = minYPos >= height
        val pastHorizontalPositive = minXPos >= width
        val pastVerticalNegative = minYPos + (maxYPos - minYPos) <= 0
        val pastHorizontalNegative = minXPos + (maxXPos - minXPos) <= 0
        if (pastVerticalPositive || pastHorizontalPositive || pastHorizontalNegative || pastVerticalNegative) {
            return Vector4f(0f)
        }
        return Vector4f(minXPos + xSize, minYPos + ySize, xSize + min(0f, minXPos), ySize + min(0f, minYPos))
    }

    private fun getBoxVerts(box: AABB): Array<Vector3f> {
        val x = box.min(Direction.Axis.X).toFloat()
        val y =
            box.min(Direction.Axis.Y).toFloat() * -1 // negation here somehow simplifies some of the other code IDK
        val z = box.min(Direction.Axis.Z).toFloat()
        val x1 = box.max(Direction.Axis.X).toFloat()
        val y1 = box.max(Direction.Axis.Y).toFloat() * -1
        val z1 = box.max(Direction.Axis.Z).toFloat()
        return arrayOf(
            Vector3f(x, y, z),
            Vector3f(x1, y1, z1),
            Vector3f(x1, y, z),
            Vector3f(x, y1, z),
            Vector3f(x, y, z1),
            Vector3f(x1, y1, z),
            Vector3f(x, y1, z1),
            Vector3f(x1, y, z1)
        )
    }
    fun render(context: GuiGraphics, w: Float, h: Float, mat: Matrix4f, texture: ResourceLocation, snapSize: Int, padding: Int, distanceSnapScalar: Double = 64.0) {
        val coords = getQuadProjectedRect(w, h, mat)
        val center = Vector3f(0f).mulPosition(mat)
        if (coords.equals(0f,0f,0f,0f)) return
        val snapSize = (max((snapSize * ((distanceSnapScalar - center.distance(Vector3f(0f))) / distanceSnapScalar)).toInt(), 1))
        val w = coords.z.toInt() + padding + snapSize
        val h = coords.w.toInt() + padding + snapSize
        val x = step(coords.x.toInt() - w, snapSize) + (if (coords.x - w > 0) snapSize else 0)
        val y = step(coords.y.toInt() - h + (snapSize / 2), snapSize) + (if (coords.y - h > 0) snapSize else 0)
        if (x + w > 0 && y + h > 0) context.blit(
            texture,
            x,
            y,
            0f,
            0f,
            w,
            h,
            16,
            16
        )
    }
    /**
     * @param context draw context provided by gui drawing
     * @param box make sure the box is not offset by an entity's position
     * @param snapSize size of the snap grid
     * @param padding adds to the minimum size of the quad
     * @param distanceSnapScalar Scales snapSize with distance
     */
    fun render(context: GuiGraphics, box: AABB, texture: ResourceLocation, snapSize: Int, padding: Int, distanceSnapScalar: Double = 64.0) {
        val coords = getBoundingBoxProjectedRect(box)
        if (coords.equals(0f,0f,0f,0f)) return
        val snapSize = (max((snapSize * ((distanceSnapScalar - box.center.distanceTo(Vec3(0.0,0.0,0.0))) / distanceSnapScalar)).toInt(), 1))
        val w = coords.z.toInt() + padding + snapSize
        val h = coords.w.toInt() + padding + snapSize
        val x = step(coords.x.toInt() - w, snapSize) + (if (coords.x - w > 0) snapSize else 0)
        val y = step(coords.y.toInt() - h + (snapSize / 2), snapSize) + (if (coords.y - h > 0) snapSize else 0)
        if (x + w > 0 && y + h > 0) context.blit(
            texture,
            x,
            y,
            0f,
            0f,
            w,
            h,
            16,
            16
        )
    }

    private fun step(x: Int, by: Int): Int {
        return x - (x % by)
    }
}