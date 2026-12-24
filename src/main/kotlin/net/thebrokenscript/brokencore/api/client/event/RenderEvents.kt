package net.thebrokenscript.brokencore.api.client.event

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.RenderBuffers
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.thebrokenscript.brokencore.api.event.Cancelable
import net.thebrokenscript.brokencore.api.event.GameEvent
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.mixin.client.features.post.LevelRendererAccessor
import org.joml.Matrix4f
import org.joml.Vector3f

@SideOnly(Side.CLIENT)
object RenderEvents {
    @JvmField
    val LEVEL_STAGE = GameEvent<LevelStageData>()

    @JvmField
    val POST_RENDER = GameEvent<PostRender>()

    class PostRender(
        matrix4f: Matrix4f,
        deltaTracker: DeltaTracker,
    ) : PostRenderData(matrix4f, deltaTracker, MC.cameraEntity?.position()?.toVector3f() ?: Vector3f(0f))

    open class PostRenderData(val matrix4f: Matrix4f, val deltaTracker: DeltaTracker, val cameraPosition: Vector3f)

    open class LevelStageData(
        val stage: RenderStage,
        val renderer: LevelRenderer,
        val poseStack: PoseStack,
        val modelViewMat: Matrix4f,
        val projMat: Matrix4f,
        val renderTick: Int,
        val partialTick: DeltaTracker,
        val camera: Camera,
        val frustum: Frustum,
    ) {
        val bufs: RenderBuffers get() = (renderer as LevelRendererAccessor).`bc$renderBuffers`()
    }

    @Suppress("unused")
    object Hud {
        object Background {
            @JvmField
            val HOTBAR = GameEvent<BackgroundData>()

            @JvmField
            val HIGHLIGHT = GameEvent<BackgroundData>()

            @JvmField
            val OFFHAND = GameEvent<BackgroundData>()

            open class BackgroundData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val highlightIndex: Int,
                val offhandIsLeftHand: Boolean,
                override var canceled: Boolean = false
            ) : Cancelable
        }

        object Potion {
            @JvmField
            val BACKGROUND = GameEvent<PotionData>()

            @JvmField
            val ICON = GameEvent<PotionData>()

            open class PotionData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val effect: MobEffectInstance?,
                val ambient: Boolean,
                override var canceled: Boolean = false
            ) : Cancelable
        }

        @JvmField
        val CROSSHAIR = GameEvent<CrosshairData>()

        open class CrosshairData @JvmOverloads constructor(
            val guiGraphics: GuiGraphics,
            val deltaTracker: DeltaTracker,
            val x: Int,
            val y: Int,
            override var canceled: Boolean = false
        ) : Cancelable

        @JvmField
        val ATTACK_INDICATOR = GameEvent<AttackIndicatorData>()

        open class AttackIndicatorData @JvmOverloads constructor(
            val guiGraphics: GuiGraphics,
            val deltaTracker: DeltaTracker,
            val isHotbar: Boolean,
            val progress: Float,
            override var canceled: Boolean = false
        ) : Cancelable

        object Experience {
            @JvmField
            val LEVEL = GameEvent<ExperienceData>()

            @JvmField
            val BAR = GameEvent<ExperienceData>()

            open class ExperienceData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val level: Int,
                val progress: Float,
                override var canceled: Boolean = false
            ) : Cancelable
        }

        object Heart {
            @JvmField
            val CONTAINER = GameEvent<HeartData>()

            @JvmField
            val ABSORPTION = GameEvent<HeartData>()

            @JvmField
            val HEARTS = GameEvent<HeartData>()

            open class HeartData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val heartIndex: Int,
                val player: Player,
                val x: Int,
                val y: Int,
                val height: Int,
                val offsetHeartIndex: Int,
                val maxHealth: Float,
                val currentHealth: Int,
                val displayHealth: Int,
                val absorptionAmount: Int,
                val renderHighlight: Boolean,
                override var canceled: Boolean = false
            ) : Cancelable
        }

        object HotbarItems {
            @JvmField
            val MAIN_HAND_ITEM = GameEvent<HotbarItemData>()

            @JvmField
            val OFFHAND_ITEM = GameEvent<HotbarItemData>()

            open class HotbarItemData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val player: Player,
                val deltaTracker: DeltaTracker,
                val x: Int,
                val y: Int,
                val index: Int,
                val itemStack: ItemStack,
                override var canceled: Boolean = false
            ) : Cancelable
        }

        @JvmField
        val ARMOR = GameEvent<ArmorData>()

        open class ArmorData @JvmOverloads constructor(
            val guiGraphics: GuiGraphics,
            val player: Player,
            val x: Int,
            val y: Int,
            val heartRows: Int,
            val height: Int,
            val index: Int,
            override var canceled: Boolean = false
        ) : Cancelable

        object Hunger {
            @JvmField
            val CONTAINER = GameEvent<HungerData>()

            @JvmField
            val SHANK = GameEvent<HungerData>()

            open class HungerData @JvmOverloads constructor(
                val guiGraphics: GuiGraphics,
                val x: Int,
                val y: Int,
                val type: ShankType,
                val hasHungerEffect: Boolean,
                val index: Int,
                override var canceled: Boolean = false
            ) : Cancelable

            enum class ShankType {
                CONTAINER, HALF, FULL
            }
        }
    }
}