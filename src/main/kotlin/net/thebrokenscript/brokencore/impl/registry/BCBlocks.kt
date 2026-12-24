package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.indestructible
import net.thebrokenscript.brokencore.api.structure_nodes.block.StructureNodeBlock
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCBlocks {
    @JvmField
    @UnfinishedApi
    val STRUCTURE_NODE = BCReg.block("structure_node", ::StructureNodeBlock) {
        props {
            indestructible()
        }
    }
}