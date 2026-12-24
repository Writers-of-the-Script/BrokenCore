package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.api.world.DepthMap
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCDataAttachments {
    @JvmField
    val DEPTH_MAP = BCReg.chunkDataAttachment("depthmap", DepthMap.Data.converter, DepthMap::Data)
}