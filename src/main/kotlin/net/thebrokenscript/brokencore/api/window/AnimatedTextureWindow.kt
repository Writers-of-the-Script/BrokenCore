package net.thebrokenscript.brokencore.api.window

import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.resource.TexAnimDef
import net.thebrokenscript.brokencore.api.dsl.decodeJsonStringOrThrow
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import org.joml.Vector4i
import java.awt.Graphics2D

open class AnimatedTextureWindow(path: ResourceLocation) : TextureWindow(path) {
    private val mc = Minecraft.getInstance()
    private val resources = mc.resourceManager
    private val animDef: TexAnimDef
    protected var runningTime = 0

    init {
        val cleanedPath = path.withPath(path.path.removePrefix("assets/${path.namespace}/"))

        val rawDef = resources.getResourceOrThrow(cleanedPath.withSuffix(".anim.json"))
        val defText = rawDef.openAsReader().readText()
        val def = TexAnimDef.ENDEC.decodeJsonStringOrThrow(defText)

        animDef = def

        w = animDef.frameWidth
        h = animDef.frameHeight

        runningTime = 0
        toTick.add(this)
        update()
    }


    override fun dispose() {
        toTick.remove(this)
        super.dispose()
    }

    override fun onPaint(graphics2D: Graphics2D) {
        uv = Vector4i(
            animDef.frameU(runningTime),
            animDef.frameV(runningTime),
            animDef.frameU(runningTime) + animDef.frameWidth,
            animDef.frameV(runningTime) + animDef.frameHeight
        )
        super.onPaint(graphics2D)
        if (runningTime >= animDef.duration) runningTime = 0
        runningTime++
    }

    @ForceRuntimeInit
    companion object {
        private val toTick = HashSet<AnimatedTextureWindow>()

        init {
            ClientEvents.INACTIVE_TICK_END.on {
                tick()
            }
        }

        fun tick() {
            toTick.forEach {
                it.update()
            }
        }
    }
}