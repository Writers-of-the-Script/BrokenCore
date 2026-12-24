package net.thebrokenscript.brokencore.api.util.data

class DirtyDefaultedMap<T, E>(default: (T) -> E) : DefaultedMap<T, E>(default) {
    private var dirty = false

    val isDirty get() = dirty

    override fun put(key: T, value: E): E? {
        if (this.containsKey(key) && this[key] != value) dirty = true

        return super.put(key, value)
    }

    override fun putAll(from: Map<out T, E>) {
        for ((k, v) in from) {
            if (this[k] != v) {
                dirty = true
                break
            }
        }

        super.putAll(from)
    }

    override fun clear() {
        if (isNotEmpty()) dirty = true

        super.clear()
    }

    override fun remove(key: T): E? {
        if (containsKey(key)) dirty = true

        return super.remove(key)
    }

    fun checkDirty(): Boolean {
        val prev = dirty
        dirty = false
        return prev
    }
}