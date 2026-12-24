package net.thebrokenscript.brokencore.api.queue

abstract class QueuedTask(delay: Long) {
    var delay: Long = delay
        private set

    var cancelled = false
        private set

    val ready get() = delay <= 0

    fun cancel() {
        cancelled = true
    }

    fun tick() {
        if (delay > 0) {
            delay--
        }
    }

    fun run() {
        if (!cancelled) {
            runAction()
        }
    }

    protected abstract fun runAction()
}

internal class DefaultQueuedTask(
    delay: Long,
    private val action: () -> Unit
) : QueuedTask(delay) {
    override fun runAction() {
        action()
    }
}