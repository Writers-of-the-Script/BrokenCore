package net.thebrokenscript.brokencore.impl.debug.config

import com.google.gson.JsonElement
import com.google.gson.JsonSyntaxException
import com.mojang.datafixers.DataFixer
import com.mojang.logging.LogUtils
import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import com.mojang.serialization.JsonOps
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.thebrokenscript.brokencore.api.network.codec.EnumCodec
import net.thebrokenscript.brokencore.impl.debug.util.ExtraDataFixTypes
import net.thebrokenscript.brokencore.impl.debug.util.StrictJsonParser
import org.apache.commons.io.FileUtils
import org.slf4j.Logger
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.*

class DebugOptionEntryList(workingDirectory: File, dataFixer: DataFixer) {
    companion object {
        private val LOGGER: Logger = LogUtils.getLogger()
        private const val DEFAULT_DEBUG_PROFILE_VERSION = 1
    }

    private var profile: DebugOptionsProfile? = null
    private val profileFile: File = File(workingDirectory, "debug-renderer-profile.json")

    private val codec: Codec<SerializedOptions> =
        ExtraDataFixTypes.DEBUG_PROFILE.wrapCodec(SerializedOptions.CODEC, dataFixer, DEFAULT_DEBUG_PROFILE_VERSION)

    init {
        load()
    }

    fun load() {
        try {
            if (!profileFile.isFile) {
                resetToProfile(DebugOptionsProfile.DEFAULT)
                return
            }

            val data = Dynamic(
                JsonOps.INSTANCE,
                StrictJsonParser.parse(FileUtils.readFileToString(profileFile, StandardCharsets.UTF_8))
            )

            val serializedOptions =
                codec
                    .parse(data)
                    .getOrThrow { error -> IOException("Could not parse debug renderer profile JSON: $error") } as SerializedOptions

            if (serializedOptions.profile.isPresent) {
                resetToProfile(serializedOptions.profile.get())
            } else {
                DebugOptions.reset()

                serializedOptions.customOptions.ifPresent {
                    for ((opt, value) in it) {
                        DebugOptionsManager.set(opt, value)
                    }
                }

                serializedOptions.customStatuses.ifPresent {
                    for ((opt, value) in it) {
                        DebugOptionsManager.setStatus(opt, value)
                    }
                }

                profile = null
            }
        } catch (e: IOException) {
            LOGGER.error("Couldn't read debug profile file {}, resetting to default", profileFile, e)
            resetToProfile(DebugOptionsProfile.DEFAULT)
            save()
        } catch (e: JsonSyntaxException) {
            LOGGER.error("Couldn't read debug profile file {}, resetting to default", profileFile, e)
            resetToProfile(DebugOptionsProfile.DEFAULT)
            save()
        }
    }

    private fun resetStatuses(
        customOptions: Map<String, Boolean>,
        customStatuses: Map<String, DebugTextStatus>,
    ) {
        DebugOptionsManager.options.clear()
        DebugOptionsManager.statuses.clear()

        DebugOptionsManager.options.putAll(customOptions)
        DebugOptionsManager.statuses.putAll(customStatuses)
    }

    private fun resetToProfile(newProfile: DebugOptionsProfile) {
        profile = newProfile
        newProfile.set()
    }

    fun loadProfile(profile: DebugOptionsProfile) = resetToProfile(profile)
    fun isUsingProfile(profile: DebugOptionsProfile?): Boolean = false

    fun save() {
        val serializedOptions = SerializedOptions(
            Optional.ofNullable(profile),
            Optional.of(DebugOptionsManager.options),
            Optional.of(DebugOptionsManager.statuses),
        )

        try {
            FileUtils.writeStringToFile(
                profileFile,
                (codec.encodeStart(JsonOps.INSTANCE, serializedOptions).getOrThrow() as JsonElement).toString(),
                StandardCharsets.UTF_8
            )
        } catch (e: IOException) {
            LOGGER.error("Failed to save debug profile file {}", profileFile, e)
        }
    }

    private class SerializedOptions(
        val profile: Optional<DebugOptionsProfile>,
        val customOptions: Optional<Map<String, Boolean>>,
        val customStatuses: Optional<Map<String, DebugTextStatus>>,
    ) {
        companion object {
            private val OPTIONS_CODEC: Codec<Map<String, Boolean>> = Codec.unboundedMap(Codec.STRING, Codec.BOOL)

            private val STATUSES_CODEC: Codec<Map<String, DebugTextStatus>> =
                Codec.unboundedMap(Codec.STRING, EnumCodec(DebugTextStatus::class))

            val CODEC: Codec<SerializedOptions> = RecordCodecBuilder.create {
                it.group(
                    DebugOptionsProfile.CODEC.optionalFieldOf("profile").forGetter(SerializedOptions::profile),
                    OPTIONS_CODEC.optionalFieldOf("customOptions").forGetter(SerializedOptions::customOptions),
                    STATUSES_CODEC.optionalFieldOf("customStatuses").forGetter(SerializedOptions::customStatuses),
                ).apply(it, ::SerializedOptions)
            }
        }
    }
}