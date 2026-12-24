package net.thebrokenscript.brokencore.impl.debug.util

import com.mojang.blaze3d.audio.SoundBuffer
import com.mojang.blaze3d.platform.VideoMode
import it.unimi.dsi.fastutil.objects.ObjectIterator
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.sounds.SoundBufferLibrary
import net.minecraft.client.sounds.SoundEngine
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ChunkMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.village.poi.PoiManager
import net.minecraft.world.entity.ai.village.poi.PoiSection
import net.minecraft.world.entity.raid.Raid
import net.minecraft.world.entity.raid.Raids
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.sendPacket
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptionEntryList
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntryList
import net.thebrokenscript.brokencore.impl.debug.info.DebugPoiInfo
import net.thebrokenscript.brokencore.impl.debug.info.DebugStructureInfo
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.mixin.devtool.*
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftDebugExt
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerPlayerDebugExt
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer
import java.util.function.Predicate
import javax.sound.sampled.AudioFormat
import kotlin.math.round


val MobCategory.debugAbbreviation: String
    get() {
        if (this == MobCategory.MONSTER) return "MO"
        if (this == MobCategory.CREATURE) return "C"
        if (this == MobCategory.AMBIENT) return "AM"
        if (this == MobCategory.AXOLOTLS) return "AX"
        if (this == MobCategory.UNDERGROUND_WATER_CREATURE) return "UWC"
        if (this == MobCategory.WATER_CREATURE) return "WC"
        if (this == MobCategory.WATER_AMBIENT) return "WA"
        if (this == MobCategory.MISC) return "MI"

        return name
    }

val MobCategory.debugName: String
    get() {
        if (this == MobCategory.MONSTER) return "Monsters"
        if (this == MobCategory.CREATURE) return "Creatures"
        if (this == MobCategory.AMBIENT) return "Ambients"
        if (this == MobCategory.AXOLOTLS) return "Axolotls"
        if (this == MobCategory.UNDERGROUND_WATER_CREATURE) return "UG Water Creatures"
        if (this == MobCategory.WATER_CREATURE) return "Water Creatures"
        if (this == MobCategory.WATER_AMBIENT) return "Water Ambients"
        if (this == MobCategory.MISC) return "Misc"

        return name
    }

val SoundEngine.soundBuffers: SoundBufferLibrary get() = (this as SoundEngineAccessor).`bc$soundBuffers`()
val SoundBufferLibrary.cache: Map<ResourceLocation, CompletableFuture<SoundBuffer>> get() = (this as SoundBufferLibraryAccessor).`bc$cache`()

fun SoundEngine.getSoundCacheDebugStats(output: SBLDebugOutput) = soundBuffers.enumerate(output)

fun SoundBufferLibrary.enumerate(output: SBLDebugOutput) {
    cache.forEach { (id, bufferFuture) ->
        val buf = bufferFuture.getNow(null)

        if (buf != null) {
            val bufAcc = buf as SoundBufferAccessor
            val data = buf.`bc$data`()
            val valid = data != null && bufAcc.`bc$hasAlBuffer`()

            if (valid) output.accountBuffer(id, data.limit(), bufAcc.`bc$format`())
        }
    }
}

interface SBLDebugOutput {
    fun accountBuffer(id: ResourceLocation, size: Int, format: AudioFormat)

    class Counter : SBLDebugOutput {
        var totalCount = 0
            private set

        var totalSize: Long = 0
            private set

        override fun accountBuffer(id: ResourceLocation, size: Int, format: AudioFormat) {
            this.totalCount++
            this.totalSize += size.toLong()
        }
    }
}

val VideoMode.refreshRateLabel: String
    get() {
        val rate = this.refreshRate

        return if (rate.toDouble() == round(rate.toDouble())) rate.toString() else String.format("%.2f", rate)
    }

val Minecraft.debugEntries: DebugScreenEntryList? get() = (this as MinecraftDebugExt).`bc$debugEntries`()
val Minecraft.debugOptions: DebugOptionEntryList? get() = (this as MinecraftDebugExt).`bc$debugOptions`()

fun ChunkPos.containsPos(pos: BlockPos) =
    pos.x >= this.minBlockX && pos.z >= this.minBlockZ && pos.x <= this.maxBlockX && pos.z <= this.maxBlockZ

val ServerPlayer.debugSubscriptions: Set<DebugSubscription<*>> get() = (this as ServerPlayerDebugExt).`bc$debugSubscriptions`()

