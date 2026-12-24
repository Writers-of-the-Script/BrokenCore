/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.common.data

import com.google.common.collect.HashMultimap
import com.google.common.collect.Multimap
import net.thebrokenscript.brokencore.api.mixinterfaces.MinecraftExt
import net.minecraft.client.Minecraft
import net.minecraft.client.main.GameConfig
import net.minecraft.client.resources.ClientPackSource
import net.minecraft.client.resources.IndexedAssetSource
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.*
import net.minecraft.server.packs.repository.PackSource
import net.minecraft.server.packs.repository.ServerPacksSource
import net.minecraft.server.packs.resources.MultiPackResourceManager
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import org.jetbrains.annotations.ApiStatus
import org.jetbrains.annotations.VisibleForTesting
import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.*

/**
 * Enables data providers to check if other data files currently exist. The
 * instance provided during data generation utilizes the standard
 * resources (via [net.minecraft.server.packs.VanillaPackResources]), forge's resources, as well as any
 * extra resource packs passed in via the `--existing` argument,
 * or mod resources via the `--existing-mod` argument.
 */
class ExistingFileHelper {
    interface IResourceType {
        val packType: PackType
        val suffix: String
        val prefix: String
    }

    class ResourceType(override val packType: PackType, override val suffix: String, override val prefix: String) :
        IResourceType

    private val clientResources: MultiPackResourceManager
    private val serverData: MultiPackResourceManager

    /**
     * @return `true` if validation is enabled, `false` otherwise
     */
    val isEnabled: Boolean
    private var generated: Multimap<PackType, ResourceLocation> = HashMultimap.create()

    // ======= PORTING LIB END =======
    /**
     * Create a new helper. This should probably *NOT* be used by mods, as
     * the instance provided by forge is designed to be a central instance that
     * tracks existence of generated data.
     *
     *
     * Only create a new helper if you intentionally want to ignore the existence of
     * other generated files.
     *
     * @param existingPacks a collection of paths to existing packs
     * @param existingMods  a set of mod IDs for existing mods
     * @param enable        `true` if validation is enabled
     * @param assetIndex    the identifier for the asset index, generally Minecraft's current major version
     * @param assetsDir     the directory in which to find vanilla assets and indexes
     */
    constructor(
        existingPacks: Collection<Path>,
        existingMods: Set<String>,
        enable: Boolean,
        assetIndex: String?,
        assetsDir: File?
    ) {
        val candidateClientResources: MutableList<PackResources> = mutableListOf()
        val candidateServerResources: MutableList<PackResources> = mutableListOf()

        if (assetIndex != null && assetsDir != null && assetsDir.exists()) {
            candidateClientResources.add(
                ClientPackSource.createVanillaPackSource(
                    IndexedAssetSource.createIndexFs(
                        assetsDir.toPath(), assetIndex
                    )
                )
            )
        }

        candidateServerResources.add(ServerPacksSource.createVanillaPackSource())

        for (existing in existingPacks) {
            val file = existing.toFile()

            if (!file.exists()) continue

            val pack: PackResources = if (file.isDirectory()) PathPackResources(
                PackLocationInfo(
                    file.getName(), Component.empty(), PackSource.BUILT_IN, Optional.empty()
                ), file.toPath()
            ) else FilePackResources(
                PackLocationInfo(
                    file.getName(), Component.empty(), PackSource.BUILT_IN, Optional.empty()
                ), FilePackResources.SharedZipFileAccess(file), ""
            )

            candidateClientResources.add(pack)
            candidateServerResources.add(pack)
        }

        for (existingMod in existingMods) {
            if (PlatformUtil.isModLoaded(existingMod)) {
                // Only opens primary packs - overlays are not currently considered for datagen
                val name = "mod/$existingMod"

                candidateClientResources.add(
                    PlatformDatagen.createPackForMod(existingMod).openPrimary(
                        PackLocationInfo(
                            name, Component.empty(), PackSource.BUILT_IN, Optional.empty()
                        )
                    )
                )

                candidateServerResources.add(
                    PlatformDatagen.createPackForMod(existingMod).openPrimary(
                        PackLocationInfo(
                            name, Component.empty(), PackSource.BUILT_IN, Optional.empty()
                        )
                    )
                )
            }
        }

        this.clientResources = MultiPackResourceManager(PackType.CLIENT_RESOURCES, candidateClientResources)
        this.serverData = MultiPackResourceManager(PackType.SERVER_DATA, candidateServerResources)

        this.isEnabled = enable
    }

