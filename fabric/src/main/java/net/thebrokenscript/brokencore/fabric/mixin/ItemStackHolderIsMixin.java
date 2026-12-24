package net.thebrokenscript.brokencore.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackHolderIsMixin {
    @Shadow public abstract Item getItem();

    @ModifyReturnValue(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("RETURN"))
    private boolean bc$compareEntryValue(boolean original, Holder<Item> holder) {
        return original || (holder instanceof RegistryEntry<?, ?> && holder.isBound() && getItem() == holder.value());
    }
}
