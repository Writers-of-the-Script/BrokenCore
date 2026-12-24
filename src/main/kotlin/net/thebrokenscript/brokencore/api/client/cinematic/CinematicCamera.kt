package net.thebrokenscript.brokencore.api.client.cinematic

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.player.AbstractClientPlayer
import net.minecraft.resources.ResourceKey
import net.minecraft.util.Mth
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.client.cinematic.profile.CameraProfile
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.event.EventListener
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.ClientEvents
import net.thebrokenscript.brokencore.api.registry.handlers.ClientPlayerAnimationHandler
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

@ForceRuntimeInit
@SideOnly(Side.CLIENT)
object CinematicCamera {

    private val profiles = HashMap<ResourceKey<Level>, CameraProfile>()

    @Volatile
    private var forceBodyVisible = false

    private var bodyVisibilityListener: EventListener? = null

    @JvmField var intensity = 1f
    @JvmField var renderingGuiPlayer = false

    private var weight = 0f
    private var active = CameraProfile.NONE
    private var lastNanos = System.nanoTime()
    private var trauma = 0f
    private var fallAmt = 0f
    private var airSpeed = 0f
    private var wasOnGround = true
    private var landKick = 0f
    private var forwardSm = 0f
    private var strafeSm = 0f
    private var groundSm = 0f

    private var curYaw = 0f
    private var curPitch = 0f
    private var curRoll = 0f
    private var curFov = 0f

    internal fun register(dim: ResourceKey<Level>, profile: CameraProfile) {
        profiles[dim] = profile
    }

    internal fun registerCameraEvents() {
        if (bodyVisibilityListener == null) {
            bodyVisibilityListener = ClientEvents.CINEMATIC_BODY_VISIBILITY.on {
                forceBodyVisible = visible
            }
        }
    }

    @JvmStatic fun getActive() = active
    @JvmStatic fun isActive() = active !== CameraProfile.NONE

    fun addTrauma(amount: Float) {
        trauma = (trauma + amount).coerceIn(0f, 1f)
    }

    private fun approach(value: Float, target: Float, step: Float) =
        if (value < target) minOf(value + step, target) else maxOf(value - step, target)

    private fun damp(value: Float, target: Float, rate: Float, dt: Float) =
        value + (target - value) * (1f - exp(-rate * dt))

    private fun smooth01(value: Float): Float {
        val x = value.coerceIn(0f, 1f)
        return x * x * (3f - 2f * x)
    }

    private fun sway(time: Double, seed: Double): Float =
        ((sin(time + seed) + 0.35 * sin(time * 1.57 + seed * 2.1)) / 1.35).toFloat()

    private fun ambientSway(phase: Double, offset: Double, irregularity: Float): Float {
        val drift = sin(phase + offset)
        val unevenDrift = 0.65 * sin(phase * 0.68 + offset * 1.7) +
            0.35 * sin(phase * 1.83 + offset * 2.3)
        return (drift + (unevenDrift - drift) * irregularity).toFloat()
    }

    private fun clearOffsets() {
        curYaw = 0f
        curPitch = 0f
        curRoll = 0f
        curFov = 0f
    }

    private fun reset() {
        weight = 0f
        active = CameraProfile.NONE
        trauma = 0f
        fallAmt = 0f
        airSpeed = 0f
        wasOnGround = true
        landKick = 0f
        forwardSm = 0f
        strafeSm = 0f
        groundSm = 0f
        clearOffsets()
    }

