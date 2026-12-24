package net.thebrokenscript.brokencore.impl.debug.renderer

import com.google.common.collect.ImmutableMap
import net.minecraft.Util
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.server.IntegratedServer
import net.minecraft.core.SectionPos
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import java.util.concurrent.CompletableFuture
import java.util.function.Supplier

object ChunkDebugRenderer : DebugRenderer(DebugOptions.CHUNKS) {
    private const val RADIUS = 12

    private var lastUpdateTime = Double.MIN_VALUE
    private var data: ChunkData? = null

    override fun emitGizmos(
        camX: Double,
        camY: Double,
        camZ: Double,
        values: DebugValueAccess,
        frustum: Frustum,
        partialTicks: Float,
    ) {
        val time = Util.getNanos().toDouble()

        if (time - lastUpdateTime > 3.0E9) {
            lastUpdateTime = time

            val server = minecraft.singleplayerServer

            data = (if (server != null) ChunkData(server, camX, camZ) else null)
        }

        val data = data

        if (data != null) {
            val serverData = data.serverData.getNow(null)
            val y = minecraft.gameRenderer.mainCamera.position.y * 0.85

            for ((pos, value) in data.clientData) {
                var value = value

                if (serverData != null) value += serverData[pos]

                val parts = value.split("\n".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                var yOffset = 0

                for (part in parts) {
                    Gizmos.billboardText(
                        part,
                        Vec3(
                            SectionPos.sectionToBlockCoord(pos.x, 8).toDouble(),
                            y + yOffset,
                            SectionPos.sectionToBlockCoord(pos.z, 8).toDouble()
                        ),
                        TextGizmo.Style.whiteAndCentered().withScale(2.4f),
                    ).setAlwaysOnTop()

                    yOffset -= 2
                }
            }
        }
    }

    private class ChunkData(server: IntegratedServer, camX: Double, camZ: Double) {
        val clientData: Map<ChunkPos, String>
        val serverData: CompletableFuture<Map<ChunkPos, String>>

        init {
            val clientLevel = minecraft.level!!
            val dimension = clientLevel.dimension()
            val sectionX = SectionPos.posToSectionCoord(camX)
            val sectionZ = SectionPos.posToSectionCoord(camZ)
            val builder = ImmutableMap.builder<ChunkPos, String>()
            val clientChunkSource = clientLevel.chunkSource

            for (x in sectionX - RADIUS..sectionX + RADIUS) {
                for (z in sectionZ - RADIUS..sectionZ + RADIUS) {
                    val pos = ChunkPos(x, z)
                    var result = ""
                    val clientChunk = clientChunkSource.getChunk(x, z, false)

                    result += "Client: "

                    if (clientChunk == null) {
                        result += "0n/a\n"
                    } else {
                        result += if (clientChunk.isEmpty) " E" else ""
                        result += "\n"
                    }

                    builder.put(pos, result)
                }
            }

            clientData = builder.build()

            serverData = server.submit(Supplier {
                val serverLevel = server.getLevel(dimension) ?: return@Supplier ImmutableMap.of()
                val serverBuilder = ImmutableMap.builder<ChunkPos, String>()
                val serverChunkSource = serverLevel.chunkSource

                for (x in sectionX - RADIUS..sectionX + RADIUS) {
                    for (z in sectionZ - RADIUS..sectionZ + RADIUS) {
                        val posX = ChunkPos(x, z)

                        serverBuilder.put(posX, "Server: " + serverChunkSource.getChunkDebugData(posX))
                    }
                }

                serverBuilder.build()
            })
        }
    }
}