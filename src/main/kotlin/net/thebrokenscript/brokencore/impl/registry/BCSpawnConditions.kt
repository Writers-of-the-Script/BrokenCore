package net.thebrokenscript.brokencore.impl.registry

import net.thebrokenscript.brokencore.api.entity.BasicSpawnConditions
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCSpawnConditions {
    @JvmField
    val BASIC = BCReg.spawnConditions("basic", ::BasicSpawnConditions)
}
