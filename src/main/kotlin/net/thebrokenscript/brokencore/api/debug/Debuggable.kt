package net.thebrokenscript.brokencore.api.debug

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource

/**
 * Interface for easily creating debuggable behaviors and debug renderers.
 *
 * To start debugging call [debug]
 */
interface Debuggable {

    /**
     * Category name for the command `/bc debugger toggle <category>`
     */
    val category: String


    fun tickDebug()
    /**
     * Called from the head of [Minecraft's debug render method][net.minecraft.client.renderer.LevelRenderer.renderDebug].
     * @param poseStack starts translated to world origin.
     */
    fun renderDebug(poseStack: PoseStack, buffer: MultiBufferSource)
    /**
     * Must be called to start debugging your implementation will NOT function otherwise,
     *
     * Subsequent calls and calls made while debugging is not enabled will do nothing
     */
    fun debug() {
        if (Debugger.enabled) {
            Debugger.debuggersToAdd.offer(this)
            Debugger.categoriesToAdd.offer(category) // automatically handles duplicates
        }
    }

    /**
     * Call when a debuggable will no longer be used to prevent potential performance problems.
     *
     * You won't need to manage this when debugging is disabled though.
     */
    fun free() = Debugger.debuggables.remove(this)

}