package net.thebrokenscript.brokencore.impl.debug.util.system

enum class DeviceType {
    OTHER, INTEGRATED, DISCRETE, VIRTUAL, CPU;

    companion object {
        private val DEVICE_NAMES_THAT_IMPLY_CPU = arrayOf("mesa offscreen", "llvmpipe")
        private val DEVICE_NAMES_THAT_IMPLY_VIRTUAL = arrayOf("virtgl")

        fun guess(renderer: String, vendor: String): DeviceType {
            val renderer = renderer.lowercase()
            val vendor = vendor.lowercase()

            if (vendor.contains("intel")) {
                return if (renderer.contains("arc")) DISCRETE else INTEGRATED
            }

            if (DEVICE_NAMES_THAT_IMPLY_CPU.any(renderer::contains)) return CPU
            if (DEVICE_NAMES_THAT_IMPLY_VIRTUAL.any(renderer::contains)) return VIRTUAL

            return OTHER
        }
    }
}