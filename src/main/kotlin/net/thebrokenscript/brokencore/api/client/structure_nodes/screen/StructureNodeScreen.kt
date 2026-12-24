package net.thebrokenscript.brokencore.api.client.structure_nodes.screen

import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.client.gui.container.VBoxContainer
import net.thebrokenscript.brokencore.api.client.gui.util.HierarchyScreen
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode

@UnfinishedApi
class StructureNodeScreen<T: StructureNodeScreen<T>>(node: AbstractStructureNode) : HierarchyScreen() {
    init {
        addChild(CutsceneEditorConstants.createScrollContainer().apply { addChild(
            VBoxContainer().apply {
                for (slot in node.generateSlotFields()) addChild(slot)
            }
        )}).apply { w = 128; h = 256; center() }
    }
}