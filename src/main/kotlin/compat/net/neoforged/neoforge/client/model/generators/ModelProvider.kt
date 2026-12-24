/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.thebrokenscript.brokencore.api.BCApi
import org.jetbrains.annotations.VisibleForTesting
import java.nio.file.Path
import java.util.concurrent.CompletableFuture

@Suppress("unused")
abstract class ModelProvider<T : ModelBuilder<T>>(
    protected val output: PackOutput,
    @JvmField protected val id: ResourceLocation,
    protected val folder: String,
    protected val factory: (ResourceLocation) -> T,
    @JvmField @VisibleForTesting val existingFileHelper: ExistingFileHelper
) : DataProvider {
    @VisibleForTesting
    val generatedModels: MutableMap<ResourceLocation, T> = mutableMapOf()

    abstract fun registerModels()

    constructor(
        output: PackOutput,
        id: ResourceLocation,
        folder: String,
        builderFromModId: (ResourceLocation, ExistingFileHelper) -> T,
        existingFileHelper: ExistingFileHelper
    ) : this(
        output, id, folder, { builderFromModId(it, existingFileHelper) }, existingFileHelper
    )

    fun getBuilder(path: String): T = generatedModels.computeIfAbsent(
        extendWithFolder(
            if (path.contains(":")) ResourceLocation.parse(path) else id.withPath(path)
        ).also {
            existingFileHelper.trackGenerated(it, MODEL)
        }, factory
    )

    @JvmOverloads
    fun getBuilder(id: ResourceLocation = this.id): T = generatedModels.computeIfAbsent(
        extendWithFolder(id).also {
            existingFileHelper.trackGenerated(it, MODEL)
        }, factory
    )

    private fun extendWithFolder(rl: ResourceLocation): ResourceLocation {
        if (rl.path.contains("/")) {
            return rl
        }

        return ResourceLocation.fromNamespaceAndPath(rl.namespace, folder + "/" + rl.path)
    }

    fun modLoc(name: String): ResourceLocation = id.withPath(name)
    fun mcLoc(name: String): ResourceLocation = ResourceLocation.parse(name)

    @JvmOverloads
    fun withExistingParent(name: String = id.path, parent: String): T = withExistingParent(name, mcLoc(parent))

    @JvmOverloads
    fun withExistingParent(name: String = id.path, parent: ResourceLocation): T =
        getBuilder(name).parent(getExistingFile(parent))

    @JvmOverloads
    fun cube(
        name: String = id.path,
        down: ResourceLocation,
        up: ResourceLocation,
        north: ResourceLocation,
        south: ResourceLocation,
        east: ResourceLocation,
        west: ResourceLocation
    ): T {
        return withExistingParent(name, "cube")
            .texture("down", down)
            .texture("up", up)
            .texture("north", north)
            .texture("south", south)
            .texture("east", east)
            .texture("west", west)
    }

    private fun singleTexture(name: String = id.path, parent: String, texture: ResourceLocation): T =
        singleTexture(name, mcLoc(parent), texture)

    @JvmOverloads
    fun singleTexture(name: String = id.path, parent: ResourceLocation, texture: ResourceLocation): T =
        singleTexture(name, parent, "texture", texture)

    private fun singleTexture(
        name: String = id.path, parent: String, textureKey: String, texture: ResourceLocation
    ): T = singleTexture(name, mcLoc(parent), textureKey, texture)

    @JvmOverloads
    fun singleTexture(
        name: String = id.path, parent: ResourceLocation, textureKey: String, texture: ResourceLocation
    ): T = withExistingParent(name, parent).texture(textureKey, texture)

    @JvmOverloads
    fun cubeAll(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/cube_all", "all", texture)

    @JvmOverloads
    fun cubeTop(name: String = id.path, side: ResourceLocation, top: ResourceLocation): T = withExistingParent(
        name, "$BLOCK_FOLDER/cube_top"
    ).texture("side", side).texture("top", top)

    private fun sideBottomTop(
        name: String = id.path, parent: String, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ): T = withExistingParent(name, parent).texture("side", side).texture("bottom", bottom).texture("top", top)

    private fun sideBottomTop(
        name: String = id.path,
        parent: ResourceLocation,
        side: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation
    ): T = withExistingParent(name, parent).texture("side", side).texture("bottom", bottom).texture("top", top)

    @JvmOverloads
    fun cubeBottomTop(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ): T = sideBottomTop(name, "$BLOCK_FOLDER/cube_bottom_top", side, bottom, top)

    @JvmOverloads
    fun cubeColumn(name: String = id.path, side: ResourceLocation, end: ResourceLocation): T = withExistingParent(
        name, "$BLOCK_FOLDER/cube_column"
    ).texture("side", side).texture("end", end)

    @JvmOverloads
    fun cubeColumnHorizontal(name: String = id.path, side: ResourceLocation, end: ResourceLocation): T =
        withExistingParent(
            name, "$BLOCK_FOLDER/cube_column_horizontal"
        ).texture("side", side).texture("end", end)

    @JvmOverloads
    fun orientableVertical(name: String = id.path, side: ResourceLocation, front: ResourceLocation): T =
        withExistingParent(
            name, "$BLOCK_FOLDER/orientable_vertical"
        ).texture("side", side).texture("front", front)

    @JvmOverloads
    fun orientableWithBottom(
        name: String = id.path,
        side: ResourceLocation,
        front: ResourceLocation,
        bottom: ResourceLocation,
        top: ResourceLocation
    ): T = withExistingParent(
        name, "$BLOCK_FOLDER/orientable_with_bottom"
    ).texture("side", side).texture("front", front).texture("bottom", bottom).texture("top", top)

    @JvmOverloads
    fun orientable(name: String = id.path, side: ResourceLocation, front: ResourceLocation, top: ResourceLocation): T =
        withExistingParent(
            name, "$BLOCK_FOLDER/orientable"
        ).texture("side", side).texture("front", front).texture("top", top)

    @JvmOverloads
    fun crop(name: String = id.path, crop: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/crop", "crop", crop)

    @JvmOverloads
    fun cross(name: String = id.path, cross: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/cross", "cross", cross)

    @JvmOverloads
    fun flowerPot(name: String = id.path, plant: ResourceLocation): T=
        singleTexture(name, "$BLOCK_FOLDER/flower_pot_cross", "plant", plant)

    @JvmOverloads
    fun stairs(name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation): T =
        sideBottomTop(name, "$BLOCK_FOLDER/stairs", side, bottom, top)

    @JvmOverloads
    fun stairsOuter(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ): T = sideBottomTop(name, "$BLOCK_FOLDER/outer_stairs", side, bottom, top)

    @JvmOverloads
    fun stairsInner(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ): T = sideBottomTop(name, "$BLOCK_FOLDER/inner_stairs", side, bottom, top)

    @JvmOverloads
    fun slab(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation = side, top: ResourceLocation = side
    ): T = sideBottomTop(name, "$BLOCK_FOLDER/slab", side, bottom, top)

    @JvmOverloads
    fun slabTop(name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation): T =
        sideBottomTop(name, "$BLOCK_FOLDER/slab_top", side, bottom, top)

    @JvmOverloads
    fun verticalSlab(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation = side, top: ResourceLocation = side
    ): T = sideBottomTop(name, BCApi.id("$BLOCK_FOLDER/vertical_slab"), side, bottom, top)

    @JvmOverloads
    fun verticalSlabRight(
        name: String = id.path, side: ResourceLocation, bottom: ResourceLocation, top: ResourceLocation
    ): T = sideBottomTop(name, BCApi.id("$BLOCK_FOLDER/vertical_slab_right"), side, bottom, top)

    @JvmOverloads
    fun button(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/button", texture)

    @JvmOverloads
    fun buttonPressed(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/button_pressed", texture)

    @JvmOverloads
    fun buttonInventory(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/button_inventory", texture)

    @JvmOverloads
    fun pressurePlate(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/pressure_plate_up", texture)

    @JvmOverloads
    fun pressurePlateDown(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/pressure_plate_down", texture)

    @JvmOverloads
    fun sign(name: String = id.path, texture: ResourceLocation): T = getBuilder(name).texture("particle", texture)

    @JvmOverloads
    fun fencePost(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/fence_post", texture)

    @JvmOverloads
    fun fenceSide(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/fence_side", texture)

    @JvmOverloads
    fun fenceInventory(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/fence_inventory", texture)

    @JvmOverloads
    fun fenceGate(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_fence_gate", texture)

    @JvmOverloads
    fun fenceGateOpen(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_fence_gate_open", texture)

    @JvmOverloads
    fun fenceGateWall(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_fence_gate_wall", texture)

    @JvmOverloads
    fun fenceGateWallOpen(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_fence_gate_wall_open", texture)

    @JvmOverloads
    fun wallPost(name: String = id.path, wall: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_wall_post", "wall", wall)

    @JvmOverloads
    fun wallSide(name: String = id.path, wall: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_wall_side", "wall", wall)

    @JvmOverloads
    fun wallSideTall(name: String = id.path, wall: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_wall_side_tall", "wall", wall)

    @JvmOverloads
    fun wallInventory(name: String = id.path, wall: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/wall_inventory", "wall", wall)

    private fun pane(name: String = id.path, parent: String, pane: ResourceLocation, edge: ResourceLocation): T =
        withExistingParent(
            name, "$BLOCK_FOLDER/$parent"
        ).texture("pane", pane).texture("edge", edge)

    @JvmOverloads
    fun panePost(name: String = id.path, pane: ResourceLocation, edge: ResourceLocation): T =
        pane(name, "template_glass_pane_post", pane, edge)

    @JvmOverloads
    fun paneSide(name: String = id.path, pane: ResourceLocation, edge: ResourceLocation): T =
        pane(name, "template_glass_pane_side", pane, edge)

    @JvmOverloads
    fun paneSideAlt(name: String = id.path, pane: ResourceLocation, edge: ResourceLocation): T =
        pane(name, "template_glass_pane_side_alt", pane, edge)

    @JvmOverloads
    fun paneNoSide(name: String = id.path, pane: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_glass_pane_noside", "pane", pane)

    @JvmOverloads
    fun paneNoSideAlt(name: String = id.path, pane: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_glass_pane_noside_alt", "pane", pane)

    private fun door(name: String = id.path, model: String, bottom: ResourceLocation, top: ResourceLocation): T =
        withExistingParent(name, "$BLOCK_FOLDER/$model").texture("bottom", bottom).texture("top", top)

    @JvmOverloads
    fun doorBottomLeft(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_bottom_left", bottom, top)

    @JvmOverloads
    fun doorBottomLeftOpen(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_bottom_left_open", bottom, top)

    @JvmOverloads
    fun doorBottomRight(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_bottom_right", bottom, top)

    @JvmOverloads
    fun doorBottomRightOpen(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_bottom_right_open", bottom, top)

    @JvmOverloads
    fun doorTopLeft(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_top_left", bottom, top)

    @JvmOverloads
    fun doorTopLeftOpen(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_top_left_open", bottom, top)

    @JvmOverloads
    fun doorTopRight(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_top_right", bottom, top)

    @JvmOverloads
    fun doorTopRightOpen(name: String = id.path, bottom: ResourceLocation, top: ResourceLocation): T =
        door(name, "door_top_right_open", bottom, top)

    @JvmOverloads
    fun trapdoorBottom(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_trapdoor_bottom", texture)

    @JvmOverloads
    fun trapdoorTop(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_trapdoor_top", texture)

    @JvmOverloads
    fun trapdoorOpen(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_trapdoor_open", texture)

    @JvmOverloads
    fun trapdoorOrientableBottom(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_orientable_trapdoor_bottom", texture)

    @JvmOverloads
    fun trapdoorOrientableTop(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_orientable_trapdoor_top", texture)

    @JvmOverloads
    fun trapdoorOrientableOpen(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_orientable_trapdoor_open", texture)

    @JvmOverloads
    fun torch(name: String = id.path, torch: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_torch", "torch", torch)

    @JvmOverloads
    fun torchWall(name: String = id.path, torch: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/template_torch_wall", "torch", torch)

    @JvmOverloads
    fun carpet(name: String = id.path, wool: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/carpet", "wool", wool)

    @JvmOverloads
    fun leaves(name: String = id.path, texture: ResourceLocation): T =
        singleTexture(name, "$BLOCK_FOLDER/leaves", "all", texture)

    /**
     * {@return a model builder that's not directly saved to disk. Meant for use in custom model loaders.}
     */
    fun nested(): T = factory(ResourceLocation.fromNamespaceAndPath("dummy", "dummy"))

    fun getExistingFile(path: ResourceLocation): ModelFile.ExistingModelFile =
        ModelFile.ExistingModelFile(extendWithFolder(path), existingFileHelper).also {
            if (it.location.namespace != BCApi.MOD_ID) // otherwise our model files won't be found in devenv
                it.assertExistence()
        }

    fun clear() = generatedModels.clear()

    override fun run(cache: CachedOutput): CompletableFuture<*> {
        clear()
        registerModels()
        return generateAll(cache)
    }

    fun getJsons(): Map<String, JsonElement> =
        mapOf(*generatedModels.values.map { getStringPath(it) to it.toJson() }.toTypedArray())

    fun generateAll(cache: CachedOutput): CompletableFuture<*> {
        val futures = arrayOfNulls<CompletableFuture<*>>(generatedModels.size)
        var i = 0

        for (model in generatedModels.values) {
            futures[i++] = DataProvider.saveStable(cache, model.toJson(), getPath(model))
        }

        return CompletableFuture.allOf(*futures)
    }

    protected fun getPath(model: T): Path = output
        .getOutputFolder(PackOutput.Target.RESOURCE_PACK)
        .resolve(model.location.namespace)
        .resolve("models")
        .resolve(model.location.path + ".json")

    protected fun getStringPath(model: T): String =
        "assets/${model.location.namespace}/models/${model.location.path}.json"

    companion object {
        const val BLOCK_FOLDER: String = "block"
        const val ITEM_FOLDER: String = "item"

        @JvmField
        val TEXTURE: ExistingFileHelper.ResourceType =
            ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".png", "textures")

        @JvmField
        val MODEL: ExistingFileHelper.ResourceType =
            ExistingFileHelper.ResourceType(PackType.CLIENT_RESOURCES, ".json", "models")

        @JvmField
        val MODEL_WITH_EXTENSION: ExistingFileHelper.ResourceType = ExistingFileHelper.ResourceType(
            PackType.CLIENT_RESOURCES, "", "models"
        )

        private val GSON: Gson = GsonBuilder().setPrettyPrinting().create()
    }
}
