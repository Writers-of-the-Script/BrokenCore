package net.thebrokenscript.brokencore.impl.debug.gui.components

import com.google.gson.JsonElement
import com.google.gson.JsonSyntaxException
import com.mojang.datafixers.DataFixer
import com.mojang.logging.LogUtils
import com.mojang.serialization.Codec
import com.mojang.serialization.Dynamic
import com.mojang.serialization.JsonOps
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntries.getEntry
import net.thebrokenscript.brokencore.impl.debug.util.ExtraDataFixTypes
import net.thebrokenscript.brokencore.impl.debug.util.StrictJsonParser
import org.apache.commons.io.FileUtils
import org.slf4j.Logger
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.*
import java.util.List

class DebugScreenEntryList(workingDirectory: File, dataFixer: DataFixer) {
    private val allStatuses = mutableMapOf<ResourceLocation, DebugScreenEntryStatus>()
    private val currentlyEnabled = mutableListOf<ResourceLocation>()
    private var isOverlayVisible = false

    private var profile: DebugScreenProfile? = null
    private val debugProfileFile: File = File(workingDirectory, "debug-screen-profile.json")

    var currentlyEnabledVersion: Long = 0
        private set

    private val codec: Codec<SerializedOptions> = ExtraDataFixTypes.DEBUG_SCREEN_PROFILE.wrapCodec(
        SerializedOptions.CODEC, dataFixer, DEFAULT_DEBUG_PROFILE_VERSION
    )

    init {
        load()
    }

    fun load() {
        try {
            if (!debugProfileFile.isFile) {
                resetToProfile(DebugScreenProfile.DEFAULT)
                rebuildCurrentList()
                return
            }

            val data = Dynamic(
                JsonOps.INSTANCE,
                StrictJsonParser.parse(FileUtils.readFileToString(debugProfileFile, StandardCharsets.UTF_8))
            )

            val serializedOptions =
                codec
                    .parse(data)
                    .getOrThrow { error -> IOException("Could not parse debug screen profile JSON: $error") } as SerializedOptions

            if (serializedOptions.profile.isPresent) {
                resetToProfile(serializedOptions.profile.get())
            } else {
                resetStatuses(serializedOptions.custom.orElse(mapOf())!!)
                profile = null
            }
        } catch (e: IOException) {
            LOGGER.error("Couldn't read debug screen profile file {}, resetting to default", debugProfileFile, e)
            resetToProfile(DebugScreenProfile.DEFAULT)
            save()
        } catch (e: JsonSyntaxException) {
            LOGGER.error("Couldn't read debug screen profile file {}, resetting to default", debugProfileFile, e)
            resetToProfile(DebugScreenProfile.DEFAULT)
            save()
        }

        rebuildCurrentList()
    }

    private fun resetStatuses(newEntries: Map<ResourceLocation, DebugScreenEntryStatus>) {
        allStatuses.clear()
        allStatuses.putAll(newEntries)
    }

    private fun resetToProfile(profile: DebugScreenProfile) {
        this.profile = profile

        resetStatuses(DebugScreenEntries.PROFILES[profile]!!)
    }

    fun loadProfile(profile: DebugScreenProfile) {
        resetToProfile(profile)
        rebuildCurrentList()
    }

    fun getStatus(location: ResourceLocation): DebugScreenEntryStatus {
        return allStatuses.getOrDefault(location, DebugScreenEntryStatus.NEVER)
    }

    fun isCurrentlyEnabled(location: ResourceLocation): Boolean {
        return currentlyEnabled.contains(location)
    }

    fun setStatus(location: ResourceLocation, status: DebugScreenEntryStatus) {
        profile = null
        allStatuses[location] = status
        rebuildCurrentList()
        save()
    }

    fun toggleStatus(location: ResourceLocation): Boolean {
        val status = allStatuses[location]

        when (status) {
            DebugScreenEntryStatus.ALWAYS_ON -> {
                setStatus(location, DebugScreenEntryStatus.NEVER)
                return false
            }

            DebugScreenEntryStatus.IN_OVERLAY -> {
                if (isOverlayVisible) {
                    setStatus(location, DebugScreenEntryStatus.NEVER)
                    return false
                }

                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON)
                return true
            }

            DebugScreenEntryStatus.NEVER -> {
                if (isOverlayVisible) {
                    setStatus(location, DebugScreenEntryStatus.IN_OVERLAY)
                } else {
                    setStatus(location, DebugScreenEntryStatus.ALWAYS_ON)
                }

                return true
            }

            null -> {
                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON)
                return true
            }

            else -> {
                setStatus(location, DebugScreenEntryStatus.ALWAYS_ON)
                return true
            }
        }
    }

    fun getCurrentlyEnabled(): Collection<ResourceLocation> = List.copyOf(currentlyEnabled)
    fun toggleDebugOverlay() = setOverlayVisible(!isOverlayVisible)

    fun setOverlayVisible(visible: Boolean) {
        if (isOverlayVisible != visible) {
            isOverlayVisible = visible
            rebuildCurrentList()
        }
    }

    fun isOverlayVisible() = isOverlayVisible

    fun rebuildCurrentList() {
        currentlyEnabled.clear()

        val isReducedDebugInfo = Minecraft.getInstance().showOnlyReducedInfo()

        allStatuses.forEach { (key, value) ->
            if (value == DebugScreenEntryStatus.ALWAYS_ON || isOverlayVisible && value == DebugScreenEntryStatus.IN_OVERLAY) {
                val debug = getEntry(key)

                if (debug != null && debug.isAllowed(isReducedDebugInfo)) {
                    currentlyEnabled.add(key)
                }
            }
        }

        currentlyEnabled.sortWith(Comparator.naturalOrder())
        currentlyEnabledVersion++
    }

    fun isUsingProfile(profile: DebugScreenProfile?): Boolean {
        return this.profile == profile
    }

    fun save() {
        val serializedOptions = SerializedOptions(
            Optional.ofNullable(profile), if (profile == null) Optional.of(allStatuses) else Optional.empty()
        )

        try {
            FileUtils.writeStringToFile(
                debugProfileFile,
                (codec.encodeStart(JsonOps.INSTANCE, serializedOptions).getOrThrow() as JsonElement).toString(),
                StandardCharsets.UTF_8
            )
        } catch (e: IOException) {
            LOGGER.error("Failed to save debug screen profile file {}", debugProfileFile, e)
        }
    }

    private class SerializedOptions(
        val profile: Optional<DebugScreenProfile>, val custom: Optional<Map<ResourceLocation, DebugScreenEntryStatus>>
    ) {

        companion object {
            private val CUSTOM_ENTRIES_CODEC: Codec<Map<ResourceLocation, DebugScreenEntryStatus>> =
                Codec.unboundedMap(ResourceLocation.CODEC, DebugScreenEntryStatus.CODEC)

            val CODEC: Codec<SerializedOptions> = RecordCodecBuilder.create {
                it.group(
                    DebugScreenProfile.CODEC.optionalFieldOf("profile").forGetter(SerializedOptions::profile),
                    CUSTOM_ENTRIES_CODEC.optionalFieldOf("custom").forGetter(SerializedOptions::custom)
                ).apply(it, ::SerializedOptions)
            }
        }
    }

    companion object {
        private val LOGGER: Logger = LogUtils.getLogger()
        private const val DEFAULT_DEBUG_PROFILE_VERSION = 4649
    }
}