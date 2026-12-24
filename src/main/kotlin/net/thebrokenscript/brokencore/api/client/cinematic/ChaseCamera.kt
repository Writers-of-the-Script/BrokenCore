package net.thebrokenscript.brokencore.api.client.cinematic

import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.thebrokenscript.brokencore.api.client.cinematic.profile.ChaseProfile
import net.thebrokenscript.brokencore.api.dsl.clientTarget
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import kotlin.math.*

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object ChaseCamera {

    private const val TWO_PI = 6.2831855f
    private const val LOS_LOST_FACTOR = 0.5f

    private val chasers = HashMap<EntityType<*>, ChaseProfile>()
    private val pending = ArrayList<Pair<() -> EntityType<*>, ChaseProfile>>()
    private var maxRange = 0f

    private var threatTarget = 0f
    private var sideTarget = 0f
    private var behindTarget = 0f
    private var profile = ChaseProfile()

    private var threat = 0f
    private var sideSm = 0f
    private var behindSm = 0f
    private var heartPhase = 0f
    private var swayPhase = 0f
    private var lastNanos = System.nanoTime()

    private var bShake = 1f
    private var bFov = 8f
    private var bPulse = 1f
    private var bLean = 1f

    private var curYaw = 0f
    private var curPitch = 0f
    private var curRoll = 0f
    private var curFov = 0f

    @JvmStatic
    internal fun register(type: () -> EntityType<*>, profile: ChaseProfile = ChaseProfile()) {
        pending += type to profile
    }

    private fun resolvePending() {
        if (pending.isEmpty()) return
        for ((supplier, chaseProfile) in pending) {
            chasers[supplier()] = chaseProfile
        }
        pending.clear()
        maxRange = chasers.values.maxOf { it.range }.coerceAtLeast(0f)
    }

    @JvmStatic
    fun isActive() = threat > 0.001f || curFov != 0f

    private fun damp(value: Float, target: Float, rate: Float, dt: Float) =
        value + (target - value) * (1f - exp(-rate * dt))

    private fun clearMotion() {
        threat = 0f
        sideSm = 0f
        behindSm = 0f
        heartPhase = 0f
        swayPhase = 0f
        curYaw = 0f
        curPitch = 0f
        curRoll = 0f
        curFov = 0f
    }

    private fun clearTargets() {
        threatTarget = 0f
        sideTarget = 0f
        behindTarget = 0f
    }

    @JvmStatic
    fun clientTick() {
        val mc = Minecraft.getInstance()
        val player = mc.player
        val level = mc.level

        if (player == null || level == null || !player.isAlive) {
            clearTargets()
            return
        }

        resolvePending()
        if (chasers.isEmpty()) {
            clearTargets()
            return
        }

        var best = 0f
        var bestProfile = profile
        var bestSide = 0f
        var bestBehind = 0f

        val mobs = level.getEntitiesOfClass(
            Mob::class.java,
            player.boundingBox.inflate(maxRange.toDouble()),
        ) {
            it.isAlive && it.type in chasers
        }

        for (mob in mobs) {
            val chaseProfile = chasers[mob.type] ?: continue
            val distance = mob.distanceTo(player)
            if (chaseProfile.range <= 0f || distance >= chaseProfile.range) continue
            if (mob.clientTarget() != player) continue

            val closeness = 1f - distance / chaseProfile.range
            val rawThreat = closeness.pow(chaseProfile.curve).coerceIn(0f, 1f)
            if (rawThreat <= best) continue

            val visibility = if (mob.hasLineOfSight(player)) 1f else LOS_LOST_FACTOR
            val visibleThreat = rawThreat * visibility
            if (visibleThreat > best) {
                best = visibleThreat
                bestProfile = chaseProfile
                val dx = mob.x - player.x
                val dz = mob.z - player.z
                val yawToMob = Math.toDegrees(atan2(-dx, dz)).toFloat()
                val relativeYaw = Math.toRadians(
                    Mth.wrapDegrees(yawToMob - player.yRot).toDouble(),
                )
                bestSide = sin(relativeYaw).toFloat()
                bestBehind = maxOf(0f, -cos(relativeYaw).toFloat())
            }
        }

        threatTarget = best
        sideTarget = bestSide
        behindTarget = bestBehind
        if (best > 0f) profile = bestProfile
    }

    @JvmStatic
    fun frame() {
        val mc = Minecraft.getInstance()
        val now = System.nanoTime()
        val dt = ((now - lastNanos) / 1e9f).coerceIn(0f, 0.1f)
        lastNanos = now

        if (mc.level == null || mc.player?.isAlive != true) {
            clearTargets()
            clearMotion()
            return
        }

        val intensity = CinematicCamera.intensity
        if (intensity <= 0f || !mc.options.cameraType.isFirstPerson) {
            clearMotion()
            return
        }
        if (mc.isPaused) return

        if (threat == 0f && threatTarget > 0f) {
            bShake = profile.shake
            bFov = profile.fov
            bPulse = profile.pulse
            bLean = profile.lean
        }

        val threatRate = if (threatTarget > threat) 2.4f else 1.5f
        threat = damp(threat, threatTarget, threatRate, dt)
        sideSm = damp(sideSm, sideTarget, 3f, dt)
        behindSm = damp(behindSm, behindTarget, 2f, dt)

        if (threatTarget == 0f && threat < 0.001f && abs(curFov) < 0.003f) {
            clearMotion()
            return
        }

        bShake = damp(bShake, profile.shake, 3f, dt)
        bFov = damp(bFov, profile.fov, 3f, dt)
        bPulse = damp(bPulse, profile.pulse, 3f, dt)
        bLean = damp(bLean, profile.lean, 3f, dt)

        heartPhase = (heartPhase + dt * Mth.lerp(threat, 0.8f, 1.5f) * TWO_PI) % TWO_PI
        swayPhase = (swayPhase + dt * 4.4f) % TWO_PI

        val beat = ((1f - cos(heartPhase)) * 0.5f).pow(3)
        val shake = threat * threat * bShake
        val pulse = threat * beat * bPulse
        val lean = sideSm * threat * bLean
        val strength = intensity.coerceIn(0f, 2f)

        val yaw = sin(swayPhase) * shake * 0.16f - lean * 0.28f
        val pitch = sin(swayPhase + 1.7f) * shake * 0.12f + pulse * 0.12f
        val roll = sin(swayPhase + 3.2f) * shake * 0.07f - lean * 0.16f
        val fov = threat * bFov * (0.18f + 0.04f * behindSm)

        curYaw = damp(curYaw, (yaw * strength).coerceIn(-0.55f, 0.55f), 10f, dt)
        curPitch = damp(curPitch, (pitch * strength).coerceIn(-0.4f, 0.4f), 10f, dt)
        curRoll = damp(curRoll, (roll * strength).coerceIn(-0.3f, 0.3f), 10f, dt)
        curFov = damp(curFov, (fov * strength).coerceIn(-0.5f, 2f), 3f, dt)
    }

    @JvmStatic fun yaw() = curYaw
    @JvmStatic fun pitch() = curPitch
    @JvmStatic fun roll() = curRoll
    @JvmStatic fun fov() = curFov
}
