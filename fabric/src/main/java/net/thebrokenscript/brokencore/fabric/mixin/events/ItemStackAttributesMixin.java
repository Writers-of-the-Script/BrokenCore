package net.thebrokenscript.brokencore.fabric.mixin.events;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import kotlin.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import net.thebrokenscript.brokencore.api.event.game.ItemEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackAttributesMixin {
    @ModifyExpressionValue(
        method = {
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
            "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
        },
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object bc$modifyAttributes(Object original) {
        if (!(original instanceof ItemAttributeModifiers(
            List<ItemAttributeModifiers.Entry> modifiers, boolean showInTooltip
        ))) return original;

        List<ItemAttributeModifiers.Entry> entries = new ArrayList<>(modifiers);

        GameEvent.call(ItemEvents.MODIFY_ATTRIBUTES, new ItemEvents.ModifyAttributes(
            (ItemStack) (Object) this,
            (attribute, id) -> {
                entries.removeIf(e -> e.attribute().equals(attribute) && e.modifier().id().equals(id));
                return Unit.INSTANCE;
            },
            (attribute, modifier, slot) -> {
                entries.add(new ItemAttributeModifiers.Entry(attribute, modifier, slot));
                return Unit.INSTANCE;
            }
        ));

        return new ItemAttributeModifiers(entries, showInTooltip);
    }
}
