package net.thebrokenscript.brokencore.impl.debug.util

import net.minecraft.client.renderer.culling.Frustum
import net.thebrokenscript.brokencore.impl.mixin.devtool.FrustumAccessor
import org.joml.Matrix4f
import org.joml.Vector4f

fun Frustum.getFrustumPoints(): Array<Vector4f> {
    val frustumPoints = arrayOf(
        Vector4f(-1.0f, -1.0f, -1.0f, 1.0f),
        Vector4f(1.0f, -1.0f, -1.0f, 1.0f),
        Vector4f(1.0f, 1.0f, -1.0f, 1.0f),
        Vector4f(-1.0f, 1.0f, -1.0f, 1.0f),
        Vector4f(-1.0f, -1.0f, 1.0f, 1.0f),
        Vector4f(1.0f, -1.0f, 1.0f, 1.0f),
        Vector4f(1.0f, 1.0f, 1.0f, 1.0f),
        Vector4f(-1.0f, 1.0f, 1.0f, 1.0f)
    )

    val clipToWorldMatrix = (this as FrustumAccessor).`bc$matrix`().invert(Matrix4f())

    for (i in 0..7) {
        clipToWorldMatrix.transform(frustumPoints[i])
        frustumPoints[i].div(frustumPoints[i].w())
    }

    return frustumPoints
}
