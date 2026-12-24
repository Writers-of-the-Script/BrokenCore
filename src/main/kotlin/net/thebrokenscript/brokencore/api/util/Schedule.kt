package net.thebrokenscript.brokencore.api.util

import net.thebrokenscript.brokencore.api.debug.Debugger

class Schedule(onUnscheduled: () -> Unit, vararg schedule: Pair<Int, () -> Unit>) {
    private val schedule = buildList {
        val array = buildList { this.add(onUnscheduled) }.toTypedArray()
        schedule.forEach {
            array[it.first] = it.second
        }
        addAll(array)
    }
    private var index = 0

    fun call() {
        schedule[index]
        Debugger
        index = (index + 1) % schedule.size
    }

}