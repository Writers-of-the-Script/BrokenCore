package net.thebrokenscript.brokencore.api.util.system

object Environ {
    val env: Map<String, String> get() = System.getenv()

    operator fun get(key: String): String? = env[key]
}
