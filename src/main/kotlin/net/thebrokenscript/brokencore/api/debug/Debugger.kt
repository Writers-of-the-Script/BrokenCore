package net.thebrokenscript.brokencore.api.debug

import com.google.common.util.concurrent.AtomicDouble
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.brigadier.context.CommandContext
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.commands.CommandSourceStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtIo
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.collision.OBB
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.LevelTickEvents
import net.thebrokenscript.brokencore.api.learner.util.PlayerBase
import net.thebrokenscript.brokencore.api.util.UniqueMutableList
import net.thebrokenscript.brokencore.impl.BrokenCore.LOGGER
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import org.apache.commons.io.output.ByteArrayOutputStream
import org.joml.Vector3d
import java.util.concurrent.LinkedBlockingQueue

@ForceRuntimeInit
object Debugger {
    val debuggables = UniqueMutableList<Debuggable>()
    val debuggersToAdd = LinkedBlockingQueue<Debuggable>()
    val debuggerCategories = UniqueMutableList<String>()
    val categoriesToAdd = LinkedBlockingQueue<String>()
    val enabledDebuggers = UniqueMutableList<String>()
    @Volatile var enabled = false
    @Volatile var ticks = 0
    @Volatile var subticks = 0
    @Volatile var tickspeed = 0
    var testLevel: ResourceKey<Level> = Level.OVERWORLD
    val valueNames get() = values.keys
    internal val values = hashMapOf<String, AtomicDouble>()
    private val incrementors = hashMapOf<String, Double>()

    init {
        LevelTickEvents.PRE.on {
            if (testLevel == level.dimension()) {
                tick()
            }
        }
    }

    private fun tickAll() {
        for (d in debuggables) {
            try {
                d.tickDebug()
            } catch (t: Throwable) {
                LOGGER.error("Debugger tick failed for ${d.category}", t)
            }
        }
    }

    fun tick() {
        for ((key, value) in incrementors) values[key]?.getAndAdd(value)
        if (!enabled || ticks <= 0) return
        while (debuggersToAdd.isNotEmpty()) {
            debuggables.add(debuggersToAdd.poll())
        }

        if (tickspeed <= 0) {
            while (ticks > 0) {
                ticks -= 1
                tickAll()
            }
        } else if (ticks > 0) {
            if (subticks <= 1) {
                tickAll()
                subticks = tickspeed
            }
            subticks -= 1
        }
    }

    fun render(poseStack: PoseStack, buffer: MultiBufferSource) {
        if (MC.level == null) PlayerBase.clientBaseObjectDisplay = null
        if (!enabled) return
        val ofs = Minecraft.getInstance().gameRenderer.mainCamera.position.multiply(-1.0, -1.0, -1.0)
        poseStack.pushPose()
        poseStack.translate(ofs.x, ofs.y, ofs.z) // translate pose stack to world origin (hopefully)
        PlayerBase.clientBaseObjectDisplay?.let {
            PlayerBase.clientBaseObjects[it]?.renderDebug(poseStack, buffer)
        }
        poseStack.popPose()
        while (categoriesToAdd.isNotEmpty()) {
            val next = categoriesToAdd.poll()
            debuggerCategories.add(next)
        }
        debuggables.forEach {
            if (enabledDebuggers.contains(it.category)) { // check if the debuggable's category is enabled
                poseStack.pushPose()
                poseStack.translate(ofs.x, ofs.y, ofs.z) // translate pose stack to world origin (hopefully)
                it.renderDebug(poseStack, buffer)
                poseStack.popPose()
            }
        }
    }
    @Volatile
    private var testCommandDebuggable: Debuggable? = null

    fun addIncrementor(name: String, increment: Double) {
        incrementors[name] = increment
        values[name] = AtomicDouble(0.0)
    }

    fun removeValue(name: String) {
        values.remove(name)
    }

    fun removeIncrementor(name: String) {
        if (incrementors.containsKey(name)) {
            incrementors.remove(name)
            values.remove(name)
        }
    }

    fun addValue(name: String, value: Double) {
        values[name] = AtomicDouble(value)
    }

    fun getValue(name: String) = values[name]?.get()
    fun getIncrementor(name: String) = Pair(incrementors[name], values[name]?.get())

    fun getValues(): HashMap<String, Double> {
        val map = hashMapOf<String, Double>()
        values.forEach { (string, double) ->
            map[string] = double.get()
        }
        return map
    }

    val tests = mutableMapOf(
        "room_scanner" to { ctx: CommandContext<CommandSourceStack> ->
            val server = ctx.source.server
            debuggables.toList().forEach { it.free() }

            val scanner = PlayerBase.scanAt(ctx.source.player!!.blockPosition(), ctx.source.level) { base ->
                val nbt = base.toNbt()
                val out = ByteArrayOutputStream()
                val compound = CompoundTag().apply { put("a", nbt) }
                NbtIo.writeCompressed(compound, out)
                println(out.toByteArray().contentToString())
                println(out.size())

                server.execute {
                    debuggables.toList().forEach { it.free() }
                    debuggables.clear()
                    testCommandDebuggable = PlayerBase.fromNbt(nbt)
                    testCommandDebuggable!!.debug()
                }
            }
            testCommandDebuggable = scanner
            enabled = true
            ticks = 1
            tickspeed = 1
            enabledDebuggers.add("player_base")
            scanner.debug()
        },
        "obb" to { ctx: CommandContext<CommandSourceStack> ->
            debuggables.toList().forEach { it.free() }
            val obb = OBB(AABB(ctx.source.playerOrException.blockPosition()), Vector3d(0.0,1.0,0.0).rotateZ(5f * 0.017453292519943295))
            testCommandDebuggable = obb
            enabled = true
            ticks = 1
            tickspeed = 1
            enabledDebuggers.add("obb")
            testCommandDebuggable!!.debug()
        }
    )

}