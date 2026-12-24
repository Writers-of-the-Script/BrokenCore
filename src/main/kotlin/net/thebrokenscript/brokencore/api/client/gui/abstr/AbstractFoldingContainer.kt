package net.thebrokenscript.brokencore.api.client.gui.abstr

abstract class AbstractFoldingContainer : AbstractContainer() {
    var folded = false
        set(v) {
            if (v) onFold()
            else onUnfold()
            field = v
        }

    protected open fun onFold() {
        baseFold()
    }
    protected open fun onUnfold() {
        baseUnfold()
    }

    protected fun baseFold() {
        visible = false
        active = false
        forEachChildInTree {

            if (it is AbstractGuiNode2D) {
                it.active = false
                it.visible = false
            }
        }
    }

    protected fun baseUnfold() {
        visible = true
        active = true
        forEachChildInTree {
            if (it is AbstractGuiNode2D) {
                it.active = true
                it.visible = true
            }
        }
    }
}