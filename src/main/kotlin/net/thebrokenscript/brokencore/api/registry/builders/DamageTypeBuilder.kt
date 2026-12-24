package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.damagesource.DamageEffects
import net.minecraft.world.damagesource.DamageScaling
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.damagesource.DeathMessageType
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

@RegistryDslMarker
open class DamageTypeBuilder(
    private val owner: BrokenReg,
    name: String,
) : SimpleBuilder<DamageTypeBuilder, DamageType>(owner, Registries.DAMAGE_TYPE, name) {
    var deathMessage: String? = null
    var deathByPlayerMessage: String? = null
    var deathByMobMessage: String? = null
    var deathByItemMessage: String? = null
    var deathMessageType: DeathMessageType = DeathMessageType.DEFAULT
    var scaling: DamageScaling = DamageScaling.ALWAYS
    var effect: DamageEffects = DamageEffects.HURT
    var exhaustion: Float = 0.1f
    var alwaysHurtsEnderDragons = false
    var instakillsArmorStands = false
    var prioritizeDeathMessage = false
    var alwaysTriggersSilverfish = false
    var avoidsGuardiansThorns = false
    var burnsArmorStands = false
    var ignoredByFrostWalker = false
    var bypassesArmor = false
    var bypassesEffects = false
    var bypassesEnchantments = false
    var bypassesInvulnerability = false
    var bypassesResistance = false
    var bypassesShield = false
    var bypassesWolfArmor = false
    var canBreakArmorStand = false
    var damagesHelmet = false
    var ignitesArmorStands = false
    var isDrowning = false
    var isExplosion = false
    var isFall = false
    var isFire = false
    var isFreezing = false
    var isLightning = false
    var isPlayerAttack = false
    var isProjectile = false
    var noAnger = false
    var noImpact = false
    var noKnockback = false
    var witchResistantTo = false
    var witherImmuneTo = false
    var bypassesTotem = false

    override fun createObject() = DamageType(name, scaling, exhaustion, effect, deathMessageType)

    protected fun createJson() = JsonObject().apply {
        addProperty("message_id", "${id.namespace}.$name")
        addProperty("exhaustion", exhaustion)
        addProperty("scaling", scaling.serializedName)
        addProperty("effects", effect.serializedName)
        addProperty("death_message_type", deathMessageType.serializedName)
    }

    override fun register() = super.register().also {
        val baseId = "death.attack.${id.namespace}.$name"
        deathMessage?.let{ parent.data.lang[baseId] = it }
        deathByMobMessage?.let{ parent.data.lang["$baseId.mob"] = it }
        deathByPlayerMessage?.let{ parent.data.lang["$baseId.player"] = it }
        deathByItemMessage?.let{ parent.data.lang["$baseId.item"] = it }

        parent.data.damageTypes.register {
            parent.data.damageTypes.accept("data/${id.namespace}/damage_type/$name.json" to createJson())
        }
    }

    override fun configure(block: DamageTypeBuilder.() -> Unit): RegistryEntry<DamageType, DamageType> {
        val type = super.configure(block)
        val t = Registries.DAMAGE_TYPE
        
        
        if (alwaysHurtsEnderDragons) owner.vanillaTag(t, "always_hurts_ender_dragons") {add(type)}
        if (instakillsArmorStands) owner.vanillaTag(t, "always_kills_armor_stands") {add(type)}
        if (prioritizeDeathMessage) owner.vanillaTag(t, "always_most_significant_fall") {add(type)}
        if (alwaysTriggersSilverfish) owner.vanillaTag(t, "always_triggers_silverfish") {add(type)}
        if (avoidsGuardiansThorns) owner.vanillaTag(t, "avoids_guardian_thorns") {add(type)}
        if (ignoredByFrostWalker) owner.vanillaTag(t, "burn_from_stepping_on") {add(type)}
        if (burnsArmorStands) owner.vanillaTag(t, "burns_armor_stands") {add(type)}
        if (bypassesArmor) owner.vanillaTag(t, "bypasses_armor") {add(type)}
        if (bypassesEffects) owner.vanillaTag(t, "bypasses_effects") {add(type)}
        if (bypassesEnchantments) owner.vanillaTag(t, "bypasses_enchantments") {add(type)}
        if (bypassesInvulnerability) owner.vanillaTag(t, "bypasses_invulnerability") {add(type)}
        if (bypassesResistance) owner.vanillaTag(t, "bypasses_resistance") {add(type)}
        if (bypassesShield) owner.vanillaTag(t, "bypasses_shield") {add(type)}
        if (bypassesWolfArmor) owner.vanillaTag(t, "bypasses_wolf_armor") {add(type)}
        if (canBreakArmorStand) owner.vanillaTag(t, "can_break_armor_stands") {add(type)}
        if (damagesHelmet) owner.vanillaTag(t, "damages_helmet") {add(type)}
        if (ignitesArmorStands) owner.vanillaTag(t, "ignites_armor_stands") {add(type)}
        if (isDrowning) owner.vanillaTag(t, "is_drowning") {add(type)}
        if (isExplosion) owner.vanillaTag(t, "is_explosion") {add(type)}
        if (isFall) owner.vanillaTag(t, "is_fall") {add(type)}
        if (isFire) owner.vanillaTag(t, "is_fire") {add(type)}
        if (isFreezing) owner.vanillaTag(t, "is_freezing") {add(type)}
        if (isLightning) owner.vanillaTag(t, "is_lightning") {add(type)}
        if (isPlayerAttack) owner.vanillaTag(t, "is_player_attack") {add(type)}
        if (isProjectile) owner.vanillaTag(t, "is_projectile") {add(type)}
        if (noAnger) owner.vanillaTag(t, "no_anger") {add(type)}
        if (noImpact) owner.vanillaTag(t, "no_impact") {add(type)}
        if (noKnockback) owner.vanillaTag(t, "no_knockback") {add(type)}
        if (witchResistantTo) owner.vanillaTag(t, "witch_resistant_to") {add(type)}
        if (witherImmuneTo) owner.vanillaTag(t, "wither_immune_to") {add(type)}
        if (bypassesTotem) owner.builtInTag(t, "bypasses_totem") {add(type)}

        return type
    }



    override fun createEntry(key: ResourceKey<DamageType>) = RegistryEntry(key)
}