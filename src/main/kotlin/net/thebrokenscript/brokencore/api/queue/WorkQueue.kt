package net.thebrokenscript.brokencore.api.queue

import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * A work queue for tasks.
 *
 * This can accept tasks and [add] them to a queue, returning a [QueuedTask], which can be
 * canceled. The [tick] method will tick tasks.
 *
 * It's a glorified egg timer with a [ConcurrentLinkedQueue].
 */
open class WorkQueue(private val tasks: Queue<QueuedTask> = ConcurrentLinkedQueue()) :
    // i hate this warning so much - Dominik
    MutableCollection<QueuedTask> by tasks {
    @JvmOverloads
    fun add(afterTicks: Long = 0, task: () -> Unit): QueuedTask {
        return DefaultQueuedTask(afterTicks, task).also { this.add(it) }
    }

    fun tick() {
        val it = this.iterator()
        while (it.hasNext()) {
            val task = it.next()
            if (task.ready) {
                it.remove()
                task.run()
            } else {
                task.tick()
            }
        }
    }
}
