package net.thebrokenscript.brokencore.impl.block

import net.minecraft.core.Direction
import net.minecraft.util.StringRepresentable

enum class VerticalSlabType(private val id: String, val direction: Direction?) : StringRepresentable {
    NORTH("north", Direction.NORTH),
    SOUTH("south", Direction.SOUTH),
    WEST("west", Direction.WEST),
    EAST("east", Direction.EAST),
    DOUBLE("double", null);

    val isDouble get() = this === DOUBLE

    override fun toString() = id
    override fun getSerializedName() = id

    companion object {
        private val BY_DIRECTION = entries.mapNotNull { t -> t.direction?.let { it to t } }.toMap()

        fun from(direction: Direction): VerticalSlabType =
            BY_DIRECTION[direction] ?: throw IllegalArgumentException("Not horizontal: $direction")
    }
}
