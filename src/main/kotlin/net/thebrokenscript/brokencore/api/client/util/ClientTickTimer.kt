package net.thebrokenscript.brokencore.api.client.util

import net.minecraft.client.Minecraft
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import kotlin.math.roundToInt

class ClientTickTimer {
    private var ticks = 0
    private var endTime = 0
    private val onTickFuncs = ArrayList<(Int, Float, Minecraft) -> Unit>()
    private val onEndFuncs = ArrayList<(Minecraft) -> Unit>()
    private var started = false

    @JvmField
    var loop: Boolean = false
    private var freed = false

    fun free() {
        TO_REMOVE.add(this)
        freed = true
    }

    fun start(seconds: Double, onEnd: (Minecraft) -> Unit): ClientTickTimer {
        started = true
        this.endTime = (seconds * 20).roundToInt()
        ticks = 0
        onEndFuncs.add(onEnd)
        return this
    }

    fun start(seconds: Float, onEnd: (Minecraft) -> Unit): ClientTickTimer {
        started = true
        this.endTime = (seconds * 20).roundToInt()
        ticks = 0
        onEndFuncs.add(onEnd)
        return this
    }

    fun start(endTime: Int, onEnd: (Minecraft) -> Unit): ClientTickTimer {
        started = true
        this.endTime = endTime
        ticks = 0
        onEndFuncs.add(onEnd)
        return this
    }

    fun start(seconds: Double): ClientTickTimer {
        started = true
        this.endTime = (seconds * 20).roundToInt()
        ticks = 0
        return this
    }

    fun start(seconds: Float): ClientTickTimer {
        started = true
        this.endTime = (seconds * 20).roundToInt()
        ticks = 0
        return this
    }

    fun start(endTime: Int): ClientTickTimer {
        started = true
        this.endTime = endTime
        ticks = 0
        return this
    }

    private var delta = 0f

    init {
        TO_ADD.add(this)
    }

    fun then(ticks: Int, runnable: (Minecraft) -> Unit): ClientTickTimer {
        val timer = ClientTickTimer()
        timer.doOnEnd { server: Minecraft ->
            runnable(server)
            timer.free()
        }
        doOnEnd { _: Minecraft -> timer.start(ticks) }
        return timer
    }

    fun then(seconds: Float, runnable: (Minecraft) -> Unit): ClientTickTimer {
        val timer = ClientTickTimer()
        timer.doOnEnd { server: Minecraft ->
            runnable(server)
            timer.free()
        }
        doOnEnd { _: Minecraft -> timer.start(seconds) }
        return timer
    }

    fun tick(client: Minecraft) {
        if (client.isPaused) return
        if (freed) {
            free()
        }
        if (started && !freed) {
            if (delta >= 1) {
                delta = 0f
            }
            if (ticks < endTime) {
                for (func in onTickFuncs) {
                    func(ticks, getDelta(), client)
                }
                ticks += 1
            } else {
                for (runnable in onEndFuncs) {
                    runnable(client)
                }
                if (loop) {
                    start(endTime)
                } else {
                    started = false
                }
            }
        }
    }

    fun doOnTick(tickSupplier: (Int, Float, Minecraft) -> Unit): ClientTickTimer {
        onTickFuncs.add(tickSupplier)
        return this
    }

    fun clearEndFuncs() {
        onEndFuncs.clear()
    }

    fun doOnEnd(runnable: (Minecraft) -> Unit): ClientTickTimer {
        onEndFuncs.add(runnable)
        return this
    }

    val timeLeft: Float
        get() = ticks + MC.timer.getGameTimeDeltaPartialTick(true)

    val waitTicks: Float
        get() = endTime.toFloat()

    val waitTime: Float
        get() = endTime / 20f

    fun getDelta() = if (endTime <= 0) 0f else ticks.toFloat() / endTime

    @ForceRuntimeInit
    internal companion object {
        internal val TIMERS = mutableListOf<ClientTickTimer>()
        internal val TO_REMOVE = mutableListOf<ClientTickTimer>()
        internal val TO_ADD = mutableListOf<ClientTickTimer>()

        init {
            ClientEvents.INACTIVE_TICK_END.on {
                TIMERS.forEach {
                    it.tick(MC)
                }

                TO_ADD.forEach {
                    TIMERS.add(it)
                }

                TO_REMOVE.forEach {
                    TIMERS.remove(it)
                }

                TO_REMOVE.clear()
                TO_ADD.clear()
            }
        }
    }
}
