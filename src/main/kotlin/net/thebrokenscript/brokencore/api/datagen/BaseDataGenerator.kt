package net.thebrokenscript.brokencore.api.datagen

import com.google.gson.JsonElement
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import kotlinx.coroutines.*
import kotlinx.coroutines.future.asCompletableFuture
import kotlinx.coroutines.future.await
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture

/**
 * A simple kotlinized data generator.
 * This uses Kotlin coroutines instead of [CompletableFuture]s to make it easier to work with.
 */
abstract class BaseDataGenerator(protected val output: PackOutput) : DataProvider {
    /**
     * The local coroutine scope to run the data generator method.
     */
    protected val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineName("DataGenerator"))

    /**
     * The existing file helper for this generator.
     */
    protected val files: ExistingFileHelper = PlatformDatagen.createFileHelper()

    /**
     * The local logger for this data generator.
     */
    protected val logger: Logger = LoggerFactory.getLogger(javaClass)

    /**
     * Overrides the native `run` method in the [DataProvider]. This is marked as final so
     * classes inheriting this can't override it.
     */
    final override fun run(cache: CachedOutput): CompletableFuture<*> =
        scope.async { generate(cache) }.asCompletableFuture()

    /**
     * The data generator entrypoint.
     */
    abstract suspend fun generate(cache: CachedOutput)

    /**
     * Overrides the native `getName` method in the [DataProvider] to by default return the class name.
     */
    override fun getName() = this::class.simpleName!!

    /**
     * Save a map of paths to JSON files to the output (this is an extension function on [CachedOutput]).
     */
    protected suspend fun CachedOutput.saveJsons(map: Map<String, JsonElement>) {
        for ((path, json) in map) {
            DataProvider.saveStable(this, json, output.outputFolder.resolve(path)).await()
        }
    }
}
