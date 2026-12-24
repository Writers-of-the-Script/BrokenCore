package net.thebrokenscript.brokencore.api.structure_nodes.abst

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.MeshData
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.client.cutscene.editor.CutsceneEditorConstants
import net.thebrokenscript.brokencore.api.dsl.getBlockPos
import net.thebrokenscript.brokencore.api.dsl.putBlockPos
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.structure_nodes.RootStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.block.entity.StructureNodeBlockEntity
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.api.structure_nodes.util.StructureNodelet
import net.thebrokenscript.brokencore.api.util.data.VarContainer
import java.io.InvalidClassException
import kotlin.jvm.optionals.getOrNull
import kotlin.reflect.KMutableProperty0
import kotlin.reflect.KProperty

@UnfinishedApi
abstract class AbstractStructureNode(val nodePos: BlockPos) {
    val hitbox = AABB(0.25, 0.25, 0.25, 0.75, 0.75, 0.75)
    val nodelet = StructureNodelet()

    protected val linked = hashSetOf<AbstractStructureNode>()
    protected val slots = linkedMapOf<String, Pair<KMutableProperty0<*>, StructureNodeSlot<*>>>()
    protected var changed = false

    private var next: AbstractStructureNode? = null
    private var nextName: String? = null
    abstract val type: ResourceKey<StructureNodeType<*>>
    abstract val variant: Variant

    val isShape = variant == Variant.SHAPE
    val isCondition = variant == Variant.CONDITION
    val isGradient = variant == Variant.GRADIANT
    val isMath = variant == Variant.MATH
    val isDistortion = variant == Variant.DISTORTION
    val isBlockState = variant == Variant.BLOCKSTATE

    fun linkTo(node: AbstractStructureNode) {
        if (canLinkTo(node)) next = node
    }
    fun linkFrom(node: AbstractStructureNode) {
        if (canLinkFrom(node)) linked.add(node)
    }
    abstract fun toNBT(): CompoundTag
    protected open fun onLoaded() {}
    open fun requirementsMet() = true
    open fun needsShapeNodes() = false
    open fun needsBlockStateNodes() = false
    open fun needsGradientNodes() = false
    open fun needsNumbers() = false
    open fun needsGui() = true

