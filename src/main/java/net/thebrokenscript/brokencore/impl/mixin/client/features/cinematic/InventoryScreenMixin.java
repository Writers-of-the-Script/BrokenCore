package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;


import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.Nullable;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {

    @WrapMethod(method = "renderEntityInInventory")
    private static void bc$markGuiPlayer(GuiGraphics graphics, float x, float y, float scale,
                                          Vector3f translate, Quaternionf pose,
                                          @Nullable Quaternionf cameraOrientation,
                                          LivingEntity entity, Operation<Void> original) {
        boolean prev = CinematicCamera.renderingGuiPlayer;
        CinematicCamera.renderingGuiPlayer = true;
        try {
            original.call(graphics, x, y, scale, translate, pose, cameraOrientation, entity);
        } finally {
            CinematicCamera.renderingGuiPlayer = prev;
        }
    }
}
