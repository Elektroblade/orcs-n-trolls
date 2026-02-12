package net.elektrosonikai.orcsntrolls.mixin;

import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.annotation.Nullable;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilArmorItem;
import net.elektrosonikai.orcsntrolls.item.custom.MurynstilToolItem;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Item.class)
public class MurynstilItemTooltipMixin {

    @Inject(
        method = "appendTooltip",
        at = @At("TAIL")
    )
    private void murynstil$appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context, CallbackInfo ci) {
        // Only apply to your custom items
        if (!(stack.getItem() instanceof MurynstilToolItem
                || stack.getItem() instanceof MurynstilArmorItem)) return;

        // Override the "Enchanted" line
        for (int i = 0; i < tooltip.size(); i++) {
            Text line = tooltip.get(i);
            if (line.getString().equals(Text.translatable("item.modifiers.enchanted").getString())) {
                // Replace it with a colored version (e.g., aqua or a Murynstil color)
                tooltip.set(i, Text.translatable("item.modifiers.enchanted")
                        .setStyle(Style.EMPTY.withColor(0xA4753A))); // or your custom color
            }
        }
    }
}
