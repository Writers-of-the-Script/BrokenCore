package net.thebrokenscript.brokencore.impl.debug.gui.components

import java.util.function.Consumer

interface DebugScreenDisplayer {
    fun addPriorityLine(line: String)
    fun addToGroup(group: DebugGroup, lines: Collection<String>)
    fun addToGroup(group: DebugGroup, vararg lines: String)
    fun addFactToGroup(group: DebugGroup, name: String, builder: Consumer<DebugFact>)
    fun addToGroup(group: DebugGroup, customRenderer: DebugCustomRenderer)
}
