package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.client.renderer.block.StructureNodeRenderer
import net.thebrokenscript.brokencore.api.structure_nodes.block.entity.StructureNodeBlockEntity
import net.thebrokenscript.brokencore.impl.registry.BCBlocks.STRUCTURE_NODE

object BCBlockEntities {
    @JvmField
    @UnfinishedApi
    val STRUCTURE_NODE_BLOCK_ENTITY = BCReg.blockEntity("structure_node", ::StructureNodeBlockEntity) {
        validBlocks += STRUCTURE_NODE
        renderer = { { _ -> StructureNodeRenderer() } }
    }
}