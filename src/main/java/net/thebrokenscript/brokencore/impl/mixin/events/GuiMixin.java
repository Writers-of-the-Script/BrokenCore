package net.thebrokenscript.brokencore.impl.mixin.events;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.thebrokenscript.brokencore.api.client.event.RenderEvents;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;

// FIXME: i think this is what crashes outside of IDE? probably wrong push or pops on the poses. somebody pls check, idk how to read this lol - Dominik

@Debug(export = true)
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow @Final private Minecraft minecraft;

    @Shadow
    @Nullable
    protected abstract Player getCameraPlayer();

    //region Hearts
    @WrapOperation(
        method = "renderHearts",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
        )
    )
    public void bc$onRenderHeartContainer(
        Gui instance,
        GuiGraphics guiGraphics,
        Gui.HeartType heartType,
        int x,
        int y,
        boolean hardcore,
        boolean halfHeart,
        boolean blinking,
        Operation<Void> original,
        @Local(index = 15) int l,
        @Local(argsOnly = true) Player player,
        @Local(
            argsOnly = true,
            index = 5
        ) int height,
        @Local(
            argsOnly = true,
            index = 6
        ) int offsetHeartIndex,
        @Local(
            argsOnly = true,
            index = 7
        ) float maxHealth,
        @Local(
            argsOnly = true,
            index = 8
        ) int currentHealth,
        @Local(
            argsOnly = true,
            index = 9
        ) int displayHealth,
        @Local(
            argsOnly = true,
            index = 10
        ) int absorptionAmount,
        @Local(
            argsOnly = true,
            index = 11
        ) boolean renderHighlight
    ) {
        final var data = new RenderEvents.Hud.Heart.HeartData(
            guiGraphics,
            l,
            player,
            x,
            y,
            height,
            offsetHeartIndex,
            maxHealth,
            currentHealth,
            displayHealth,
            absorptionAmount,
            renderHighlight
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Heart.CONTAINER, data)) {
            original.call(instance, guiGraphics, heartType, x, y, hardcore, halfHeart, blinking);
        }
        guiGraphics.pop();
    }

    @WrapOperation(
        method = "renderHearts",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
        )
    )
    public void bc$onRenderHeartAbsorption(
        Gui instance,
        GuiGraphics guiGraphics,
        Gui.HeartType heartType,
        int x,
        int y,
        boolean hardcore,
        boolean halfHeart,
        boolean blinking,
        Operation<Void> original,
        @Local(index = 15) int l,
        @Local(argsOnly = true) Player player,
        @Local(
            argsOnly = true,
            index = 5
        ) int height,
        @Local(
            argsOnly = true,
            index = 6
        ) int offsetHeartIndex,
        @Local(
            argsOnly = true,
            index = 7
        ) float maxHealth,
        @Local(
            argsOnly = true,
            index = 8
        ) int currentHealth,
        @Local(
            argsOnly = true,
            index = 9
        ) int displayHealth,
        @Local(
            argsOnly = true,
            index = 10
        ) int absorptionAmount,
        @Local(
            argsOnly = true,
            index = 11
        ) boolean renderHighlight
    ) {
        final var data = new RenderEvents.Hud.Heart.HeartData(
            guiGraphics,
            l,
            player,
            x,
            y,
            height,
            offsetHeartIndex,
            maxHealth,
            currentHealth,
            displayHealth,
            absorptionAmount,
            renderHighlight
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Heart.ABSORPTION, data)) {
            original.call(instance, guiGraphics, heartType, x, y, hardcore, halfHeart, blinking);
        }
        guiGraphics.pop();
    }

    @WrapOperation(
        method = "renderHearts",
        at = @At(
            ordinal = 2,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
        )
    )
    public void bc$onRenderHeartHalf(
        Gui instance,
        GuiGraphics guiGraphics,
        Gui.HeartType heartType,
        int x,
        int y,
        boolean hardcore,
        boolean halfHeart,
        boolean blinking,
        Operation<Void> original,
        @Local(index = 15) int l,
        @Local(argsOnly = true) Player player,
        @Local(
            argsOnly = true,
            index = 5
        ) int height,
        @Local(
            argsOnly = true,
            index = 6
        ) int offsetHeartIndex,
        @Local(
            argsOnly = true,
            index = 7
        ) float maxHealth,
        @Local(
            argsOnly = true,
            index = 8
        ) int currentHealth,
        @Local(
            argsOnly = true,
            index = 9
        ) int displayHealth,
        @Local(
            argsOnly = true,
            index = 10
        ) int absorptionAmount,
        @Local(
            argsOnly = true,
            index = 11
        ) boolean renderHighlight
    ) {
        final var data = new RenderEvents.Hud.Heart.HeartData(
            guiGraphics,
            l,
            player,
            x,
            y,
            height,
            offsetHeartIndex,
            maxHealth,
            currentHealth,
            displayHealth,
            absorptionAmount,
            renderHighlight
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Heart.HEARTS, data)) {
            original.call(instance, guiGraphics, heartType, x, y, hardcore, halfHeart, blinking);
        }
        guiGraphics.pop();
    }

    @WrapOperation(
        method = "renderHearts",
        at = @At(
            ordinal = 3,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
        )
    )
    public void bc$onRenderHeart(
        Gui instance,
        GuiGraphics guiGraphics,
        Gui.HeartType heartType,
        int x,
        int y,
        boolean hardcore,
        boolean halfHeart,
        boolean blinking,
        Operation<Void> original,
        @Local(index = 15) int l,
        @Local(argsOnly = true) Player player,
        @Local(
            argsOnly = true,
            index = 5
        ) int height,
        @Local(
            argsOnly = true,
            index = 6
        ) int offsetHeartIndex,
        @Local(
            argsOnly = true,
            index = 7
        ) float maxHealth,
        @Local(
            argsOnly = true,
            index = 8
        ) int currentHealth,
        @Local(
            argsOnly = true,
            index = 9
        ) int displayHealth,
        @Local(
            argsOnly = true,
            index = 10
        ) int absorptionAmount,
        @Local(
            argsOnly = true,
            index = 11
        ) boolean renderHighlight
    ) {
        final var data = new RenderEvents.Hud.Heart.HeartData(
            guiGraphics,
            l,
            player,
            x,
            y,
            height,
            offsetHeartIndex,
            maxHealth,
            currentHealth,
            displayHealth,
            absorptionAmount,
            renderHighlight
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Heart.HEARTS, data)) {
            original.call(instance, guiGraphics, heartType, x, y, hardcore, halfHeart, blinking);
        }
        guiGraphics.pop();
    }

    //endregion
    //region Armor
    @WrapOperation(
        method = "renderArmor",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    private static void bc$onRenderArmor(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(index = 9) int k,
        @Local(argsOnly = true) Player player,
        @Local(
            argsOnly = true,
            index = 3
        ) int heartRows
    ) {
        final var data = new RenderEvents.Hud.ArmorData(instance, player, x, y, heartRows, height, k);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.ARMOR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    //endregion
    //region Hunger
    @WrapOperation(
        method = "renderFood",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderHungerContainer(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(index = 6) int j,
        @Local(argsOnly = true) Player player
    ) {
        final var data = new RenderEvents.Hud.Hunger.HungerData(
            instance,
            x,
            y,
            RenderEvents.Hud.Hunger.ShankType.CONTAINER,
            player.hasEffect(MobEffects.HUNGER),
            j
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Hunger.CONTAINER, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderFood",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderHungerFull(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(index = 6) int j,
        @Local(argsOnly = true) Player player
    ) {
        final var data = new RenderEvents.Hud.Hunger.HungerData(
            instance,
            x,
            y,
            RenderEvents.Hud.Hunger.ShankType.FULL,
            player.hasEffect(MobEffects.HUNGER),
            j
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Hunger.SHANK, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderFood",
        at = @At(
            ordinal = 2,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderHungerHalf(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(index = 6) int j,
        @Local(argsOnly = true) Player player
    ) {
        final var data = new RenderEvents.Hud.Hunger.HungerData(
            instance,
            x,
            y,
            RenderEvents.Hud.Hunger.ShankType.HALF,
            player.hasEffect(MobEffects.HUNGER),
            j
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Hunger.SHANK, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    //endregion
    //region Items
    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSlot(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V"
        )
    )
    public void bc$onRenderItem(
        Gui instance,
        GuiGraphics guiGraphics,
        int x,
        int y,
        DeltaTracker deltaTracker,
        Player player,
        ItemStack stack,
        int seed,
        Operation<Void> original,
        @Local(index = 9) int i1
    ) {
        final var data = new RenderEvents.Hud.HotbarItems.HotbarItemData(
            guiGraphics,
            player,
            deltaTracker,
            x,
            y,
            i1,
            player.getInventory().items.get(i1)
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.HotbarItems.MAIN_HAND_ITEM, data)) {
            original.call(instance, guiGraphics, x, y, deltaTracker, player, stack, seed);

        }
        guiGraphics.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSlot(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V"
        )
    )
    public void bc$onRenderItemOffhandLeft(
        Gui instance,
        GuiGraphics guiGraphics,
        int x,
        int y,
        DeltaTracker deltaTracker,
        Player player,
        ItemStack stack,
        int seed,
        Operation<Void> original,
        @Local(ordinal = 0) int i
    ) {
        final var data = new RenderEvents.Hud.HotbarItems.HotbarItemData(
            guiGraphics,
            player,
            deltaTracker,
            i - 91 - 26,
            y,
            -1,
            stack
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.HotbarItems.OFFHAND_ITEM, data)) {
            original.call(instance, guiGraphics, x, y, deltaTracker, player, stack, seed);
        }
        guiGraphics.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/Gui;renderSlot(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V"
        )
    )
    public void bc$onRenderItemOffhandRight(
        Gui instance,
        GuiGraphics guiGraphics,
        int x,
        int y,
        DeltaTracker deltaTracker,
        Player player,
        ItemStack stack,
        int seed,
        Operation<Void> original,
        @Local(ordinal = 0) int i
    ) {
        final var data = new RenderEvents.Hud.HotbarItems.HotbarItemData(
            guiGraphics,
            player,
            deltaTracker,
            i + 91 + 10,
            y,
            -1,
            stack
        );

        guiGraphics.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.HotbarItems.OFFHAND_ITEM, data)) {
            original.call(instance, guiGraphics, x, y, deltaTracker, player, stack, seed);
        }
        guiGraphics.pop();
    }

    //endregion
    //region Attack Indicator
    @WrapOperation(
        method = "renderCrosshair",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderIndicatorFull(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(argsOnly = true) DeltaTracker deltaTracker
    ) {
        final var data = new RenderEvents.Hud.AttackIndicatorData(instance, deltaTracker, false, 0f);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.ATTACK_INDICATOR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderCrosshair",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderIndicatorProgress(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(argsOnly = true) DeltaTracker deltaTracker
    ) {
        float f = this.minecraft.player.getAttackStrengthScale(0.0F);
        final var data = new RenderEvents.Hud.AttackIndicatorData(instance, deltaTracker, false, Math.max(1f - f, 0f));

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.ATTACK_INDICATOR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 4,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onHotbarIndicator(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(argsOnly = true) DeltaTracker deltaTracker
    ) {
        float f = this.minecraft.player.getAttackStrengthScale(0.0F);
        final var data = new RenderEvents.Hud.AttackIndicatorData(instance, deltaTracker, true, Math.max(1f - f, 0f));

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.ATTACK_INDICATOR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    //endregion
    //region Experience
    @WrapOperation(
        method = "renderExperienceBar",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderExperienceBarBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original
    ) {
        final var player = Minecraft.getInstance().player;
        assert player != null;
        final var data = new RenderEvents.Hud.Experience.ExperienceData(
            instance,
            player.experienceLevel,
            player.experienceProgress
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Experience.BAR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderExperienceBar",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"
        )
    )
    public void bc$onRenderExperienceBar(
        GuiGraphics instance,
        ResourceLocation sprite,
        int textureWidth,
        int textureHeight,
        int uPosition,
        int vPosition,
        int x,
        int y,
        int uWidth,
        int vHeight,
        Operation<Void> original
    ) {
        final var player = Minecraft.getInstance().player;
        assert player != null;
        final var data = new RenderEvents.Hud.Experience.ExperienceData(
            instance,
            player.experienceLevel,
            player.experienceProgress
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Experience.BAR, data)) {
            original.call(instance, sprite, textureWidth, textureHeight, uPosition, vPosition, x, y, uWidth, vHeight);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderExperienceLevel",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"
        )
    )
    public int bc$onRenderExperienceLevel(
        GuiGraphics instance,
        Font font,
        String text,
        int x,
        int y,
        int color,
        boolean dropShadow,
        Operation<Integer> original
    ) {
        final var player = Minecraft.getInstance().player;
        assert player != null;
        final var data = new RenderEvents.Hud.Experience.ExperienceData(
            instance,
            player.experienceLevel,
            player.experienceProgress
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Experience.BAR, data)) {
            return original.call(instance, font, text, x, y, color, dropShadow);
        }
        instance.pop();

        return 0;
    }

    //endregion
    //region Crosshair
    @WrapOperation(
        method = "renderCrosshair",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderCrosshair(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local(argsOnly = true) DeltaTracker deltaTracker
    ) {
        final var data = new RenderEvents.Hud.CrosshairData(
            instance,
            deltaTracker,
            (instance.guiWidth() - 15) / 2,
            (instance.guiHeight() - 15) / 2
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.CROSSHAIR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    //endregion
    //region Background
    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderHotbarBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original
    ) {
        Player player = this.getCameraPlayer();

        final var data = new RenderEvents.Hud.Background.BackgroundData(
            instance,
            player.getInventory().selected,
            player.getMainArm().getOpposite() == HumanoidArm.LEFT
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Background.HOTBAR, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 2,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderOffhandLeftBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original
    ) {
        Player player = this.getCameraPlayer();
        final var data = new RenderEvents.Hud.Background.BackgroundData(instance, player.getInventory().selected, true);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Background.OFFHAND, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 3,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderOffhandRightBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original
    ) {
        Player player = this.getCameraPlayer();
        final var data = new RenderEvents.Hud.Background.BackgroundData(instance, player.getInventory().selected, true);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Background.OFFHAND, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderItemHotbar",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderHighlight(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original
    ) {
        Player player = this.getCameraPlayer();
        final var data = new RenderEvents.Hud.Background.BackgroundData(
            instance,
            player.getInventory().selected,
            player.getMainArm().getOpposite() == HumanoidArm.LEFT
        );

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Background.HIGHLIGHT, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    //endregion
    //region Potion

    // Looks like this isn't used?
//    @Unique //thanks mixin lambda jank
//    private static final HashMap<TextureAtlasSprite, Pair<Boolean, MobEffectInstance>> bc$carry = new HashMap<>();

//    //suppressing because of compiler magic (i think) instead of the found bytecode being "lambda$renderEffects$5" in exported classes
//    //its "lambda$renderEffects$10" changing it back will make the mixin fail
//    @SuppressWarnings({ "MixinAnnotationTarget", "UnresolvedMixinReference" })
//    @WrapOperation(
//        method = "lambda$renderEffects$10",
//        at = @At(
//            ordinal = 0,
//            value = "INVOKE",
//            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
//        )
//    )
//    private static void bc$onRenderEffectIcon(
//        GuiGraphics guiGraphics,
//        float f1,
//        int l1,
//        int i1,
//        TextureAtlasSprite textureatlassprite,
//        Operation<Void> original
//    ) {
//        final var carried = bc$carry.get(textureatlassprite);
//        final var data = new RenderEvents.Hud.Potion.PotionData(
//            guiGraphics,
//            carried.component2(),
//            carried.component1()
//        );
//
//        if (!GameEvent.callCancelable(RenderEvents.Hud.Potion.ICON, data)) {
//            original.call(guiGraphics, f1, l1, i1, textureatlassprite);
//        }
//    }

    @WrapOperation(
        method = "renderEffects",
        at = @At(
            ordinal = 1,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderEffectBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local MobEffectInstance mobeffectinstance,
        @Share("ambient") LocalBooleanRef bc$ambient
    ) {
        final var data = new RenderEvents.Hud.Potion.PotionData(instance, mobeffectinstance, false);
        bc$ambient.set(false);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Potion.BACKGROUND, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    @WrapOperation(
        method = "renderEffects",
        at = @At(
            ordinal = 0,
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        )
    )
    public void bc$onRenderEffectAmbientBG(
        GuiGraphics instance,
        ResourceLocation sprite,
        int x,
        int y,
        int width,
        int height,
        Operation<Void> original,
        @Local MobEffectInstance mobeffectinstance,
        @Share("ambient") LocalBooleanRef bc$ambient
    ) {
        final var data = new RenderEvents.Hud.Potion.PotionData(instance, mobeffectinstance, true);
        bc$ambient.set(true);

        instance.push();
        if (!GameEvent.callCancelable(RenderEvents.Hud.Potion.BACKGROUND, data)) {
            original.call(instance, sprite, x, y, width, height);
        }
        instance.pop();
    }

    // Seems like this isn't used...?
//    @Inject(
//        method = "renderEffects",
//        at = @At(
//            ordinal = 0,
//            value = "INVOKE",
//            target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
//        )
//    )
//    public void bc$populateCarry(
//        GuiGraphics guiGraphics,
//        DeltaTracker deltaTracker,
//        CallbackInfo ci,
//        @Local(name = "mobeffectinstance") MobEffectInstance mobeffectinstance,
//        @Local(name = "textureatlassprite") TextureAtlasSprite textureatlassprite,
//        @Share("ambient") LocalBooleanRef bc$ambient
//    ) {
//        bc$carry.put(textureatlassprite, new Pair<>(bc$ambient.get(), mobeffectinstance));
//    }
//
//    @Inject(
//        method = "renderEffects",
//        at = @At("HEAD")
//    )
//    public void bc$clearCarry(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
//        bc$carry.clear();
//    }
    //endregion
}