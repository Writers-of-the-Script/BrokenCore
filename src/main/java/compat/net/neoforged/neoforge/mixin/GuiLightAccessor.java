package compat.net.neoforged.neoforge.mixin;

import net.minecraft.client.renderer.block.model.BlockModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockModel.GuiLight.class)
public interface GuiLightAccessor {
    @Accessor("name")
    String brokencore$getSerializedName();
}
