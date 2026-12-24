package net.thebrokenscript.brokencore.neoforge.fluids

import net.neoforged.neoforge.common.SoundActions
import net.neoforged.neoforge.fluids.FluidType
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import net.thebrokenscript.brokencore.api.fluids.FluidSoundAction

object FluidMapper {
    private val cache = mutableMapOf<FluidInfo, DelegateFluidType>()

    fun fluidType(info: FluidInfo): DelegateFluidType = cache.computeIfAbsent(info, ::DelegateFluidType)

    fun toRegularProps(info: FluidInfo): FluidType.Properties =
        FluidType.Properties.create().canConvertToSource(info.canConvertToSource).apply {
            for ((k, v) in info.sounds) {
                sound(
                    when (k) {
                        FluidSoundAction.BUCKET_FILL -> SoundActions.BUCKET_FILL
                    }, v
                )
            }
        }
}
