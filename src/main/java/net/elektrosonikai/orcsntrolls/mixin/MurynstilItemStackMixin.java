package net.elektrosonikai.orcsntrolls.mixin;

import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class MurynstilItemStackMixin {

    // 1️⃣ Override the item name itself
    @Inject(method = "getName", at = @At("RETURN"), cancellable = true)
    private void murynstil$getName(CallbackInfoReturnable<Text> cir) {
        ItemStack stack = (ItemStack) (Object) this;

        if (stack.getItem() instanceof MurynstilToolItem
                || stack.getItem() instanceof MurynstilArmorItem) {
            Text name = cir.getReturnValue();
            // Replace the text style with your custom color
            if (stack.hasEnchantments()) { // or stack.isEnchanted()
                cir.setReturnValue(name.copy().setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xF5A84F))));
            }
            /*
            else
            {
                cir.setReturnValue(name.copy().setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xA4753A))));
            }
             */
        }
    }
}
