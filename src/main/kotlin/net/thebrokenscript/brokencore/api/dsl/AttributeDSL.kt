@file:JvmName("AttributeUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.movementSpeed: Number
    get() = 0
    set(value) = run { add(Attributes.MOVEMENT_SPEED, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.maxHealth: Number
    get() = 0
    set(value) = run { add(Attributes.MAX_HEALTH, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.armor: Number
    get() = 0
    set(value) = run { add(Attributes.ARMOR, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.attackDamage: Number
    get() = 0
    set(value) = run { add(Attributes.ATTACK_DAMAGE, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.followRange: Number
    get() = 0
    set(value) = run { add(Attributes.FOLLOW_RANGE, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.flyingSpeed: Number
    get() = 0
    set(value) = run { add(Attributes.FLYING_SPEED, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.stepHeight: Number
    get() = 0
    set(value) = run { add(Attributes.STEP_HEIGHT, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.knockbackResistance: Number
    get() = 0
    set(value) = run { add(Attributes.KNOCKBACK_RESISTANCE, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.attackKnockback: Number
    get() = 0
    set(value) = run { add(Attributes.ATTACK_KNOCKBACK, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.gravity: Number
    get() = 0
    set(value) = run { add(Attributes.GRAVITY, value.toDouble()) }

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var AttributeSupplier.Builder.entityInteractionRange: Number
    get() = 0
    set(value) = run { add(Attributes.ENTITY_INTERACTION_RANGE, value.toDouble()) }
