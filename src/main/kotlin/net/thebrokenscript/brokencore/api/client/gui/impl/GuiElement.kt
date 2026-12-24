package net.thebrokenscript.brokencore.api.client.gui.impl


interface GuiElement {
    var parent: GuiElement?
    fun forEachChild(consumer: (GuiElement) -> Unit)
    fun forEachChildInTree(consumer: (GuiElement) -> Unit)

    fun findChild(cond: (GuiElement) -> Boolean): GuiElement?
    fun childCount(): Int
    fun <T: GuiElement> addChild(child: T): T
}