    @ApiStatus.Internal
    constructor(
        clientResources: MultiPackResourceManager, serverData: MultiPackResourceManager, enable: Boolean
    ) : this(clientResources, serverData, enable, HashMultimap.create())

    @ApiStatus.Internal
    constructor(
        clientResources: MultiPackResourceManager,
        serverData: MultiPackResourceManager,
        enable: Boolean,
        generated: Multimap<PackType, ResourceLocation>
    ) {
        this.clientResources = clientResources
        this.serverData = serverData
        this.isEnabled = enable
        this.generated = generated
    }

    private fun getManager(packType: PackType?): ResourceManager {
        return if (packType == PackType.CLIENT_RESOURCES) clientResources else serverData
    }

    private fun getLocation(base: ResourceLocation, suffix: String?, prefix: String?): ResourceLocation {
        return ResourceLocation.fromNamespaceAndPath(base.namespace, prefix + "/" + base.path + suffix)
    }

    /**
     * Check if a given resource exists in the known resource packs.
     *
     * @param loc      the complete location of the resource, e.g.
     * `"minecraft:textures/block/stone.png"`
     * @param packType the type of resources to check
     * @return `true` if the resource exists in any pack, `false`
     * otherwise
     */
    fun exists(loc: ResourceLocation, packType: PackType): Boolean {
        if (!this.isEnabled) {
            return true
        }

        return generated.get(packType).contains(loc) || getManager(packType).getResource(loc).isPresent
    }

    /**
     * Check if a given resource exists in the known resource packs. This is a
     * convenience method to avoid repeating type/prefix/suffix and instead use the
     * common definitions in [ResourceType], or a custom [IResourceType]
     * definition.
     *
     * @param loc  the base location of the resource, e.g.
     * `"minecraft:block/stone"`
     * @param type a [IResourceType] describing how to form the path to the
     * resource
     * @return `true` if the resource exists in any pack, `false`
     * otherwise
     */
    fun exists(loc: ResourceLocation, type: IResourceType) =
        exists(getLocation(loc, type.suffix, type.prefix), type.packType)

    /**
     * Check if a given resource exists in the known resource packs.
     *
     * @param loc        the base location of the resource, e.g.
     * `"minecraft:block/stone"`
     * @param packType   the type of resources to check
     * @param pathSuffix a string to append after the path, e.g. `".json"`
     * @param pathPrefix a string to append before the path, before a slash, e.g.
     * `"models"`
     * @return `true` if the resource exists in any pack, `false`
     * otherwise
     */
    fun exists(loc: ResourceLocation, packType: PackType, pathSuffix: String, pathPrefix: String) =
        exists(getLocation(loc, pathSuffix, pathPrefix), packType)

    /**
     * Track the existence of a generated file. This is a convenience method to
     * avoid repeating type/prefix/suffix and instead use the common definitions in
     * [ResourceType], or a custom [IResourceType] definition.
     *
     *
     * This should be called by data providers immediately when a new data object is
     * created, i.e. not during
     * [run][net.minecraft.data.DataProvider.run] but instead
     * when the "builder" (or whatever intermediate object) is created, such as a
     * [compat.net.neoforged.neoforge.client.model.generators.ModelBuilder].
     *
     *
     * This represents a *promise* to generate the file later, since other
     * datagen may rely on this file existing.
     *
     * @param loc  the base location of the resource, e.g.
     * `"minecraft:block/stone"`
     * @param type a [IResourceType] describing how to form the path to the
     * resource
     */
    fun trackGenerated(loc: ResourceLocation, type: IResourceType) {
        this.generated.put(type.packType, getLocation(loc, type.suffix, type.prefix))
    }

