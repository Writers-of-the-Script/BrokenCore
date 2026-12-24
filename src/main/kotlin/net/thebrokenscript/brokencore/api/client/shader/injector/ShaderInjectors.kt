package net.thebrokenscript.brokencore.api.client.shader.injector

import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import java.util.function.Consumer

@SideOnly(Side.CLIENT)
@ForceRuntimeInit
object ShaderInjectors {
    @JvmSynthetic
    internal val coreFragmentInjectors = LinkedHashMap<String, CoreShaderInjector>()
    @JvmSynthetic
    internal val coreVertexInjectors = LinkedHashMap<String, CoreShaderInjector>()



    @JvmStatic
    fun forEachCoreFragmentInjector(func: Consumer<CoreShaderInjector>) {
        coreFragmentInjectors.forEach {
            func.accept(it.value)
        }
    }
    @JvmStatic
    fun forEachCoreVertexInjector(func: Consumer<CoreShaderInjector>) {
        coreVertexInjectors.forEach {
            func.accept(it.value)
        }
    }
    @JvmStatic
    fun getCoreVertex(name: String) = coreVertexInjectors[name]
    @JvmStatic
    fun getCoreFragment(name: String) = coreFragmentInjectors[name]



}