    @JvmStatic
    fun frame(partialTick: Float) {
        val mc = Minecraft.getInstance()
        val level = mc.level
        val player = mc.player
        val now = System.nanoTime()
        val dt = ((now - lastNanos) / 1e9f).coerceIn(0f, 0.1f)
        lastNanos = now

        if (level == null || player == null) {
            reset()
            return
        }

        if (intensity <= 0f || !mc.options.cameraType.isFirstPerson) {
            reset()
            return
        }
        if (mc.isPaused) return

        val target = profiles[level.dimension()] ?: CameraProfile.NONE
        if (target !== active) {
            weight = approach(weight, 0f, dt * 1.5f)
            if (weight == 0f) active = target
        } else {
            val targetWeight = if (isActive()) 1f else 0f
            weight = approach(weight, targetWeight, dt * 1.5f)
        }

        val velocity = player.deltaMovement
        val onGround = player.onGround()
        val freeFall = !onGround && !player.isFallFlying && !player.abilities.flying &&
            !player.isInWater && !player.onClimbable() && !player.isPassenger

        trauma = approach(trauma, 0f, dt * 0.9f)
        landKick = damp(landKick, 0f, 6f, dt)

        var fallTarget = 0f
        if (freeFall) {
            val downSpeed = -velocity.y.toFloat()
            airSpeed = maxOf(airSpeed, downSpeed)
            if (player.fallDistance > 2.5f) {
                fallTarget = smooth01((downSpeed - 0.6f) / 1.9f)
            }
        } else {
            if (onGround && !wasOnGround && airSpeed > 0.7f) {
                val impact = smooth01((airSpeed - 0.7f) / 2.1f)
                landKick = maxOf(landKick, impact)
                if (active.fall > 0f) addTrauma(impact * 0.2f)
            }
            airSpeed = 0f
        }
        wasOnGround = onGround
        fallAmt = damp(fallAmt, fallTarget, if (fallTarget > fallAmt) 2f else 4f, dt)

        val walking = onGround && !player.isPassenger && !player.abilities.flying
        val yawRadians = Math.toRadians(player.yRot.toDouble())
        val forward = (-sin(yawRadians) * velocity.x + cos(yawRadians) * velocity.z).toFloat()
        val strafe = (-cos(yawRadians) * velocity.x - sin(yawRadians) * velocity.z).toFloat()
        forwardSm = damp(forwardSm, forward, 5f, dt)
        strafeSm = damp(strafeSm, strafe, 5f, dt)
        groundSm = damp(groundSm, if (walking) 1f else 0f, 8f, dt)
        val blend = smooth01(weight)
        val movement = (active.move * blend).coerceIn(0f, 1f) * groundSm
        val strength = intensity.coerceIn(0f, 2f)

        val seconds = (level.gameTime.toDouble() + partialTick) / 20.0
        val ambientSpeed = active.speed.coerceIn(0f, 2f)
        val ambientPhase = seconds * ambientSpeed
        val irregularity = active.swayIrregularity.coerceIn(0f, 1f)
        val swayWeight = if (ambientSpeed > 0f) blend else 0f
        val shakeTime = seconds * 7.0
        val shake = trauma * trauma
        val fall = fallAmt * (active.fall * blend).coerceIn(0f, 1f)
        val landing = landKick * (active.fall * blend).coerceIn(0f, 1f)
        val forwardLean = (forwardSm / 0.28f).coerceIn(-1f, 1f)
        val strafeLean = (strafeSm / 0.115f).coerceIn(-1.15f, 1.15f)

        val yaw = ambientSway(ambientPhase, 0.3, irregularity) * active.yaw * swayWeight +
            sway(shakeTime, 0.9) * shake * 0.32f
        val pitch = ambientSway(ambientPhase * 0.84, 2.1, irregularity) * active.pitch * swayWeight +
            sway(shakeTime, 2.8) * shake * 0.28f +
            fall * 0.45f + landing * 0.55f + forwardLean * movement * 0.12f
        val ambientRoll =
            ambientSway(ambientPhase * 0.63, 3.8, irregularity) * active.roll * swayWeight +
                sway(shakeTime, 4.7) * shake * 0.14f

        val strafeRoll = -strafeLean * movement * 0.95f
        val rollTarget = (
            (ambientRoll * strength).coerceIn(-0.42f, 0.42f) + strafeRoll * strength
            ).coerceIn(-1.35f, 1.35f)

        val fov = sway(ambientPhase * 0.85, 5.2) * active.fov * blend * 0.06f + fall * 1.1f

        curYaw = damp(curYaw, (yaw * strength).coerceIn(-1.15f, 1.15f), 12f, dt)
        curPitch = damp(curPitch, (pitch * strength).coerceIn(-1.1f, 1.1f), 12f, dt)
        curRoll = damp(curRoll, rollTarget, 12f, dt)
        curFov = damp(curFov, (fov * strength).coerceIn(-0.45f, 1.5f), 4f, dt)
    }

    @JvmStatic
    fun replacesViewBob(): Boolean {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return false
        return mc.cameraEntity === player &&
            mc.options.cameraType.isFirstPerson &&
            isActive() &&
            active.move > 0f &&
            intensity > 0f
    }

    @JvmStatic
    fun applyViewBob(poseStack: PoseStack, partialTick: Float, hand: Boolean) {
        val player = Minecraft.getInstance().player ?: return
        val walkDistance = Mth.lerp(partialTick, player.walkDistO, player.walkDist)
        val vanillaBob = Mth.lerp(partialTick, player.oBob, player.bob)
        val phase = -walkDistance * Mth.PI
        val side = Mth.sin(phase)
        val lift = Mth.cos(phase)
        val pitchLift = Mth.cos(phase - 0.18f)
        val movement = (active.move * intensity).coerceIn(0f, 2f)

        val amplitude = vanillaBob * (if (hand) movement else movement.coerceAtMost(1.35f))
        val horizontal = if (hand) 0.64f else 0.38f
        val vertical = if (hand) 1.04f else 0.95f
        val roll = if (hand) 2.5f else 1.35f
        val pitch = if (hand) 4.3f else 3.25f

        poseStack.translate(side * amplitude * horizontal, -lift * lift * amplitude * vertical, 0f)
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * amplitude * roll))
        poseStack.mulPose(Axis.XP.rotationDegrees(pitchLift * pitchLift * amplitude * pitch))
    }

    @JvmStatic
    @JvmName("shouldRenderBody")
    internal fun shouldRenderBody() =
        (isActive() && active.showBody) || forceBodyVisible || ClientPlayerAnimationHandler.bodyVisible

    @JvmStatic
    @JvmName("shouldHidePlayer")
    internal fun shouldHidePlayer(player: AbstractClientPlayer?): Boolean =
        player != null && player === MC.player &&
            !renderingGuiPlayer &&
            MC.options.cameraType.isFirstPerson &&
            shouldRenderBody()

    @JvmStatic fun yaw() = curYaw
    @JvmStatic fun pitch() = curPitch
    @JvmStatic fun roll() = curRoll
    @JvmStatic fun fov() = curFov
}