    private val texture = BCApi.id("textures/block/white.png")
    protected fun MeshData.renderWithColor(r: Float, g: Float, b: Float, a: Float) {
        RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader)
        RenderSystem.setShaderTexture(0, texture)
        RenderSystem.enableBlend()
        RenderSystem.enableDepthTest()
        RenderSystem.disableCull()
        BufferUploader.draw(this)
        RenderSystem.disableDepthTest()
        RenderSystem.enableCull()
    }

    fun traverse(func: (node: AbstractStructureNode) -> Unit) {
        func(this)
        linked.forEach { _ -> traverse(func) }
    }

    fun renderDisplay(
        blockEntity: StructureNodeBlockEntity,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        cubeMesh: MeshData
    ) {}


    open fun renderPreview(
        blockEntity: StructureNodeBlockEntity,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        cubeMesh: MeshData
    ) {}
    abstract fun canLinkTo(node: AbstractStructureNode): Boolean
    abstract fun canLinkFrom(node: AbstractStructureNode): Boolean
    private fun traverseNotifyLoaded() {
        onLoaded()
        linked.forEach {
            it.traverseNotifyLoaded()
        }
    }
    protected fun Pair<KMutableProperty0<*>, StructureNodeSlot<*>>.evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = second.evaluate(pos, existingState, level, random)
    internal fun traverseSave(error: VarContainer<String?>, node: AbstractStructureNode = this, prev: HashSet<AbstractStructureNode> = hashSetOf()): CompoundTag? {
        if (!requirementsMet()) return null
        prev.add(node)
        val tag = CompoundTag()
        val linkedNBT = ListTag()
        tag.put("data", toNBT())
        tag.putString("type", type.location().toString())
        tag.putBlockPos("pos", nodePos)
        if (linked.isEmpty()) {
            tag.put("linked", linkedNBT)
            return tag
        }
        linked.forEach {
            if (!prev.contains(it)) {
                val data = traverseSave(error, it, prev) ?: return null
                linkedNBT.add(data)
            }
            else return null
        }
        tag.put("linked", linkedNBT)
        return tag
    }
    fun generateSlotFields() = buildList {
        for ((name, slot) in slots) {
            val newSlot = when(val initValue = slot.second.initValue) {
                is Int, is Long -> {
                    val field = CutsceneEditorConstants.createIntField()
                    val v = if (initValue is Long) field.longValue else field.intValue
                    if (v != slot.second.value) changed = true
                    field.changeCallback = {slot.second.unsafeSet(v) }
                    field.apply { w = 64; h = 24; x = 32 }
                }
                is Double, is Float -> {
                    val field = CutsceneEditorConstants.createDecimalField()
                    val v = if (initValue is Double) field.doubleValue else field.floatValue
                    if (v != slot.second.value) changed = true
                    field.changeCallback = {slot.second.unsafeSet(v)}
                    field.apply { w = 64; h = 24; x = 32 }
                }
                else -> throw InvalidClassException("No correlating field type for slot '$name'")
            }
            newSlot.previewText = name
            add(newSlot)
        }
    }
    @JvmSynthetic
    internal abstract fun getter(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Any

    @Suppress("UNCHECKED_CAST")
    protected inner class StructureNodeSlot<T : Any>(initValue: T, var name: String? = null) {
        var initValue = initValue; private set
        var value = initValue; private set
        @JvmSynthetic
        internal var getter: ((
            pos: BlockPos,
            existingState: BlockState,
            level: LevelAccessor,
            random: RandomSource
        ) -> Any)? = null

        @JvmSynthetic
        fun unsafeSet(v: Any?) {
            value = v as T
        }

        fun bind(node: AbstractStructureNode) {
            getter = node::getter
        }
        fun unbind() {getter = null}


        @JvmSynthetic
        internal fun evaluate(
            pos: BlockPos,
            existingState: BlockState,
            level: LevelAccessor,
            random: RandomSource
        ) = getter?.invoke(pos, existingState, level, random) ?: value

        operator fun <T : Any> StructureNodeSlot<T>.provideDelegate(thisRef: T, prop: KProperty<*>) {
            if (prop !is KMutableProperty0<*>) throw IllegalArgumentException("Slots must be a var")
            if (name == null) name = prop.name
            slots[prop.name] = prop to this
        }
        operator fun getValue(thisRef: Any, prop: KProperty<*>): T = value
        operator fun setValue(thisRef: Any, prop: KProperty<*>, v: T) {value = v}

    }
    protected inline fun <reified T : Any> slot(initValue: T, name: String? = null) = StructureNodeSlot(initValue, name)

    fun isSlotLinked(name: String) = slots[name]?.let { it.second.getter != null } ?: false

    companion object {
        const val INVALID_NODE_TYPE = "Invalid node data type"

        @JvmSynthetic
        internal fun traverseLoad(tag: CompoundTag, structurePos: BlockPos, level: Level, last: AbstractStructureNode? = null): AbstractStructureNode {
            val key = ResourceKey.create(BCRegistries.STRUCTURE_NODE_TYPE_KEY, ResourceLocation.parse(tag.getString("type")))
            val type = (level.holderLookup(BCRegistries.STRUCTURE_NODE_TYPE_KEY).get(key).getOrNull() ?: throw NullPointerException(
                "Unknown structure node type with value '${key.location()}'"
            )).value()
            val pos = tag.getBlockPos("pos")
            val linked = tag.getList("linked", Tag.TAG_COMPOUND.toInt())
            val data = tag.getCompound("data")
            val node = type.ctor(
                pos.offset(structurePos), data, level
            )
            linked.forEach {
                node.linked.add(traverseLoad(it as CompoundTag, structurePos, level, node))
            }
            last?.let { node.next = last }
            node.traverseNotifyLoaded()
            return node
        }
        fun load(tag: CompoundTag, structurePos: BlockPos, level: Level) =
            traverseLoad(tag, structurePos, level) as RootStructureNode


    }





    enum class Variant {
        ROOT,
        SHAPE,
        BLOCKSTATE,
        GRADIANT,
        TEMPLATE,
        MATH,
        CONDITION,
        DISTORTION
    }
}