fun ChunkMap.forEachEntityTrackedBy(player: ServerPlayer, consumer: Consumer<Entity>) {
    val iterator: ObjectIterator<*> = (this as ChunkMapAccessor).`bc$entityMap`().values.iterator()

    while (iterator.hasNext()) {
        val entity = iterator.next() as ChunkMap.TrackedEntity as TrackedEntityAccessor

        if (entity.`bc$seenBy`().contains(player.connection)) {
            consumer.accept(entity.`bc$entity`())
        }
    }
}

fun <T : CustomPacketPayload> ChunkMap.sendToTrackingPlayersFiltered(
    entity: Entity, packet: T, targetPredicate: Predicate<ServerPlayer>
) {
    (this as ChunkMapAccessor).`bc$entityMap`().get(entity.id)?.sendToTrackingPlayersFiltered(packet, targetPredicate)
}

fun <T : CustomPacketPayload> ChunkMap.TrackedEntity.sendToTrackingPlayersFiltered(
    packet: T, targetPredicate: Predicate<ServerPlayer>
) {
    for (connection in (this as TrackedEntityAccessor).`bc$seenBy`()) {
        if (targetPredicate.test(connection.player)) {
            connection.player.sendPacket(packet)
        }
    }
}

@Suppress("UNCHECKED_CAST")
fun PoiManager.getDebugPoiInfo(pos: BlockPos): DebugPoiInfo? = (this as SectionStorageAccessor<PoiSection>)
    .`bc$getOrLoad`(SectionPos.asLong(pos))
    .flatMap { it.getDebugPoiInfo(pos) }
    .orElse(null)

fun PoiSection.getDebugPoiInfo(pos: BlockPos): Optional<DebugPoiInfo> =
    (this as PoiSectionAccessor).`bc$getPoiRecord`(pos).map(::DebugPoiInfo)

fun ChunkMap.forEachReadyToSendChunk(consumer: Consumer<LevelChunk>) {
    val iterator = (this as ChunkMapAccessor).`bc$visibleChunkMap`().values.iterator()

    while (iterator.hasNext()) {
        val chunkHolder = iterator.next()
        val chunk = chunkHolder.chunkToSend

        if (chunk != null) {
            consumer.accept(chunk)
        }
    }
}

fun ChunkMap.isTrackedByAnyPlayer(entity: Entity): Boolean {
    val trackedEntity = (this as ChunkMapAccessor).`bc$entityMap`().get(entity.id)

    return trackedEntity != null && (trackedEntity as TrackedEntityAccessor).`bc$seenBy`().isNotEmpty()
}

fun Raids.getRaidCentersInChunk(chunkPos: ChunkPos): List<BlockPos> =
    (this as RaidsAccessor).`bc$raidMap`().values.map(Raid::getCenter).filter(chunkPos::containsPos).toList()

fun LevelChunk.registerDebugValues(level: ServerLevel, registration: DebugValueSource.Registration) {
    if (this.allStarts.isNotEmpty()) {
        registration.register(DebugSubscriptions.STRUCTURES) {
            val structures = mutableListOf<DebugStructureInfo>()

            for (start in this.allStarts.values) {
                val boundingBox = start.boundingBox
                val pieces = start.pieces
                val pieceInfos = ArrayList<DebugStructureInfo.Piece>(pieces.size)

                for (i in pieces.indices) {
                    val isStart = i == 0

                    pieceInfos.add(DebugStructureInfo.Piece(pieces[i].boundingBox, isStart))
                }

                structures.add(DebugStructureInfo(boundingBox, pieceInfos))
            }

            structures
        }
    }

    registration.register(DebugSubscriptions.RAIDS) { level.getRaids().getRaidCentersInChunk(this.pos) }
}

fun LevelRenderer.isSectionCompiledAndVisible(blockPos: BlockPos): Boolean {
    val viewArea = (this as LevelRendererAccessor).`bc$viewArea`() ?: return false
    val renderSection = (viewArea as ViewAreaAccessor).`bc$getRenderSectionAt`(blockPos)

    return renderSection != null && renderSection.compiled.get() !== SectionRenderDispatcher.CompiledSection.UNCOMPILED
}

fun ClientLevel?.isEntityVisible(
    entity: Entity,
    frustum: Frustum,
    camX: Double,
    camY: Double,
    camZ: Double
): Boolean {
    if (this == null) {
        return false
    } else if (MC.entityRenderDispatcher.shouldRender(
            entity, frustum, camX, camY, camZ
        ) || MC.player != null && entity.hasIndirectPassenger(MC.player!!)
    ) {
        val blockPos = entity.blockPosition()

        return isOutsideBuildHeight(blockPos.y) || MC.levelRenderer.isSectionCompiledAndVisible(blockPos)
    } else {
        return false
    }
}