    /**
     * Track the existence of a generated file.
     *
     *
     * This should be called by data providers immediately when a new data object is
     * created, i.e. not during
     * [run][net.minecraft.data.DataProvider.run] but instead
     * when the "builder" (or whatever intermediate object) is created, such as a
     * [compat.net.neoforged.neoforge.client.model.generators.ModelBuilder].
     *
     *
     * This represents a *promise* to generate the file later, since other
     * datagen may rely on this file existing.
     *
     * @param loc        the base location of the resource, e.g.
     * `"minecraft:block/stone"`
     * @param packType   the type of resources to check
     * @param pathSuffix a string to append after the path, e.g. `".json"`
     * @param pathPrefix a string to append before the path, before a slash, e.g.
     * `"models"`
     */
    fun trackGenerated(loc: ResourceLocation, packType: PackType, pathSuffix: String, pathPrefix: String) {
        this.generated.put(packType, getLocation(loc, pathSuffix, pathPrefix))
    }

    @VisibleForTesting
    @Throws(FileNotFoundException::class)
    fun getResource(
        loc: ResourceLocation, packType: PackType, pathSuffix: String, pathPrefix: String
    ): Resource = getResource(getLocation(loc, pathSuffix, pathPrefix), packType)

    @VisibleForTesting
    @Throws(FileNotFoundException::class)
    fun getResource(loc: ResourceLocation, packType: PackType): Resource = getManager(packType).getResourceOrThrow(loc)

    @VisibleForTesting
    fun getResourceStack(loc: ResourceLocation, packType: PackType): List<Resource> =
        getManager(packType).getResourceStack(loc)

    companion object {
        // ======= PORTING LIB START =======
        const val EXISTING_RESOURCES: String = "porting_lib.datagen.existing_resources"
        const val EXISTING_MODS: String = "porting_lib.datagen.existing-mod"

        /**
         * Create a helper with existing resources provided from a JVM argument.
         * To use, a JVM argument mapping [the key][ExistingFileHelper.EXISTING_RESOURCES]
         * to the desired resource directory is required.
         */
        fun withResourcesFromArg(): ExistingFileHelper {
            val property = System.getProperty(EXISTING_RESOURCES)

            requireNotNull(property) {
                "Existing resources not specified with '$EXISTING_RESOURCES' argument"
            }

            val path = Paths.get(property)

            check(Files.isDirectory(path)) { "Path $property is not a directory or does not exist" }

            var mods = System.getProperty(EXISTING_MODS)

            if (mods == null) mods = ""

            return withResources(
                HashSet(
                    listOf(
                        *mods.split(",".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    )
                ), path
            )
        }

        /**
         * Create a helper with the provided config as the game config.
         */
        fun withConfig(config: GameConfig): ExistingFileHelper {
            return ExistingFileHelper(
                mutableListOf(), mutableSetOf(), true, config.location.assetIndex, config.location.assetDirectory
            )
        }

        /**
         * Create a helper with the provided paths being used for resources.
         */
        fun withResources(vararg paths: Path): ExistingFileHelper {
            val gameConfig = (Minecraft.getInstance() as MinecraftExt).`bc$getGameConfig`()
            return ExistingFileHelper(
                listOf(*paths), mutableSetOf(), true, gameConfig.location.assetIndex, gameConfig.location.assetDirectory
            )
        }

        /**
         * Create a helper with the provided paths being used for resources.
         */
        fun withResources(mods: Set<String>, vararg paths: Path) = withResources(
            (Minecraft.getInstance() as MinecraftExt).`bc$getGameConfig`(), mods, *paths
        )

        /**
         * Create a helper with the provided paths being used for resources.
         */
        fun withResources(gameConfig: GameConfig, mods: Set<String>, vararg paths: Path) = ExistingFileHelper(
            listOf(*paths), mods, true, gameConfig.location.assetIndex, gameConfig.location.assetDirectory
        )

        /**
         * Create a helper with the provided paths being used for resources, and custom asset indexes and asset directories.
         */
        fun withInfoAndResources(
            assetIndex: String, assetDirectory: File, mods: Set<String>, vararg paths: Path
        ) = ExistingFileHelper(listOf(*paths), mods, true, assetIndex, assetDirectory)
    }
}