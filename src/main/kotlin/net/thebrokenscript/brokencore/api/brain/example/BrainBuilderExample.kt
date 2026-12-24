package net.thebrokenscript.brokencore.api.brain.example

import com.mojang.serialization.Codec
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.level.block.Blocks
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.brain.dsl.BrainBuilder
import kotlin.jvm.optionals.getOrNull

class BrainBuilderExample {
    fun test() {
        BrainBuilder<LivingEntity> {
            val spinTime = Codec.INT of BCApi.id("spinTime") // memory type
            val spanTooMuch = Codec.BOOL of BCApi.id("spanTooMuch") // memory type
            val onStone = Codec.BOOL of BCApi.id("onStone") // memory type
            val dieIfSpanTooMuch = behavior(1) {
                start { _, owner, _ -> if (spanTooMuch.get()) owner.kill() }
                require { spanTooMuch of MemoryStatus.VALUE_PRESENT }
                extraStartConditions { _, _ -> onStone.get() }
            }
            val explodeIfSpanTooMuch = behavior(1) {
                start { _, owner, _ -> if (spanTooMuch.get()) owner.kill() }
                require { spanTooMuch of MemoryStatus.VALUE_PRESENT }
                extraStartConditions { _, _ -> onStone.get() }
            }
            val tickSpinValue = behavior(1..200) {
                start { _, owner, _ ->
                    owner.setYBodyRot(0f)
                }
                tick { _, owner, _ ->
                    if (spanTooMuch.get()) doActivityIfValid("death")
                    if (spinTime.get() > 200) spanTooMuch.set(true)
                    spinTime.inc(4)
                    owner.setYBodyRot(owner.yBodyRot + 4)
                }
                canStillUse { _, _, _ -> onStone.get() }
            }
            val death = activity(BCApi.id("death")) { // can only define 1 type per layer: single, require, once, or pick
                random { // only one of (pair, once, single) can be defined in the top layer
                    single(dieIfSpanTooMuch)
                    single(explodeIfSpanTooMuch)
                    random { // allowed as it's not the top layer
                        single(explodeIfSpanTooMuch)

                    }
                }
                single(4) { // will throw an error
                    start { level, owner, gameTime ->
                        println("shouldn't run")
                    }
                }
                require {
                    // if the brain does not contain memories with the provided statuses this activity will not run
                    spinTime of MemoryStatus.VALUE_ABSENT
                    onStone of MemoryStatus.VALUE_PRESENT
                }
                forget( // memories defined here will be forgotten after the activity stops
                    spinTime,
                    onStone
                )
            }

            val spin = activity(BCApi.id("spin")) {
                single(tickSpinValue)
            }
            setDefaultActivity(spin)
            sensor(BCApi.id("checkOnStone")) {
                scanTime = 15
                tick { level, owner ->
                    val pos = owner.mainSupportingBlockPos.getOrNull()
                    onStone.set(pos != null && level.getBlockState(pos).block == Blocks.STONE)
                }
                requirements(
                    spinTime,
                    spanTooMuch,
                    onStone
                )
            }
        }
    }
}