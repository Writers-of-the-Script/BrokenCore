package net.thebrokenscript.brokencore.api.cutscene

import io.wispforest.endec.*
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.CutsceneEditorScreen
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.cutscene.nodes.CutsceneNode
import net.thebrokenscript.brokencore.api.cutscene.nodes.CutsceneNodeType
import net.thebrokenscript.brokencore.api.cutscene.nodes.CutsceneNodes
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs
import java.util.*

class CutsceneTrack<T : CutsceneNode>(
    val uuid: UUID,
    val type: CutsceneNodeType<T>,
    val nodes: MutableMap<UUID, T> = mutableMapOf(),
    val timeline: Timeline = Timeline()
) {
    val duration get() = timeline.duration

    fun addNode(): Pair<UUID, T> = type.create().let {
        val id = UUID.randomUUID()

        nodes[id] = it
        timeline.append(id)

        return id to it
    }

    fun append(node: T): UUID {
        val id = UUID.randomUUID()

        nodes[id] = node
        timeline.append(id)

        return id
    }

    @SideOnly(Side.CLIENT)
    fun setup() {
        nodes.values.forEach { it.setup() }
    }

    @SideOnly(Side.CLIENT)
    fun cleanup() {
        nodes.values.forEach { it.cleanup() }
    }

    @SideOnly(Side.CLIENT)
    fun renderPlaying(event: RenderEvents.LevelStageData, time: Float) {
        val (prePair, postPair) = timeline.getPair(time) ?: return
        val pre = prePair?.let { nodes[it.second] }
        val post = postPair?.let { nodes[it.second] }

        // TODO: Make this based on some toggle so real cutscenes don't have the preview,
        //       but people making cutscenes can still see them
        val renderPreview = MC.screen is CutsceneEditorScreen

        if (pre == null || post == null) {
            val item = pre ?: post ?: return

            if (renderPreview) item.renderPreview(event)
            else item.render(event)
            item.applyEffects()

            return
        }

        if (prePair.second == postPair.second) {
            if (renderPreview) pre.renderPreview(event)
            else pre.render(event)
            pre.applyEffects()
            return
        }

        val preTime = prePair.first
        val postTime = postPair.first
        val progress = (time - preTime) / (postTime - preTime).toFloat()
        val item = type.interpolate(progress, pre, post)

        if (renderPreview) item.renderPreview(event)
        else item.render(event)
        item.applyEffects()
    }

    @Suppress("UNCHECKED_CAST")
    fun duplicate(): CutsceneTrack<T> {
        val track = CutsceneTrack(UUID.randomUUID(), type)

        return track
    }

    companion object {
        val ENDEC: Endec<CutsceneTrack<*>> = CutsceneTrackEndec()
    }
}

@Suppress("UNCHECKED_CAST")
class CutsceneTrackEndec : StructEndec<CutsceneTrack<*>> {
    companion object {
        private fun deserializeTimeline(map: Map<Int, UUID>) = Timeline.deserialize(map)

        private val MAP_ENDEC =
            Endec.map(ExtraEndecs.UUID_ENDEC, CutsceneNodes.ENDEC).xmap({ it.toMutableMap() }, { it.toMap() })

        private val TIMELINE_ENDEC =
            Endec.map(Endec.INT, ExtraEndecs.UUID_ENDEC).xmap(::deserializeTimeline, Timeline::serialize)
    }

    override fun encodeStruct(
        ctx: SerializationContext, serializer: Serializer<*>, struct: Serializer.Struct, value: CutsceneTrack<*>
    ) {
        struct.field("type", ctx, Endec.STRING, value.type.id.toString())
        struct.field("uuid", ctx, ExtraEndecs.UUID_ENDEC, value.uuid)
        struct.field("nodes", ctx, MAP_ENDEC, value.nodes as MutableMap<UUID, CutsceneNode>)
        struct.field("timeline", ctx, TIMELINE_ENDEC, value.timeline)
    }

    override fun decodeStruct(
        ctx: SerializationContext, deserializer: Deserializer<*>, struct: Deserializer.Struct
    ): CutsceneTrack<*> {
        val typeId =
            checkNotNull(struct.field("type", ctx, Endec.STRING)) { "Failed to read field \"type\" from struct!" }

        val type =
            checkNotNull(CutsceneNodes.TYPES[ResourceLocation.parse(typeId)]) { "Failed to find cutscene node type: \"$typeId\"" }

        val uuid = checkNotNull(
            struct.field(
                "uuid", ctx, ExtraEndecs.UUID_ENDEC
            )
        ) { "Failed to read field \"uuid\" from struct!" }

        val nodes =
            checkNotNull(struct.field("nodes", ctx, MAP_ENDEC)) { "Failed to read field \"nodes\" from struct!" }

        val timeline = checkNotNull(
            struct.field(
                "timeline", ctx, TIMELINE_ENDEC
            )
        ) { "Failed to read field \"timeline\" from struct!" }

        return finalConstruct(uuid, type, nodes, timeline)
    }

    // Has to be its own function because without generics like this then the * types won't match up
    private fun <N : CutsceneNode> finalConstruct(
        uuid: UUID, ty: CutsceneNodeType<N>, map: MutableMap<UUID, CutsceneNode>, timeline: Timeline
    ): CutsceneTrack<N> = CutsceneTrack(uuid, ty, map as MutableMap<UUID, N>, timeline)
}
