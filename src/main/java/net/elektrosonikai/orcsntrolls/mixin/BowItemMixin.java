package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.ModItems;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BowItem.class)
public abstract class BowItemMixin {

    @ModifyVariable(
        method = "onStoppedUsing",
        at = @At(value = "STORE"),
        ordinal = 0
    )
    private float murynstil$increaseBowDamage(float original, ItemStack stack) {
        if (stack.isOf(ModItems.MURYNSTIL_BOW)) {
            return original + 1.0F;
        }
        return original;
    }
}
