package net.thebrokenscript.brokencore.api.platform

import com.mojang.serialization.Codec
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import java.util.*

interface PlatformRegistries {
    fun setup(reg: BrokenReg)

    fun <T> registerRegistry(registry: Registry<T>): Registry<T>
    fun <T> registerDatapackRegistry(registry: ResourceKey<Registry<T>>, codec: Codec<T>): ResourceKey<Registry<T>>
    fun <T> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T>
    fun <T> createDefaultedSyncedRegistry(key: ResourceKey<Registry<T>>, defaultKey: ResourceKey<T>): Registry<T>
    fun registerWoodType(modId: String, woodType: WoodType): WoodType
    fun registerBlockSetType(modId: String, blockSetType: BlockSetType): BlockSetType

    fun ensureRegistered() {}

    fun creativeTabBuilder(): CreativeModeTab.Builder

    private class DummyPlatformRegistries : PlatformRegistries {
        override fun setup(reg: BrokenReg) {}

        override fun <T> registerRegistry(registry: Registry<T>): Registry<T> = throw UnsupportedOperationException()
        override fun <T> registerDatapackRegistry(registry: ResourceKey<Registry<T>>, codec: Codec<T>) = throw UnsupportedOperationException()

        override fun <T> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> =
            throw UnsupportedOperationException()

        override fun <T> createDefaultedSyncedRegistry(
            key: ResourceKey<Registry<T>>, defaultKey: ResourceKey<T>
        ): Registry<T> = throw UnsupportedOperationException()

        override fun registerWoodType(
            modId: String,
            woodType: WoodType
        ) = throw UnsupportedOperationException()

        override fun registerBlockSetType(
            modId: String,
            blockSetType: BlockSetType
        ) = throw UnsupportedOperationException()

        override fun creativeTabBuilder(): CreativeModeTab.Builder = throw UnsupportedOperationException()
    }

    companion object {
        val INSTANCE: PlatformRegistries =
            if (System.getenv().containsKey("TEST_ENV")) DummyPlatformRegistries() else ServiceLoader.load(
                PlatformRegistries::class.java
            ).first()
    }
}