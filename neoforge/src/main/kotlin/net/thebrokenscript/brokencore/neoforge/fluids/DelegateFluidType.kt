package net.thebrokenscript.brokencore.neoforge.fluids

import net.minecraft.core.BlockPos
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.material.FluidState
import net.neoforged.neoforge.common.SoundAction
import net.neoforged.neoforge.common.SoundActions
import net.neoforged.neoforge.fluids.FluidType
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import net.thebrokenscript.brokencore.api.fluids.FluidSoundAction

class DelegateFluidType(private val info: FluidInfo) : FluidType(FluidMapper.toRegularProps(info)) {
    override fun canConvertToSource(state: FluidState, reader: LevelReader, pos: BlockPos) =
        info.canConvertToSource(state, reader, pos)

    override fun getSound(action: SoundAction) = when (action) {
        SoundActions.BUCKET_FILL -> info.getSound(FluidSoundAction.BUCKET_FILL)
        else -> super.getSound(action)
    }
}